package dev.finisterrae.phasef;

import com.mojang.serialization.Codec;
import dev.finisterrae.FinisTerrae;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Hangs clusters of barnacles, pearls and glow crowns from the bottom of an island, with now and then an Abyssal Salvage
 * Cache dangling on a chain. The placement origin is a random point between Y 0 and 42; the feature climbs to the first
 * island underside above it.
 */
public class AbyssalUndersideFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceKey<LootTable> SALVAGE = ResourceKey.create(Registries.LOOT_TABLE,
        FinisTerrae.id("chests/abyssal_salvage"));
    private static final String[] CLUSTER = {"rim_barnacles", "rim_barnacles", "nacre_shell", "giant_pearl", "glow_crown",
        "void_iron_block", "void_gold"};

    public AbyssalUndersideFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private static BlockState block(String name) {
        return BuiltInRegistries.BLOCK.getValue(FinisTerrae.id(name)).defaultBlockState();
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource random = ctx.random();
        BlockPos.MutableBlockPos p = ctx.origin().mutable();
        if (!level.isEmptyBlock(p)) {
            return false;
        }
        // Climb to the underside of the island above.
        int climbed = 0;
        while (level.isEmptyBlock(p) && climbed < 24 && p.getY() < 70) {
            p.move(0, 1, 0);
            climbed++;
        }
        if (level.isEmptyBlock(p) || !level.getBlockState(p).isSolidRender()) {
            return false;
        }
        BlockPos anchor = p.below().immutable();
        if (random.nextInt(6) == 0) {
            return cache(level, anchor, random);
        }
        // A hanging cluster: a tapering column with side nubs.
        int length = 3 + random.nextInt(6);
        boolean placed = false;
        for (int i = 0; i < length; i++) {
            BlockPos at = anchor.below(i);
            if (!level.isEmptyBlock(at)) {
                break;
            }
            level.setBlock(at, block(CLUSTER[random.nextInt(CLUSTER.length)]), 2);
            placed = true;
            if (i < length - 2 && random.nextInt(3) == 0) {
                BlockPos side = at.relative(net.minecraft.core.Direction.Plane.HORIZONTAL.getRandomDirection(random));
                if (level.isEmptyBlock(side)) {
                    level.setBlock(side, block(CLUSTER[random.nextInt(CLUSTER.length)]), 2);
                }
            }
        }
        return placed;
    }

    /** A chest hung from the island on a chain, with a nacre cap above it. */
    private boolean cache(WorldGenLevel level, BlockPos anchor, RandomSource random) {
        int chain = 3 + random.nextInt(4);
        for (int i = 0; i <= chain + 1; i++) {
            if (!level.isEmptyBlock(anchor.below(i))) {
                return false;
            }
        }
        for (int i = 0; i < chain; i++) {
            level.setBlock(anchor.below(i), Blocks.IRON_CHAIN.defaultBlockState(), 2);
        }
        BlockPos chest = anchor.below(chain);
        level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2);
        BlockEntity be = level.getBlockEntity(chest);
        if (be instanceof RandomizableContainer container) {
            container.setLootTable(SALVAGE, random.nextLong());
        }
        level.setBlock(chest.below(), block("nacre_shell"), 2);
        return true;
    }
}
