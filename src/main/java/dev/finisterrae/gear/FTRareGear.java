package dev.finisterrae.gear;


import dev.finisterrae.port.Reg;import dev.finisterrae.sound.FTSounds;
import com.fundamentum.whip.WhipDefinition;
import com.fundamentum.whip.Whips;
import dev.finisterrae.FinisTerrae;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import dev.finisterrae.port.Extras;
import dev.finisterrae.port.PortItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Rare gear with its own models: the Spine Whip (a Fundamentum whip), the Narwhal Lance and Leviathan Harpoon (spears,
 * listed in Fundamentum's spears tag; the harpoon can be thrown through Fundamentum's spear_throws table), the Mandible
 * Scythe (a Fundamentum scythe through its scythes table and tag), the Captain's Cutlass, Fallow Longbow, Chorus Crook,
 * Veilwing Cape (worn in the Curios back slot) and the Keeper's Lantern (a placeable lantern, light 15, standing or
 * hanging). Their effects run in {@link RareGearEvents}; the numbers are data in data/finisterrae/finisterrae/gear/.
 * The whip's tuning can be changed by datapacks through Fundamentum's whips table.
 */
public final class FTRareGear {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FinisTerrae.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);

    public static final DeferredItem<Item> SPINE_WHIP = Reg.simpleItem(ITEMS, "spine_whip",
        p -> p.stacksTo(1).rarity(Rarity.RARE).fireResistant());

    /** A diamond-tier spear with a little more reach in its charge than vanilla's diamond spear. */
    public static final DeferredItem<PortItem> NARWHAL_LANCE = Reg.item(ITEMS, "narwhal_lance", PortItem::new,
        p -> Extras.spear(p, Tiers.DIAMOND, 1.05F)
            .rarity(Rarity.RARE).fireResistant());

    /** Every third hit sends a ghost slash ahead. */
    public static final DeferredItem<GearItem> CAPTAINS_CUTLASS = Reg.item(ITEMS, "captains_cutlass", GearItem::new,
        p -> Extras.sword(p, Tiers.DIAMOND, 3.0F, -2.2F).rarity(Rarity.RARE).fireResistant());

    /** A bow whose arrows root the mob they hit. */
    public static final DeferredItem<FallowLongbowItem> FALLOW_LONGBOW = Reg.item(ITEMS, "fallow_longbow",
        FallowLongbowItem::new, p -> p.durability(640).rarity(Rarity.RARE).fireResistant());

    /** A staff that swaps places with the mob it hits. */
    public static final DeferredItem<ChorusCrookItem> CHORUS_CROOK = Reg.item(ITEMS, "chorus_crook", ChorusCrookItem::new,
        p -> Extras.sword(p, Tiers.IRON, 2.0F, -2.6F).rarity(Rarity.RARE).fireResistant());

    /** Worn in the Curios back slot: sneaking in mid-air glides slowly down. */
    public static final DeferredItem<GearItem> VEILWING_CAPE = Reg.item(ITEMS, "veilwing_cape", GearItem::new,
        p -> p.stacksTo(1).rarity(Rarity.RARE).fireResistant());

    /** A thrown spear; a mob it hits is hooked and reeled in toward the thrower. */
    public static final DeferredItem<GearItem> LEVIATHAN_HARPOON = Reg.item(ITEMS, "leviathan_harpoon", GearItem::new,
        p -> Extras.spear(p, Tiers.DIAMOND, 1.0F)
            .rarity(Rarity.RARE).fireResistant());

    /** A Fundamentum scythe; a full swing holds the mob hit in place. */
    public static final DeferredItem<GearItem> MANDIBLE_SCYTHE = Reg.item(ITEMS, "mandible_scythe", GearItem::new,
        p -> Extras.sword(p, Tiers.DIAMOND, 4.0F, -3.0F).rarity(Rarity.RARE).fireResistant());

    public static final DeferredBlock<LanternBlock> KEEPERS_LANTERN = Reg.block(BLOCKS, "keepers_lantern", LanternBlock::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).forceSolidOn().strength(1.5F)
            .sound(SoundType.LANTERN).lightLevel(s -> 15).noOcclusion().pushReaction(PushReaction.DESTROY));
    public static final DeferredItem<BlockItem> KEEPERS_LANTERN_ITEM = Reg.blockItem(ITEMS, KEEPERS_LANTERN,
        p -> p.rarity(Rarity.RARE).fireResistant());

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        // The lash is painted in the texture, so the cord colours stay white (Fundamentum multiplies them in). Between
        // swings the lash hangs coiled in loops under the handle.
        Whips.register(FinisTerrae.id("spine_whip"), WhipDefinition.builder(FinisTerrae.id("spine_whip"))
            .tuning(t -> t.damage(7.0).length(4.8).sweep(true).maxTargets(6))
            .texture(FinisTerrae.id("textures/entity/whip/spine_whip.png"))
            .color(0xFFFFFFFF)
            .tipColor(0xFFFFFFFF)
            .coiled()
            .sounds(FTSounds.ev("item.spine_whip.swing"), FTSounds.ev("item.spine_whip.crack"))
            .build());
        modBus.addListener(FTRareGear::tabs);
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(SPINE_WHIP.get());
            event.accept(NARWHAL_LANCE.get());
            event.accept(LEVIATHAN_HARPOON.get());
            event.accept(MANDIBLE_SCYTHE.get());
            event.accept(CAPTAINS_CUTLASS.get());
            event.accept(FALLOW_LONGBOW.get());
            event.accept(CHORUS_CROOK.get());
            event.accept(VEILWING_CAPE.get());
        } else if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(KEEPERS_LANTERN_ITEM.get());
        }
    }

    private FTRareGear() {}
}
