package dev.finisterrae.gear;

import com.fundamentum.attribute.StatAttributes;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.compat.Curios;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;

/** Effects of {@link FTNewGear} pieces that run outside the items: the Halo Circlet's worn bonuses and the Cinder Pick's smelting. */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID)
public final class NewGearEvents {
    private static final java.util.UUID HALO_FLIGHT_ID = java.util.UUID.fromString("5b0f3c2e-8a41-4d7e-9c6a-1f2e3d4c5b6a");

    private static AttributeModifier haloFlight() {
        return new AttributeModifier(HALO_FLIGHT_ID, "finisterrae:halo_circlet_flight",
            GearMoves.num("halo_circlet", "wing_flight_bonus", 4.0), AttributeModifier.Operation.ADDITION);
    }

    private NewGearEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        if (player.level().isClientSide() || player.tickCount % 20 != 0) {
            return;
        }
        boolean worn = !Curios.find(player, s -> s.is(FTNewGear.HALO_CIRCLET.get())).isEmpty();
        AttributeInstance flight = player.getAttribute(StatAttributes.WING_FLIGHT_TIME.get());
        if (worn) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, GearMoves.ticks("halo_circlet", "night_vision_ticks", 260),
                0, true, false, false));
            if (flight != null && flight.getModifier(HALO_FLIGHT_ID) == null) {
                flight.addTransientModifier(haloFlight());
            }
        } else if (flight != null && flight.getModifier(HALO_FLIGHT_ID) != null) {
            flight.removeModifier(HALO_FLIGHT_ID);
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

    /**
     * Blocks mined with the Cinder Pick drop what a furnace would make from them. Newer versions edit the block drops
     * event; here a global loot modifier (data/forge/loot_modifiers/global_loot_modifiers.json) smelts block loot.
     */
    public static final net.minecraftforge.registries.DeferredRegister<com.mojang.serialization.Codec<? extends net.minecraftforge.common.loot.IGlobalLootModifier>> LOOT_MODIFIERS =
        net.minecraftforge.registries.DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, FinisTerrae.MODID);
    public static final net.minecraftforge.registries.RegistryObject<com.mojang.serialization.Codec<CinderSmelt>> CINDER_SMELT =
        LOOT_MODIFIERS.register("cinder_pick_smelt", () -> CinderSmelt.CODEC);

    public static final class CinderSmelt extends net.minecraftforge.common.loot.LootModifier {
        public static final com.mojang.serialization.Codec<CinderSmelt> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(
            i -> codecStart(i).apply(i, CinderSmelt::new));

        public CinderSmelt(net.minecraft.world.level.storage.loot.predicates.LootItemCondition[] conditions) {
            super(conditions);
        }

        @Override
        protected it.unimi.dsi.fastutil.objects.ObjectArrayList<ItemStack> doApply(
                it.unimi.dsi.fastutil.objects.ObjectArrayList<ItemStack> loot, net.minecraft.world.level.storage.loot.LootContext ctx) {
            ItemStack tool = ctx.getParamOrNull(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL);
            if (tool == null || !tool.is(FTNewGear.CINDER_PICK.get())
                || !ctx.hasParam(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_STATE)) {
                return loot;
            }
            ServerLevel level = ctx.getLevel();
            for (int k = 0; k < loot.size(); k++) {
                ItemStack in = loot.get(k);
                net.minecraft.world.SimpleContainer box = new net.minecraft.world.SimpleContainer(in);
                int slot = k;
                level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, box, level).ifPresent(r -> {
                    ItemStack out = r.assemble(box, level.registryAccess());
                    if (!out.isEmpty()) {
                        out.setCount(out.getCount() * in.getCount());
                        loot.set(slot, out);
                    }
                });
            }
            return loot;
        }

        @Override
        public com.mojang.serialization.Codec<? extends net.minecraftforge.common.loot.IGlobalLootModifier> codec() {
            return CINDER_SMELT.get();
        }
    }
}
