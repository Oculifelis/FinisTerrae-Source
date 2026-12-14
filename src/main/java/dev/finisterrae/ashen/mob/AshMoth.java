package dev.finisterrae.ashen.mob;

import net.minecraft.nbt.CompoundTag;

import com.fundamentum.survival.Meter;
import com.fundamentum.survival.Survival;
import dev.finisterrae.entity.Tuning;
import dev.finisterrae.phasef.VoidDiving;
import dev.finisterrae.phasef.critter.Drifter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Ash moth: a big furry moth that drifts over the mesas like the bone moth, but flies to block light when it sees some.
 * When a swarm gathers around a player in the End it presses on their Void Pressure meter. A glass bottle used on a moth
 * takes a bottle of its dust; the dust grows back. Numbers in mob_tuning/ash_moth.json.
 */
public class AshMoth extends Drifter implements AshenPose {
    public static final String KEY = "ash_moth";
    private int dustRegrow;

    public AshMoth(EntityType<? extends AshMoth> type, Level level) {
        super(type, level, KEY);
    }

    @Override
    public float pose(float partialTick) {
        return 0.0F;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(3, new LightGoal());
    }

    @Override
    protected void customServerAiStep() {
        ServerLevel level = (ServerLevel) this.level();
        super.customServerAiStep();
        if (this.dustRegrow > 0) {
            this.dustRegrow--;
        }
        if (this.tickCount % 40 != 0) {
            return;
        }
        double near = Tuning.get(KEY, "swarm_radius", 6.0);
        Player p = level.getNearestPlayer(this, near);
        if (!(p instanceof ServerPlayer player) || player.isCreative() || player.isSpectator()) {
            return;
        }
        int swarm = level.getEntitiesOfClass(AshMoth.class, player.getBoundingBox().inflate(near)).size();
        if (swarm < Tuning.ticks(KEY, "swarm_size", 3)) {
            return;
        }
        Meter meter = Survival.meter(VoidDiving.METER);
        if (meter != null && Survival.get(player, meter) > 0) {
            Survival.add(player, meter, -Tuning.get(KEY, "pressure_per_moth", 0.5));
            level.sendParticles(ParticleTypes.WHITE_ASH, player.getX(), player.getY() + 1.0, player.getZ(), 4, 0.4, 0.5, 0.4, 0.0);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        super.addAdditionalSaveData(ioTag);
        out.putInt("DustRegrow", this.dustRegrow);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        this.dustRegrow = in.getIntOr("DustRegrow", 0);
    }

    /** Ticks until a glass bottle can take dust again; 0 when the dust has grown back. */
    public int dustRegrow() {
        return this.dustRegrow;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(Items.GLASS_BOTTLE)) {
            return super.mobInteract(player, hand);
        }
        if (this.dustRegrow > 0) {
            return InteractionResult.PASS;
        }
        if (this.level() instanceof ServerLevel level) {
            this.dustRegrow = Tuning.ticks(KEY, "dust_regrow_ticks", 2400);
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(FTAshenMobs.MOTH_DUST_BOTTLE.get())));
            level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 0.4, this.getZ(), 12, 0.3, 0.3, 0.3, 0.0);
            this.playSound(SoundEvents.BOTTLE_FILL, 1.0F, 1.2F);
        }
        return InteractionResult.SUCCESS;
    }

    /** Every so often looks around for the brightest block light nearby and drifts to it. */
    private class LightGoal extends Goal {
        private @Nullable Vec3 to;

        LightGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            AshMoth moth = AshMoth.this;
            if (moth.getRandom().nextInt(Math.max(1, Tuning.ticks(KEY, "light_check_chance", 60))) != 0) {
                return false;
            }
            int range = Tuning.ticks(KEY, "light_range", 10);
            int min = Tuning.ticks(KEY, "light_min", 8);
            BlockPos best = null;
            int bestLight = min - 1;
            for (int i = 0; i < 16; i++) {
                BlockPos p = moth.blockPosition().offset(moth.getRandom().nextInt(range * 2 + 1) - range,
                    moth.getRandom().nextInt(7) - 3, moth.getRandom().nextInt(range * 2 + 1) - range);
                if (!moth.level().getBlockState(p).isAir()) {
                    continue;
                }
                int light = moth.level().getBrightness(LightLayer.BLOCK, p);
                if (light > bestLight) {
                    bestLight = light;
                    best = p;
                }
            }
            if (best == null || moth.level().getBrightness(LightLayer.BLOCK, moth.blockPosition()) >= bestLight) {
                return false;
            }
            this.to = Vec3.atCenterOf(best);
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return !AshMoth.this.getNavigation().isDone();
        }

        @Override
        public void start() {
            if (this.to != null) {
                AshMoth.this.getNavigation().moveTo(this.to.x, this.to.y, this.to.z, 1.0);
            }
        }
    }
}
