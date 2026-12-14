package dev.finisterrae.phasef.wild;

import dev.finisterrae.phasef.FTPhaseF;
import net.minecraft.world.level.block.state.BlockState;

/** The blocks a giant clam is made of. */
final class ClamBlocks {
    private ClamBlocks() {}

    static BlockState shell() {
        return FTPhaseF.NACRE_SHELL.get().defaultBlockState();
    }

    static BlockState mantle() {
        return FTPhaseF.CLAM_MANTLE.get().defaultBlockState();
    }
}
