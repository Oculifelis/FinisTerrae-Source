package dev.finisterrae.phasef.wild;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Opens and shuts a giant clam in two steps. begin() lifts the lid, mantle and pearl out of the world (the clam renderer
 * draws them moving), and settle() puts them back as placed blocks in their new spots. Only clam blocks and air are ever
 * touched, so nothing a player built in the way is lost.
 */
public final class ClamMotion {
    private ClamMotion() {}

    /** The area a clam's moving parts can reach, as a radius round the core. */
    public static int reach(int size) {
        return size * 2 + 3;
    }

    /** Starts a move toward open or shut. The core turns invisible and the parts that move are removed. */
    public static void begin(Level level, BlockPos core, boolean open) {
        BlockState state = level.getBlockState(core);
        if (!(state.getBlock() instanceof GiantPearlBlock) || !state.getValue(GiantPearlBlock.CORE)) {
            return;
        }
        Direction facing = state.getValue(GiantPearlBlock.FACING);
        int size = state.getValue(GiantPearlBlock.SIZE);
        boolean from = !open;
        Set<BlockPos> bowl = new HashSet<>(ClamShape.bowl(size, facing));
        for (BlockPos off : ClamShape.lid(size, facing, from)) {
            if (!bowl.contains(off)) {
                clear(level, core.offset(off), ClamBlocks.shell().getBlock());
            }
        }
        if (from) {
            for (BlockPos off : ClamShape.mantle(size, facing)) {
                clear(level, core.offset(off), ClamBlocks.mantle().getBlock());
            }
        }
        for (BlockPos off : ClamShape.pearl(from)) {
            if (!off.equals(BlockPos.ZERO)) {
                clear(level, core.offset(off), state.getBlock());
            }
        }
        if (level.getBlockEntity(core) instanceof ClamCoreBlockEntity be) {
            be.start = level.getGameTime();
            be.opening = open;
            be.setChanged();
        }
        level.setBlock(core, state.setValue(GiantPearlBlock.MOVING, true).setValue(GiantPearlBlock.OPEN, from), Block.UPDATE_CLIENTS);
    }

    /** Ends a move: clears both layouts' moving parts and places the open or shut layout. Also used to snap a clam at once. */
    public static void settle(LevelAccessor level, BlockPos core, boolean open) {
        BlockState state = level.getBlockState(core);
        if (!(state.getBlock() instanceof GiantPearlBlock) || !state.getValue(GiantPearlBlock.CORE)) {
            return;
        }
        Direction facing = state.getValue(GiantPearlBlock.FACING);
        int size = state.getValue(GiantPearlBlock.SIZE);
        Block shell = ClamBlocks.shell().getBlock();
        Block mantle = ClamBlocks.mantle().getBlock();
        Set<BlockPos> bowl = new HashSet<>(ClamShape.bowl(size, facing));
        Set<BlockPos> lid = new HashSet<>(ClamShape.lid(size, facing, open));
        Set<BlockPos> mantles = open ? new HashSet<>(ClamShape.mantle(size, facing)) : Set.of();
        Set<BlockPos> pearl = new HashSet<>(ClamShape.pearl(open));
        for (BlockPos off : ClamShape.lid(size, facing, !open)) {
            if (!lid.contains(off) && !bowl.contains(off)) {
                clear(level, core.offset(off), shell);
            }
        }
        if (!open) {
            for (BlockPos off : ClamShape.mantle(size, facing)) {
                clear(level, core.offset(off), mantle);
            }
        }
        for (BlockPos off : ClamShape.pearl(!open)) {
            if (!pearl.contains(off)) {
                clear(level, core.offset(off), state.getBlock());
            }
        }
        BlockState shellState = ClamBlocks.shell();
        for (BlockPos off : lid) {
            fill(level, core.offset(off), shellState);
        }
        for (BlockPos off : mantles) {
            fill(level, core.offset(off), ClamBlocks.mantle());
        }
        BlockState arm = state.getBlock().defaultBlockState().setValue(GiantPearlBlock.OPEN, open);
        for (BlockPos off : pearl) {
            if (!off.equals(BlockPos.ZERO)) {
                BlockPos p = core.offset(off);
                BlockState s = level.getBlockState(p);
                if (s.isAir() || (s.is(state.getBlock()) && !s.getValue(GiantPearlBlock.CORE))) {
                    level.setBlock(p, arm, Block.UPDATE_CLIENTS);
                }
            }
        }
        level.setBlock(core, state.setValue(GiantPearlBlock.MOVING, false).setValue(GiantPearlBlock.OPEN, open), Block.UPDATE_CLIENTS);
    }

    private static void clear(LevelAccessor level, BlockPos p, Block only) {
        BlockState s = level.getBlockState(p);
        if (s.is(only) && !(s.getBlock() instanceof GiantPearlBlock && s.getValue(GiantPearlBlock.CORE))) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private static void fill(LevelAccessor level, BlockPos p, BlockState state) {
        if (level.getBlockState(p).isAir()) {
            level.setBlock(p, state, Block.UPDATE_CLIENTS);
        }
    }
}
