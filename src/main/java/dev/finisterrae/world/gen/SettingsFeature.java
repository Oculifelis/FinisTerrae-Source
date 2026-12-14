package dev.finisterrae.world.gen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * A feature kind whose settings record is read from the feature JSON. The registered feature type is {@link #codec()}:
 * the settings fields sit next to "type" in data/&lt;ns&gt;/worldgen/feature, and each decoded entry is a {@link Placed}.
 */
public abstract class SettingsFeature<C> {
    private final MapCodec<Placed<C>> codec;

    protected SettingsFeature(Codec<C> settingsCodec) {
        this.codec = MapCodec.assumeMapUnsafe(settingsCodec).xmap(c -> new Placed<>(this, c), Placed::config);
    }

    public MapCodec<Placed<C>> codec() {
        return codec;
    }

    public abstract boolean place(FeaturePlaceContext<C> ctx);

    protected void setBlock(LevelWriter level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 3);
    }

    /** One feature entry: its kind and its settings. */
    public record Placed<C>(SettingsFeature<C> kind, C config) implements Feature {
        @Override
        public MapCodec<Placed<C>> codec() {
            return kind.codec();
        }

        @Override
        public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
            return kind.place(new FeaturePlaceContext<>(level, chunkGenerator, random, origin, config));
        }
    }
}
