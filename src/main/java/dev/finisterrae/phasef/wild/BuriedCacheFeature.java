package dev.finisterrae.phasef.wild;

import net.minecraft.resources.ResourceLocation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * A container left by the tide, half buried: it stands on the ground with drifted cover heaped against two or three of its
 * sides, and holds loot_table. Only on ground whose top block is cover.
 */
public class BuriedCacheFeature extends Feature<BuriedCacheFeature.Config> {
    public record Config(BlockState container, BlockState cover, ResourceLocation lootTable) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockState.CODEC.fieldOf("container").forGetter(Config::container),
            BlockState.CODEC.fieldOf("cover").forGetter(Config::cover),
            ResourceLocation.CODEC.fieldOf("loot_table").forGetter(Config::lootTable)
        ).apply(i, Config::new));
    }

    public BuriedCacheFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> ctx) {
        WorldGenLevel level = ctx.level();
        Config c = ctx.config();
        RandomSource random = ctx.random();
        BlockPos o = ctx.origin();
        int top = Rim.top(level, o.getX(), o.getZ());
        if (top <= level.getMinBuildHeight() + 2) {
            return false;
        }
        BlockPos ground = new BlockPos(o.getX(), top, o.getZ());
        if (!level.getBlockState(ground).is(c.cover().getBlock())) {
            return false;
        }
        BlockPos at = ground.above();
        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockState state = c.container();
        if (state.hasProperty(ChestBlock.FACING)) {
            state = state.setValue(ChestBlock.FACING, facing);
        }
        level.setBlock(at, state, 2);
        net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity.setLootTable(level, random, at, c.lootTable());
        int heaped = 0;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (d == facing || (heaped >= 2 && random.nextBoolean())) {
                continue;
            }
            BlockPos p = at.relative(d);
            if (level.getBlockState(p).isAir() && !level.getBlockState(p.below()).isAir()) {
                level.setBlock(p, c.cover(), 2);
                heaped++;
            }
        }
        return true;
    }
}
