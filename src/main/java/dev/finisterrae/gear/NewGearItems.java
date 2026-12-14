package dev.finisterrae.gear;

import com.fundamentum.api.SoulFire;
import com.fundamentum.fx.Shake;
import com.fundamentum.glow.Glows;
import com.fundamentum.moon.Moons;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Item classes of {@link FTNewGear}. Every number is in data/finisterrae/finisterrae/gear/&lt;item&gt;.json. */
final class NewGearItems {
    private NewGearItems() {}

    /** Right click: mobs in front of the player, out to a long range, glow spectral cyan through walls. */
    static class CaptainsSpyglass extends GearItem {
        static final String KEY = "captains_spyglass";

        CaptainsSpyglass(Item.Properties p) {
            super(p);
        }

        @Override
        public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            return dev.finisterrae.port.Interact.holder(this.use26(level, player, hand), player.getItemInHand(hand));
        }

        private InteractionResult use26(Level level, Player player, InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                double range = GearMoves.num(KEY, "range", 48);
                Vec3 look = player.getLookAngle();
                Vec3 end = player.getEyePosition().add(look.scale(range));
                AABB box = player.getBoundingBox().expandTowards(look.scale(range)).inflate(6.0);
                int glow = GearMoves.ticks(KEY, "glow_ticks", 160);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, box, x -> x != player && x.isAlive())) {
                    Vec3 to = e.position().subtract(player.getEyePosition());
                    if (to.length() <= range && to.normalize().dot(look) > 0.93) {
                        Glows.apply(e, 0x7FFFF0, glow);
                    }
                }
                server.playSound(null, player.blockPosition(), SoundEvents.SPYGLASS_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
                player.getCooldowns().addCooldown(player.getItemInHand(hand).getItem(), GearMoves.ticks(KEY, "cooldown_ticks", 100));
            }
            return InteractionResult.SUCCESS;
        }
    }

    /** Right click: calls every pet of the player in range to their side and knocks nearby mobs back. */
    static class ShipsBell extends GearItem {
        static final String KEY = "ships_bell";

        ShipsBell(Item.Properties p) {
            super(p);
        }

        @Override
        public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            return dev.finisterrae.port.Interact.holder(this.use26(level, player, hand), player.getItemInHand(hand));
        }

        private InteractionResult use26(Level level, Player player, InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                double range = GearMoves.num(KEY, "recall_range", 64);
                for (Mob pet : server.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(range),
                    m -> m instanceof OwnableEntity o && o.getOwner() == player)) {
                    pet.teleportTo(player.getX(), player.getY(), player.getZ());
                }
                double r = GearMoves.num(KEY, "wave_radius", 5);
                double kb = GearMoves.num(KEY, "wave_knockback", 1.2);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(r),
                    x -> x != player && x.isAlive() && !(x instanceof OwnableEntity o && o.getOwner() == player))) {
                    e.knockback(kb, player.getX() - e.getX(), player.getZ() - e.getZ());
                }
                server.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1.0, player.getZ(), 30, r * 0.3, 0.3,
                    r * 0.3, 0.05);
                server.playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 2.0F, 0.8F);
                player.getCooldowns().addCooldown(player.getItemInHand(hand).getItem(), GearMoves.ticks(KEY, "cooldown_ticks", 200));
            }
            return InteractionResult.SUCCESS;
        }
    }

    /** Right click: an ink cloud blinds mobs nearby and makes them lose the player. */
    static class InkHorn extends GearItem {
        static final String KEY = "ink_horn";

        InkHorn(Item.Properties p) {
            super(p);
        }

        @Override
        public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            return dev.finisterrae.port.Interact.holder(this.use26(level, player, hand), player.getItemInHand(hand));
        }

        private InteractionResult use26(Level level, Player player, InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                double r = GearMoves.num(KEY, "radius", 8);
                int blind = GearMoves.ticks(KEY, "blind_ticks", 100);
                for (Mob m : server.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(r), x -> x.isAlive())) {
                    m.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, blind, 0), player);
                    if (m.getTarget() == player) {
                        m.setTarget(null);
                    }
                }
                server.sendParticles(ParticleTypes.SQUID_INK, player.getX(), player.getY() + 1.0, player.getZ(), 80, r * 0.25, 0.6,
                    r * 0.25, 0.02);
                server.playSound(null, player.blockPosition(), SoundEvents.SQUID_SQUIRT, SoundSource.PLAYERS,
                    1.5F, 0.6F);
                player.getCooldowns().addCooldown(player.getItemInHand(hand).getItem(), GearMoves.ticks(KEY, "cooldown_ticks", 240));
            }
            return InteractionResult.SUCCESS;
        }
    }

    /** Hits sometimes send a shockwave into the mobs around the target. */
    static class TitanKnuckles extends GearItem {
        static final String KEY = "titan_knuckles";

        TitanKnuckles(Item.Properties p) {
            super(p);
        }

        @Override
        public void postHurtEnemy(ItemStack stack, LivingEntity mob, LivingEntity attacker) {
            super.postHurtEnemy(stack, mob, attacker);
            if (!(mob.level() instanceof ServerLevel server) || mob.getRandom().nextDouble() >= GearMoves.num(KEY, "shock_chance", 0.35)) {
                return;
            }
            double r = GearMoves.num(KEY, "shock_radius", 3);
            float dmg = (float) GearMoves.num(KEY, "shock_damage", 4);
            for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(r),
                x -> x != attacker && x != mob && x.isAlive())) {
                e.hurt(server.damageSources().mobAttack(attacker), dmg);
                e.knockback(0.8, attacker.getX() - e.getX(), attacker.getZ() - e.getZ());
            }
            Shake.around(server, mob.position(), 12.0, 0.35F, 6);
            server.sendParticles(ParticleTypes.EXPLOSION, mob.getX(), mob.getY() + 0.2, mob.getZ(), 1, 0, 0, 0, 0);
        }
    }

    /** Right click: slows every mob around for a few seconds and names the moon phase. */
    static class TideGlass extends GearItem {
        static final String KEY = "tide_glass";

        TideGlass(Item.Properties p) {
            super(p);
        }

        @Override
        public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            return dev.finisterrae.port.Interact.holder(this.use26(level, player, hand), player.getItemInHand(hand));
        }

        private InteractionResult use26(Level level, Player player, InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                double r = GearMoves.num(KEY, "radius", 8);
                int ticks = GearMoves.ticks(KEY, "slow_ticks", 80);
                int lvl = GearMoves.ticks(KEY, "slow_level", 2);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(r),
                    x -> x != player && x.isAlive())) {
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, lvl), player);
                }
                if (player instanceof ServerPlayer sp) {
                    int phase = Moons.moonPhase(Moons.dayTime(server));
                    sp.sendSystemMessage(Component.translatable("message.finisterrae.tide_glass", phase), true);
                }
                server.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.5F, 0.5F);
                player.getCooldowns().addCooldown(player.getItemInHand(hand).getItem(), GearMoves.ticks(KEY, "cooldown_ticks", 300));
            }
            return InteractionResult.SUCCESS;
        }
    }

    /** A pickaxe: mined blocks drop smelted (see NewGearEvents) and mobs hit burn with soul fire. */
    static class CinderPick extends GearItem {
        static final String KEY = "cinder_pick";

        CinderPick(Item.Properties p) {
            super(p);
        }

        // Diamond-tier pickaxe mining by hand: newer versions give it a Tool component instead.
        @Override
        public float getDestroySpeed(ItemStack stack, net.minecraft.world.level.block.state.BlockState state) {
            return state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)
                ? net.minecraft.world.item.Tiers.DIAMOND.getSpeed() : 1.0F;
        }

        @Override
        public boolean isCorrectToolForDrops(ItemStack stack, net.minecraft.world.level.block.state.BlockState state) {
            return state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)
                && net.minecraftforge.common.TierSortingRegistry.isCorrectTierForDrops(net.minecraft.world.item.Tiers.DIAMOND, state);
        }

        @Override
        public boolean mineBlock(ItemStack stack, net.minecraft.world.level.Level level,
                                 net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos,
                                 LivingEntity miner) {
            if (!level.isClientSide && state.getDestroySpeed(level, pos) != 0.0F) {
                stack.hurtAndBreak(1, miner, e -> e.broadcastBreakEvent(net.minecraft.world.entity.EquipmentSlot.MAINHAND));
            }
            return true;
        }

        @Override
        public boolean canPerformAction(ItemStack stack, net.minecraftforge.common.ToolAction action) {
            return net.minecraftforge.common.ToolActions.DEFAULT_PICKAXE_ACTIONS.contains(action);
        }

        @Override
        public void postHurtEnemy(ItemStack stack, LivingEntity mob, LivingEntity attacker) {
            super.postHurtEnemy(stack, mob, attacker);
            SoulFire.ignite(mob, GearMoves.ticks(KEY, "fire_seconds", 4) * 20);
        }
    }
}
