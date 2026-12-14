package dev.finisterrae.ashen;

import dev.finisterrae.world.gen.SettingsFeature;
import com.mojang.serialization.MapCodec;
import dev.finisterrae.FinisTerrae;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The two burnt End biomes. Ashen Strata: charred end stone islands whose flanks show tilted bands of ash and flint
 * (strata feature, tuned in data/finisterrae/worldgen/configured_feature/ashen_strata.json). Ember Craters: end stone
 * pocked with burn craters whose floors and rims hold glowing ember ash (ember_crater.json). Both biomes are placed by the
 * end slice table (data/finisterrae/finisterrae/end_slices).
 */
public final class FTAshen {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FinisTerrae.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES = DeferredRegister.create(Registries.FEATURE_TYPE, FinisTerrae.MODID);

    public static final DeferredBlock<Block> CHARRED_END_STONE = BLOCKS.registerBlock("charred_end_stone", Block::new,
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE).mapColor(MapColor.COLOR_BLACK));
    public static final DeferredBlock<Block> SCORCHED_END_STONE = BLOCKS.registerBlock("scorched_end_stone", Block::new,
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE).mapColor(MapColor.TERRACOTTA_BROWN));
    public static final DeferredBlock<EmberAshBlock> EMBER_ASH = BLOCKS.registerBlock("ember_ash", EmberAshBlock::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.6F).sound(SoundType.SOUL_SOIL)
            .lightLevel(s -> 7));
    public static final DeferredBlock<AshLayerBlock> ASH_LAYER = BLOCKS.registerBlock("ash_layer", AshLayerBlock::new,
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.SNOW).mapColor(MapColor.COLOR_LIGHT_GRAY).sound(SoundType.SAND));

    public static final DeferredItem<BlockItem> CHARRED_END_STONE_ITEM = ITEMS.registerSimpleBlockItem(CHARRED_END_STONE);
    public static final DeferredItem<BlockItem> SCORCHED_END_STONE_ITEM = ITEMS.registerSimpleBlockItem(SCORCHED_END_STONE);
    public static final DeferredItem<BlockItem> EMBER_ASH_ITEM = ITEMS.registerSimpleBlockItem(EMBER_ASH);
    public static final DeferredItem<BlockItem> ASH_LAYER_ITEM = ITEMS.registerSimpleBlockItem(ASH_LAYER);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SettingsFeature.Placed<StrataFeature.Config>>> STRATA = FEATURES.register("strata",
        () -> new StrataFeature(StrataFeature.Config.CODEC).codec());
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SettingsFeature.Placed<EmberCraterFeature.Config>>> EMBER_CRATER = FEATURES.register("ember_crater",
        () -> new EmberCraterFeature(EmberCraterFeature.Config.CODEC).codec());

    private FTAshen() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        FEATURES.register(modBus);
        modBus.addListener(FTAshen::tabs);
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(CHARRED_END_STONE_ITEM.get());
            event.accept(SCORCHED_END_STONE_ITEM.get());
            event.accept(EMBER_ASH_ITEM.get());
            event.accept(ASH_LAYER_ITEM.get());
        }
    }
}
