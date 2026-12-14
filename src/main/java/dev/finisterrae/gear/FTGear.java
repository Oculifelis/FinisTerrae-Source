package dev.finisterrae.gear;


import dev.finisterrae.port.Armor;
import dev.finisterrae.port.Extras;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import dev.finisterrae.port.Reg;import dev.finisterrae.FinisTerrae;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Boss bag gear: four pieces per Citadel boss. Each bag gives one piece, picked from the item tag
 * finisterrae:boss_gear/&lt;boss&gt; by its loot table. Effect numbers live in finisterrae/gear/&lt;item&gt;.json.
 */
public final class FTGear {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);

    public static final Holder<ArmorMaterial> WARDENS_COWL_MATERIAL = Armor.material("wardens_cowl", 2, 5, 6, 2, 6,
        15, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, TagKey.create(Registries.ITEM, FinisTerrae.id("repairs_wardens_cowl")));
    public static final Holder<ArmorMaterial> GOLEM_PLATE_MATERIAL = Armor.material("golem_plate", 3, 6, 7, 3, 7,
        12, SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.05F, TagKey.create(Registries.ITEM, FinisTerrae.id("repairs_golem_plate")));

    // Reliquary Warden
    public static final DeferredItem<ReliquaryMaceItem> RELIQUARY_MACE = Reg.item(ITEMS, "reliquary_mace", ReliquaryMaceItem::new,
        p -> weapon(p, 900, 8.0, -3.1));
    public static final DeferredItem<TetherChainItem> TETHER_CHAIN = Reg.item(ITEMS, "tether_chain", TetherChainItem::new,
        p -> gear(p).durability(250));
    public static final DeferredItem<GearItem> BONEPRIEST_CENSER = carried("bonepriest_censer");
    public static final DeferredItem<GearArmorItem> WARDENS_COWL = Reg.item(ITEMS, "wardens_cowl",
        p -> new GearArmorItem(WARDENS_COWL_MATERIAL, ArmorItem.Type.HELMET, p), p -> Armor.props(gear(p), 25, ArmorItem.Type.HELMET));

    // Orrery
    public static final DeferredItem<StarshardWandItem> STARSHARD_WAND = Reg.item(ITEMS, "starshard_wand", StarshardWandItem::new,
        p -> gear(p).durability(320));
    public static final DeferredItem<GearItem> ORRERY_CHARM = carried("orrery_charm");
    public static final DeferredItem<GearItem> RING_OF_ORBITS = carried("ring_of_orbits");
    public static final DeferredItem<VoidAstrolabeItem> VOID_ASTROLABE = Reg.item(ITEMS, "void_astrolabe", VoidAstrolabeItem::new,
        p -> gear(p).stacksTo(1));

    // Chain Warden
    public static final DeferredItem<ChainFlailItem> CHAIN_FLAIL = Reg.item(ITEMS, "chain_flail", ChainFlailItem::new,
        p -> weapon(p, 800, 6.0, -2.9, 2.0));
    public static final DeferredItem<GrappleChainItem> GRAPPLE_CHAIN = Reg.item(ITEMS, "grapple_chain", GrappleChainItem::new,
        p -> gear(p).durability(250));
    public static final DeferredItem<GearItem> WARDENS_LINKS = carried("wardens_links");
    public static final DeferredItem<GearItem> SERPENT_COIL = carried("serpent_coil");

    // Shulker Golem
    public static final DeferredItem<GearArmorItem> GOLEM_PLATE = Reg.item(ITEMS, "golem_plate",
        p -> new GearArmorItem(GOLEM_PLATE_MATERIAL, ArmorItem.Type.CHESTPLATE, p), p -> Armor.props(gear(p), 30, ArmorItem.Type.CHESTPLATE));
    public static final DeferredItem<com.fundamentum.shield.ShieldTypeItem> SHELL_SHIELD = Reg.item(ITEMS, "shell_shield",
        com.fundamentum.shield.ShieldTypeItem::new,
        p -> com.fundamentum.shield.ShieldTypeItem.properties(gear(p)).durability(500));
    public static final DeferredItem<LevitationGauntletItem> LEVITATION_GAUNTLET = Reg.item(ITEMS, "levitation_gauntlet",
        LevitationGauntletItem::new, p -> weapon(p, 600, 5.0, -2.2));
    public static final DeferredItem<GearItem> GOLEM_CORE = carried("golem_core");

    public static final List<DeferredItem<? extends Item>> ALL = List.of(RELIQUARY_MACE, TETHER_CHAIN, BONEPRIEST_CENSER, WARDENS_COWL,
        STARSHARD_WAND, ORRERY_CHARM, RING_OF_ORBITS, VOID_ASTROLABE, CHAIN_FLAIL, GRAPPLE_CHAIN, WARDENS_LINKS, SERPENT_COIL,
        GOLEM_PLATE, SHELL_SHIELD, LEVITATION_GAUNTLET, GOLEM_CORE);

    private FTGear() {}

    private static Item.Properties gear(Item.Properties p) {
        return p.rarity(Rarity.RARE).fireResistant();
    }

    private static DeferredItem<GearItem> carried(String name) {
        return Reg.item(ITEMS, name, p -> new GearItem(p, true), p -> gear(p).stacksTo(1));
    }

    /** A melee weapon: attack damage and speed as the totals shown in the tooltip. */
    static Item.Properties weapon(Item.Properties p, int durability, double damage, double speed) {
        return weapon(p, durability, damage, speed, 0.0);
    }

    /** As above, with extra entity reach in blocks (survival and creative alike). */
    private static Item.Properties weapon(Item.Properties p, int durability, double damage, double speed, double extraReach) {
        ItemAttributeModifiers.Builder b = ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damage - 1.0,
                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, speed,
                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        if (extraReach != 0.0) {
            b.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(FinisTerrae.id("weapon_reach"), extraReach,
                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        }
        return Extras.weapon(Extras.enchantable(gear(p).durability(durability), 15), 1).attributes(b.build());
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(FTGear::tabs);
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            for (DeferredItem<? extends Item> i : ALL) {
                event.accept(i.get());
            }
        }
    }
}
