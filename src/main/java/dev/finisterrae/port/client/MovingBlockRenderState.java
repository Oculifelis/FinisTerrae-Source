package dev.finisterrae.port.client;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;

/** A block drawn away from its grid cell, lit as if it stood at blockPos. */
public class MovingBlockRenderState {
    public BlockPos randomSeedPos = BlockPos.ZERO;
    public BlockPos blockPos = BlockPos.ZERO;
    public BlockState blockState;
    public Holder<Biome> biome;
    public LevelLightEngine lightEngine;
    public Level level;
}
