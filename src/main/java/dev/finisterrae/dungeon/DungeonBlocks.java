package dev.finisterrae.dungeon;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

/** Finds dungeon block entities near a point in loaded chunks. */
public final class DungeonBlocks {
    private DungeonBlocks() {}

    public static List<BlockEntity> blockEntitiesAround(@Nullable Level level, BlockPos o, int r) {
        List<BlockEntity> out = new ArrayList<>();
        if (level == null) {
            return out;
        }
        int cx0 = SectionPos.blockToSectionCoord(o.getX() - r);
        int cx1 = SectionPos.blockToSectionCoord(o.getX() + r);
        int cz0 = SectionPos.blockToSectionCoord(o.getZ() - r);
        int cz1 = SectionPos.blockToSectionCoord(o.getZ() + r);
        for (int cx = cx0; cx <= cx1; cx++) {
            for (int cz = cz0; cz <= cz1; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity be : List.copyOf(chunk.getBlockEntities().values())) {
                    BlockPos p = be.getBlockPos();
                    if (Math.abs(p.getX() - o.getX()) <= r && Math.abs(p.getY() - o.getY()) <= r
                        && Math.abs(p.getZ() - o.getZ()) <= r) {
                        out.add(be);
                    }
                }
            }
        }
        return out;
    }
}
