package dev.finisterrae.registry;


import dev.finisterrae.port.Reg;import dev.finisterrae.FinisTerrae;
import dev.finisterrae.dungeon.BossBagItem;
import dev.finisterrae.dungeon.BossMarkerBlockEntity;
import dev.finisterrae.dungeon.LiftPadBlock;
import dev.finisterrae.dungeon.LiftPadBlockEntity;
import dev.finisterrae.dungeon.MarkerBlock;
import dev.finisterrae.dungeon.RoomMarkerBlockEntity;
import dev.finisterrae.dungeon.SealSocketBlock;
import dev.finisterrae.dungeon.SealSocketBlockEntity;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Citadel dungeon's blocks, block entities and items: spawn markers, seal door, shortcut lift, seals and bags. */
public final class FTDungeon {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FinisTerrae.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FinisTerrae.MODID);

    public static final DeferredBlock<MarkerBlock> ROOM_MARKER = Reg.block(BLOCKS, "room_marker",
        p -> new MarkerBlock(p, FTDungeon.ROOM_MARKER_ENTITY), FTDungeon::markerProps);
    public static final DeferredBlock<MarkerBlock> BOSS_MARKER = Reg.block(BLOCKS, "boss_marker",
        p -> new MarkerBlock(p, FTDungeon.BOSS_MARKER_ENTITY), FTDungeon::markerProps);
    public static final DeferredBlock<SealSocketBlock> SEAL_SOCKET = Reg.block(BLOCKS, "seal_socket", SealSocketBlock::new,
        () -> unbreakable().lightLevel(s -> s.getValue(SealSocketBlock.FILLED) ? 9 : 2));
    public static final DeferredBlock<Block> SEAL_WALL = Reg.block(BLOCKS, "seal_wall", Block::new,
        () -> unbreakable().lightLevel(s -> 4));
    public static final DeferredBlock<LiftPadBlock> LIFT_PAD = Reg.block(BLOCKS, "lift_pad", LiftPadBlock::new,
        () -> unbreakable().lightLevel(s -> s.getValue(LiftPadBlock.ACTIVE) ? 12 : 0));

    public static final Supplier<BlockEntityType<RoomMarkerBlockEntity>> ROOM_MARKER_ENTITY = BLOCK_ENTITIES.register(
        "room_marker", () -> BlockEntityType.Builder.of(RoomMarkerBlockEntity::new, ROOM_MARKER.get()).build(null));
    public static final Supplier<BlockEntityType<BossMarkerBlockEntity>> BOSS_MARKER_ENTITY = BLOCK_ENTITIES.register(
        "boss_marker", () -> BlockEntityType.Builder.of(BossMarkerBlockEntity::new, BOSS_MARKER.get()).build(null));
    public static final Supplier<BlockEntityType<SealSocketBlockEntity>> SEAL_SOCKET_ENTITY = BLOCK_ENTITIES.register(
        "seal_socket", () -> BlockEntityType.Builder.of(SealSocketBlockEntity::new, SEAL_SOCKET.get()).build(null));
    public static final Supplier<BlockEntityType<LiftPadBlockEntity>> LIFT_PAD_ENTITY = BLOCK_ENTITIES.register(
        "lift_pad", () -> BlockEntityType.Builder.of(LiftPadBlockEntity::new, LIFT_PAD.get()).build(null));

    public static final DeferredItem<BlockItem> SEAL_SOCKET_ITEM = ITEMS.registerSimpleBlockItem(SEAL_SOCKET);
    public static final DeferredItem<BlockItem> SEAL_WALL_ITEM = ITEMS.registerSimpleBlockItem(SEAL_WALL);
    public static final DeferredItem<BlockItem> LIFT_PAD_ITEM = ITEMS.registerSimpleBlockItem(LIFT_PAD);

    /** Seals: one per Citadel miniboss, set into the sockets of the seal door. */
    public static final DeferredItem<Item> CRYPT_SEAL = seal("crypt_seal");
    public static final DeferredItem<Item> STAR_SEAL = seal("star_seal");
    public static final DeferredItem<Item> CHAIN_SEAL = seal("chain_seal");

    /** Boss bags: each rolls loot_table gameplay/boss_bag/&lt;name&gt;. */
    public static final DeferredItem<BossBagItem> RELIQUARY_WARDEN_BAG = bag("reliquary_warden_bag", Rarity.UNCOMMON);
    public static final DeferredItem<BossBagItem> ORRERY_BAG = bag("orrery_bag", Rarity.UNCOMMON);
    public static final DeferredItem<BossBagItem> CHAIN_WARDEN_BAG = bag("chain_warden_bag", Rarity.UNCOMMON);
    public static final DeferredItem<BossBagItem> SHULKER_GOLEM_BAG = bag("shulker_golem_bag", Rarity.RARE);

    private FTDungeon() {}

    private static DeferredItem<Item> seal(String name) {
        return Reg.item(ITEMS, name, Item::new, p -> p.stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant());
    }

    private static DeferredItem<BossBagItem> bag(String name, Rarity rarity) {
        return Reg.item(ITEMS, name, BossBagItem::new, p -> p.stacksTo(16).rarity(rarity).fireResistant());
    }

    private static BlockBehaviour.Properties unbreakable() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(-1.0F, 3600000.0F)
            .pushReaction(PushReaction.BLOCK).sound(SoundType.DEEPSLATE_TILES);
    }

    private static BlockBehaviour.Properties markerProps() {
        return BlockBehaviour.Properties.of().noCollission().noOcclusion().strength(-1.0F, 3600000.0F)
            .pushReaction(PushReaction.BLOCK);
    }

    public static void register(net.neoforged.bus.api.IEventBus modBus) {
        BLOCKS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(FTDungeon::tabs);
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (DeferredItem<?> i : List.of(CRYPT_SEAL, STAR_SEAL, CHAIN_SEAL, RELIQUARY_WARDEN_BAG, ORRERY_BAG,
                CHAIN_WARDEN_BAG, SHULKER_GOLEM_BAG)) {
                event.accept(i.get());
            }
        }
    }
}
