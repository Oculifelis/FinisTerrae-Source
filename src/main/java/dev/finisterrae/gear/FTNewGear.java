package dev.finisterrae.gear;

import com.fundamentum.shield.ShieldTypeItem;
import com.fundamentum.thrown.ThrownWeaponItem;
import dev.finisterrae.FinisTerrae;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.tags.TagKey;
import dev.finisterrae.port.Extras;
import dev.finisterrae.port.Reg;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The ten rare pieces added by the overhaul: Shell Buckler, Captain's Hook, Captain's Spyglass, Ship's Bell, Nacre
 * Discus, Ink Horn, Titan Knuckles, Tide Glass, Halo Circlet and Cinder Pick. The shield, hook, thrown and gauntlet
 * stats are Fundamentum data (data/finisterrae/fundamentum/); the other numbers are in finisterrae/gear/&lt;item&gt;.json
 * and the effects run in {@link NewGearItems} and {@link NewGearEvents}.
 */
public final class FTNewGear {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);

    public static final DeferredItem<ShieldTypeItem> SHELL_BUCKLER = Reg.item(ITEMS, "shell_buckler", ShieldTypeItem::new,
        p -> ShieldTypeItem.properties(rare(p)).durability(380));
    public static final DeferredItem<GearItem> CAPTAINS_HOOK = Reg.item(ITEMS, "captains_hook", GearItem::new,
        p -> rare(p).stacksTo(1).durability(320));
    public static final DeferredItem<NewGearItems.CaptainsSpyglass> CAPTAINS_SPYGLASS = Reg.item(ITEMS, "captains_spyglass",
        NewGearItems.CaptainsSpyglass::new, p -> rare(p).stacksTo(1));
    public static final DeferredItem<NewGearItems.ShipsBell> SHIPS_BELL = Reg.item(ITEMS, "ships_bell",
        NewGearItems.ShipsBell::new, p -> rare(p).stacksTo(1));
    public static final DeferredItem<ThrownWeaponItem> NACRE_DISCUS = Reg.item(ITEMS, "nacre_discus", ThrownWeaponItem::new,
        p -> rare(p).stacksTo(1).durability(240));
    public static final DeferredItem<NewGearItems.InkHorn> INK_HORN = Reg.item(ITEMS, "ink_horn",
        NewGearItems.InkHorn::new, p -> rare(p).stacksTo(1));
    public static final DeferredItem<NewGearItems.TitanKnuckles> TITAN_KNUCKLES = Reg.item(ITEMS, "titan_knuckles",
        NewGearItems.TitanKnuckles::new, p -> FTGear.weapon(rare(p), 900, 6.5, -2.4));
    public static final DeferredItem<NewGearItems.TideGlass> TIDE_GLASS = Reg.item(ITEMS, "tide_glass",
        NewGearItems.TideGlass::new, p -> rare(p).stacksTo(1));
    public static final DeferredItem<GearItem> HALO_CIRCLET = Reg.item(ITEMS, "halo_circlet", GearItem::new,
        p -> rare(p).stacksTo(1));
    public static final DeferredItem<NewGearItems.CinderPick> CINDER_PICK = Reg.item(ITEMS, "cinder_pick",
        NewGearItems.CinderPick::new, p -> Extras.weapon(Extras.enchantable(Extras.repairable(rare(p).durability(Tiers.DIAMOND.getUses())
            .component(DataComponents.TOOL, Tiers.DIAMOND.createToolProperties(BlockTags.MINEABLE_WITH_PICKAXE))
            .attributes(PickaxeItem.createAttributes(Tiers.DIAMOND, 1.0F, -2.8F)),
            () -> Ingredient.of(TagKey.create(Registries.ITEM, FinisTerrae.id("repairs_cinder_pick")))),
            Tiers.DIAMOND.getEnchantmentValue()), 2));

    public static final List<DeferredItem<? extends Item>> ALL = List.of(SHELL_BUCKLER, CAPTAINS_HOOK, CAPTAINS_SPYGLASS,
        SHIPS_BELL, NACRE_DISCUS, INK_HORN, TITAN_KNUCKLES, TIDE_GLASS, HALO_CIRCLET, CINDER_PICK);

    private FTNewGear() {}

    private static Item.Properties rare(Item.Properties p) {
        return p.rarity(Rarity.RARE).fireResistant();
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(FTNewGear::tabs);
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            ALL.forEach(i -> event.accept(i.get()));
        }
    }
}
