package dev.finisterrae.gear;

import com.fundamentum.attribute.StatAttributes;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.compat.Curios;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Effects of {@link FTNewGear} pieces that run outside the items: the Halo Circlet's worn bonuses and the Cinder Pick's smelting. */
@EventBusSubscriber(modid = FinisTerrae.MODID)
public final class NewGearEvents {
    private static final AttributeModifier HALO_FLIGHT = new AttributeModifier(FinisTerrae.id("halo_circlet_flight"),
        GearMoves.num("halo_circlet", "wing_flight_bonus", 4.0), AttributeModifier.Operation.ADD_VALUE);

    private NewGearEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 20 != 0) {
            return;
        }
        boolean worn = !Curios.find(player, s -> s.is(FTNewGear.HALO_CIRCLET.get())).isEmpty();
        AttributeInstance flight = player.getAttribute(StatAttributes.WING_FLIGHT_TIME);
        if (worn) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, GearMoves.ticks("halo_circlet", "night_vision_ticks", 260),
                0, true, false, false));
            if (flight != null && !flight.hasModifier(HALO_FLIGHT.id())) {
                flight.addOrUpdateTransientModifier(HALO_FLIGHT);
            }
        } else if (flight != null && flight.hasModifier(HALO_FLIGHT.id())) {
            flight.removeModifier(HALO_FLIGHT.id());
        }
    }

    /** The Cinder Pick cuts charred end stone twice as fast. */
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (event.getEntity().getMainHandItem().is(FTNewGear.CINDER_PICK.get())
            && event.getState().is(dev.finisterrae.ashen.FTAshen.CHARRED_END_STONE.get())) {
            event.setNewSpeed(event.getNewSpeed() * 2.0F);
        }
    }

    /** Blocks mined with the Cinder Pick drop what a furnace would make from them. */
    @SubscribeEvent
    public static void onDrops(BlockDropsEvent event) {
        if (!event.getTool().is(FTNewGear.CINDER_PICK.get())) {
            return;
        }
        ServerLevel level = event.getLevel();
        for (ItemEntity drop : event.getDrops()) {
            ItemStack in = drop.getItem();
            level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(in), level).ifPresent(h -> {
                ItemStack out = h.value().assemble(new SingleRecipeInput(in), level.registryAccess());
                if (!out.isEmpty()) {
                    out.setCount(out.getCount() * in.getCount());
                    drop.setItem(out);
                }
            });
        }
    }
}
