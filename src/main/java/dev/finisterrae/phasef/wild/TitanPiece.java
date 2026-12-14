package dev.finisterrae.phasef.wild;

import dev.finisterrae.phasef.FTPhaseF;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * The whole void titan as one piece. Only the look, seed, scale and anchor points are saved; the bones are rebuilt from them
 * (TitanShape) and each chunk writes just the cells inside it.
 */
public final class TitanPiece extends StructurePiece {
    public static final int BRIDGE = 0, SKULL = 1, BURIED = 2;

    private final int variant;
    private final long seed;
    private final int scale100;
    private final int facing;
    private final int minY;
    private final List<BlockPos> anchors;
    private TitanShape shape;

    public TitanPiece(int variant, long seed, double scale, Direction facing, int minY, List<BlockPos> anchors) {
        this(variant, seed, (int) Math.round(scale * 100), facing.get2DDataValue(), minY, anchors, null);
    }

    private TitanPiece(int variant, long seed, int scale100, int facing, int minY, List<BlockPos> anchors, CompoundTag unused) {
        super(FTPhaseF.TITAN_PIECE.get(), 0, build(variant, seed, scale100, facing, minY, anchors).box());
        this.variant = variant;
        this.seed = seed;
        this.scale100 = scale100;
        this.facing = facing;
        this.minY = minY;
        this.anchors = List.copyOf(anchors);
    }

    public TitanPiece(CompoundTag tag) {
        super(FTPhaseF.TITAN_PIECE.get(), tag);
        this.variant = dev.finisterrae.port.Nbt.intOr(tag, "variant", BURIED);
        this.seed = dev.finisterrae.port.Nbt.longOr(tag, "seed", 0L);
        this.scale100 = dev.finisterrae.port.Nbt.intOr(tag, "scale", 100);
        this.facing = dev.finisterrae.port.Nbt.intOr(tag, "facing", 0);
        this.minY = dev.finisterrae.port.Nbt.intOr(tag, "min_y", 0);
        long[] raw = tag.getLongArray("anchors");
        List<BlockPos> list = new ArrayList<>();
        for (long l : raw) {
            list.add(BlockPos.of(l));
        }
        this.anchors = List.copyOf(list);
    }

