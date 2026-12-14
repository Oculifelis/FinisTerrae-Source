package dev.finisterrae.phasee;

import dev.finisterrae.sound.FTSounds;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.UseItemGoal;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * A wandering trader who comes after a rift is closed. He keeps the vanilla trader's walking, trading and leaving
 * (despawn delay, set from stay_ticks by {@link Merchants#spawnNear}); only his stock comes from {@link Merchants#offers}.
 * Whether he has a customer is synced so the client can run his offer clip: the arm lifts over the first half of the
 * clip, holds there while the trade lasts, and lowers over the second half once the customer leaves.
 */
public class VoidMerchant extends WanderingTrader {
    private static final EntityDataAccessor<Boolean> TRADING = SynchedEntityData.defineId(VoidMerchant.class, EntityDataSerializers.BOOLEAN);
    /** one run of the offer clip, in ticks */
    public static final int OFFER_TICKS = 32;

    /** client only: how far through the offer clip he is in ticks (0 = not offering), and last tick's value */
    public int offer, offerO;

    public VoidMerchant(EntityType<? extends VoidMerchant> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.5);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TRADING, false);
    }

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        super.setTradingPlayer(player);
        this.entityData.set(TRADING, player != null);
    }

    public boolean hasCustomer() {
        return this.entityData.get(TRADING);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            return;
        }
        int half = OFFER_TICKS / 2;
        if (this.hasCustomer()) {
            if (this.offer > half) {
                // already lowering: the clip is symmetric, so pick it up again on the rising side
                this.offer = OFFER_TICKS - this.offer;
            }
            this.offerO = this.offer;
            this.offer = Math.min(this.offer + 1, half);
        } else if (this.offer > 0) {
            this.offerO = this.offer;
            this.offer++;
            if (this.offer >= OFFER_TICKS) {
                this.offer = 0;
                this.offerO = 0;
            }
        } else {
            this.offerO = 0;
        }
    }

    /** The vanilla trader drinks invisibility when it is dark outside, which in the End could be always; he does not. */
    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(g -> g instanceof UseItemGoal<?>);
    }

    @Override
    protected void updateTrades(ServerLevel level) {
        this.getOffers().addAll(Merchants.offers(this.random));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return FTSounds.mob(this, "ambient");
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource source) {
        return FTSounds.mob(this, "hurt");
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return FTSounds.mob(this, "death");
    }

    @Override
    protected void playAttackSound() {
        this.makeSound(FTSounds.mob(this, "attack"));
    }

    @Override
    protected SoundEvent getTradeUpdatedSound(boolean validTrade) {
        return FTSounds.ev(validTrade ? "entity.void_merchant.yes" : "entity.void_merchant.no");
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return FTSounds.ev("entity.void_merchant.trade");
    }
}
