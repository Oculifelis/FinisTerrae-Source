package dev.finisterrae.phasee;


import dev.finisterrae.port.Reg;import dev.finisterrae.FinisTerrae;
import dev.finisterrae.config.FTModules;
import dev.finisterrae.FinisTerrae;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import dev.finisterrae.port.reg.DeferredHolder;
import dev.finisterrae.port.reg.DeferredItem;
import dev.finisterrae.port.reg.DeferredRegister;

/**
 * Rifts, rift shards, the shard tools (Rift Anchor, Shard Lens, Rift Tether, Rift Pouch, Shard Compass) and the void
 * merchant. Rules live in data/finisterrae/finisterrae/rift_rules (see {@link Rifts}), anchor_rules (see {@link Anchors}),
 * lens_rules (see {@link Lenses}), merchant_rules and merchant_trades (see {@link Merchants}).
 */
public final class FTPhaseE {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);
    public static final dev.finisterrae.port.Entities ENTITIES = dev.finisterrae.port.Entities.create(FinisTerrae.MODID);

    public static final DeferredHolder<net.minecraft.world.entity.EntityType<?>, EntityType<Rift>> RIFT = ENTITIES.registerEntityType("rift",
        Rift::new, MobCategory.MISC, b -> b.noSave().fireImmune().sized(1.6F, 2.6F).clientTrackingRange(10).updateInterval(10));

    public static final DeferredHolder<net.minecraft.world.entity.EntityType<?>, EntityType<VoidMerchant>> VOID_MERCHANT = ENTITIES.registerEntityType(
        "void_merchant", VoidMerchant::new, MobCategory.CREATURE, 2.6F, b -> b.sized(0.8F, 2.9F).clientTrackingRange(10));

    public static final DeferredItem<Item> RIFT_SHARD = Reg.item(ITEMS, "rift_shard", Item::new, p -> p.rarity(Rarity.UNCOMMON));
    public static final DeferredItem<RiftAnchorItem> RIFT_ANCHOR = Reg.item(ITEMS, "rift_anchor", RiftAnchorItem::new,
        p -> p.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<RiftTetherItem> RIFT_TETHER = Reg.item(ITEMS, "rift_tether", RiftTetherItem::new,
        p -> p.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<RiftPouchItem> RIFT_POUCH = Reg.item(ITEMS, "rift_pouch", RiftPouchItem::new,
        p -> p.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<ShardLensItem> SHARD_LENS = Reg.item(ITEMS, "shard_lens", ShardLensItem::new,
        p -> p.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<ShardCompassItem> SHARD_COMPASS = Reg.item(ITEMS, "shard_compass", ShardCompassItem::new,
        p -> p.stacksTo(1).rarity(Rarity.UNCOMMON));

    private FTPhaseE() {}

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(FTPhaseE::tabs);
        modBus.addListener(FTPhaseE::attributes);
        Rifts.init();
        if (FTModules.on(FTModules.RIFTS)) {
            MinecraftForge.EVENT_BUS.addListener(Rifts::tick);
            MinecraftForge.EVENT_BUS.addListener(Rifts::damage);
            MinecraftForge.EVENT_BUS.addListener(Rifts::fished);
        }
        Anchors.init();
        MinecraftForge.EVENT_BUS.addListener(Anchors::tick);
        MinecraftForge.EVENT_BUS.addListener(Anchors::damage);
        MinecraftForge.EVENT_BUS.addListener(Anchors::fall);
        MinecraftForge.EVENT_BUS.addListener(Anchors::logout);
        Lenses.init();
        Compasses.init();
        Merchants.init();
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(VOID_MERCHANT.get(), VoidMerchant.attributes().build());
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(RIFT_SHARD.get());
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(RIFT_ANCHOR.get());
            event.accept(SHARD_LENS.get());
            event.accept(SHARD_COMPASS.get());
            event.accept(RIFT_TETHER.get());
            event.accept(RIFT_POUCH.get());
        }
    }
}
