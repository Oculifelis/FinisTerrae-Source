package dev.finisterrae.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.finisterrae.registry.FTStructures;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/**
 * finisterrae:underfill. Every structure void in the template marks the ground under a block that must not float. Where
 * the world already has ground there, the marker is dropped and the world's block stays. Where it has air, the column is
 * filled with "fill" down to the ground, at most "depth" blocks; a gap deeper than that (an island edge) is left open.
 */
public final class UnderfillProcessor extends StructureProcessor {
    public static final MapCodec<UnderfillProcessor> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        Codec.intRange(0, 16).optionalFieldOf("depth", 6).forGetter(UnderfillProcessor::depth),
        BuiltInRegistries.BLOCK.byNameCodec().optionalFieldOf("fill", Blocks.END_STONE).forGetter(UnderfillProcessor::fill)
    ).apply(i, UnderfillProcessor::new));

    private final int depth;
    private final Block fill;

    public UnderfillProcessor(int depth, Block fill) {
        this.depth = depth;
        this.fill = fill;
    }

    public int depth() {
        return this.depth;
    }

    public Block fill() {
        return this.fill;
    }

    private static boolean open(BlockState s) {
        return s.isAir() || s.canBeReplaced();
    }

    @Override
    public List<StructureBlockInfo> finalizeProcessing(ServerLevelAccessor level, BlockPos position, BlockPos referencePos,
                                                       List<StructureBlockInfo> originals, List<StructureBlockInfo> processed,
                                                       StructurePlaceSettings settings) {
        BoundingBox box = settings.getBoundingBox();
        BlockState filler = this.fill.defaultBlockState();
        List<StructureBlockInfo> out = new ArrayList<>(processed.size());
        for (StructureBlockInfo info : processed) {
            if (!info.state().is(Blocks.STRUCTURE_VOID)) {
                out.add(info);
                continue;
            }
            BlockPos p = info.pos();
            if (box != null && !box.isInside(p)) {
                continue;
            }
            List<BlockPos> col = new ArrayList<>();
            BlockPos.MutableBlockPos q = p.mutable();
            boolean ground = false;
            for (int n = 0; n < this.depth && q.getY() > level.getMinBuildHeight(); n++, q.move(0, -1, 0)) {
                if (!open(level.getBlockState(q))) {
                    ground = true;
                    break;
                }
                col.add(q.immutable());
            }
            if (!ground && !col.isEmpty() && q.getY() > level.getMinBuildHeight() && !open(level.getBlockState(q))) {
                ground = true;
            }
            if (ground) {
                for (BlockPos f : col) {
                    out.add(new StructureBlockInfo(f, filler, null));
                }
            }
        }
        return out;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return FTStructures.UNDERFILL.get();
    }
}