    static TitanShape build(int variant, long seed, int scale100, int facing, int minY, List<BlockPos> anchors) {
        double scale = scale100 / 100.0;
        Direction f = Direction.from2DDataValue(facing);
        return switch (variant) {
            case BRIDGE -> TitanShape.bridge(anchors.get(0), anchors.get(1), seed, scale, minY);
            case SKULL -> TitanShape.skullCave(anchors.get(0), f, anchors.subList(1, anchors.size()), seed, scale, minY);
            default -> TitanShape.buried(anchors.get(0), f, seed, scale, minY);
        };
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("variant", this.variant);
        tag.putLong("seed", this.seed);
        tag.putInt("scale", this.scale100);
        tag.putInt("facing", this.facing);
        tag.putInt("min_y", this.minY);
        long[] raw = new long[this.anchors.size()];
        for (int i = 0; i < raw.length; i++) {
            raw[i] = this.anchors.get(i).asLong();
        }
        tag.putLongArray("anchors", raw);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                            BoundingBox chunkBB, ChunkPos chunkPos, BlockPos pivot) {
        if (this.shape == null) {
            this.shape = build(this.variant, this.seed, this.scale100, this.facing, this.minY, this.anchors);
        }
        BlockState bone = FTPhaseF.VOID_BONE.get().defaultBlockState();
        BlockState fossil = FTPhaseF.FOSSIL_END_STONE.get().defaultBlockState();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (TitanShape.Prim p : this.shape.prims()) {
            BoundingBox b = p.box();
            if (!b.intersects(chunkBB)) {
                continue;
            }
            int x0 = Math.max(b.minX(), chunkBB.minX()), x1 = Math.min(b.maxX(), chunkBB.maxX());
            int y0 = Math.max(b.minY(), chunkBB.minY()), y1 = Math.min(b.maxY(), chunkBB.maxY());
            int z0 = Math.max(b.minZ(), chunkBB.minZ()), z1 = Math.min(b.maxZ(), chunkBB.maxZ());
            if (p.mode() == TitanShape.MODE_FLOOR) {
                floor(level, p, chunkBB, m);
                continue;
            }
            BlockState put = p.block() == TitanShape.FOSSIL ? fossil
                : bone.setValue(RotatedPillarBlock.AXIS, Direction.Axis.values()[p.axis()]);
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    for (int y = y0; y <= y1; y++) {
                        if (!p.contains(x + 0.5, y + 0.5, z + 0.5)) {
                            continue;
                        }
                        m.set(x, y, z);
                        BlockState now = level.getBlockState(m);
                        switch (p.mode()) {
                            case TitanShape.MODE_AIR -> {
                                if (now.isAir()) {
                                    level.setBlock(m, put, 2);
                                }
                            }
                            case TitanShape.MODE_ALL -> {
                                if (!now.is(Blocks.BEDROCK) && !now.hasBlockEntity()) {
                                    level.setBlock(m, put, 2);
                                }
                            }
                            case TitanShape.MODE_FOSSIL -> {
                                if (now.is(Blocks.END_STONE)) {
                                    level.setBlock(m, fossil, 2);
                                }
                            }
                            case TitanShape.MODE_CARVE -> {
                                if (!now.isAir() && !now.is(Blocks.BEDROCK) && !now.hasBlockEntity()) {
                                    level.setBlock(m, Blocks.AIR.defaultBlockState(), 2);
                                }
                            }
                            case TitanShape.MODE_CARVE_BONE -> {
                                if (now.is(bone.getBlock())) {
                                    level.setBlock(m, Blocks.AIR.defaultBlockState(), 2);
                                }
                            }
                            default -> {
                            }
                        }
                    }
                }
            }
        }
        vault(level, chunkBB, m);
    }

    private static final ResourceKey<LootTable> VAULT = ResourceKey.create(Registries.LOOT_TABLE,
        dev.finisterrae.FinisTerrae.id("chests/ossarium_vault"));

    /** One vault chest by the first anchor of a skull or buried titan, in the chunk that holds that anchor. */
    private void vault(WorldGenLevel level, BoundingBox chunkBB, BlockPos.MutableBlockPos m) {
        if (this.variant == BRIDGE || this.anchors.isEmpty()) {
            return;
        }
        BlockPos a = this.anchors.get(0);
        if (a.getX() < chunkBB.minX() || a.getX() > chunkBB.maxX() || a.getZ() < chunkBB.minZ() || a.getZ() > chunkBB.maxZ()) {
            return;
        }
        for (int y = a.getY() + 6; y >= a.getY() - 12; y--) {
            m.set(a.getX(), y, a.getZ());
            if (level.getBlockState(m).isAir() && !level.getBlockState(m.below()).isAir()) {
                level.setBlock(m, Blocks.CHEST.defaultBlockState(), 2);
                BlockEntity be = level.getBlockEntity(m);
                if (be instanceof RandomizableContainer c) {
                    c.setLootTable(VAULT, this.seed ^ m.asLong());
                }
                return;
            }
        }
    }

    /** Coral on the first open floor going down the prim's column. */
    private static void floor(WorldGenLevel level, TitanShape.Prim p, BoundingBox chunkBB, BlockPos.MutableBlockPos m) {
        int x = (int) Math.floor(p.ax()), z = (int) Math.floor(p.az());
        if (x < chunkBB.minX() || x > chunkBB.maxX() || z < chunkBB.minZ() || z > chunkBB.maxZ()) {
            return;
        }
        BlockState coral = (p.block() == TitanShape.HORN_CORAL ? FTPhaseF.MARROW_HORN_CORAL : FTPhaseF.MARROW_CORAL).get()
            .defaultBlockState();
        for (int y = (int) Math.floor(p.ay()); y >= (int) Math.floor(p.by()); y--) {
            m.set(x, y, z);
            if (level.getBlockState(m).isAir() && coral.canSurvive(level, m)) {
                level.setBlock(m, coral, 2);
                return;
            }
        }
    }
}
