package dev.finisterrae.phaseh;

import dev.finisterrae.phaseh.LandmarkDesigns.Design;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * A whole landmark as one piece. Only the design, size, seed, origin, rotation and loot tables are saved; the blocks are drawn
 * again from those (LandmarkDesigns) and each chunk writes just its own cells. Island and root cells only fill air, so the
 * landmark grows out of whatever ground it lands on; AIR cells hollow the hull out of that ground.
 */
public final class DriftLandmarkPiece extends StructurePiece {
    private final Design design;
    private final int k1000, seed;
    private final BlockPos origin;
    private final Rotation rotation;
    private final Map<String, ResourceKey<LootTable>> loot;
    private Map<Long, List<Cell>> cells;

    record Cell(BlockPos pos, BlockState state, boolean ground, String role) {}

    public DriftLandmarkPiece(Design design, double k, int seed, BlockPos origin, Rotation rotation,
                              Map<String, ResourceKey<LootTable>> loot) {
        this(design, (int) Math.round(k * 1000), seed, origin, rotation, loot, 0);
    }

    private DriftLandmarkPiece(Design design, int k1000, int seed, BlockPos origin, Rotation rotation,
                               Map<String, ResourceKey<LootTable>> loot, int unused) {
        super(FTPhaseH.DRIFT_LANDMARK_PIECE.get(), 0, box(LandmarkDesigns.build(design, k1000 / 1000.0, seed), origin, rotation));
        this.design = design;
        this.k1000 = k1000;
        this.seed = seed;
        this.origin = origin;
        this.rotation = rotation;
        this.loot = Map.copyOf(loot);
    }

    public DriftLandmarkPiece(CompoundTag tag) {
        super(FTPhaseH.DRIFT_LANDMARK_PIECE.get(), tag);
        String name = dev.finisterrae.port.Nbt.stringOr(tag, "design", Design.WRECK_WEDGED.getSerializedName());
        Design d = Design.WRECK_WEDGED;
        for (Design e : Design.values()) {
            if (e.getSerializedName().equals(name)) {
                d = e;
            }
        }
        this.design = d;
        this.k1000 = dev.finisterrae.port.Nbt.intOr(tag, "k", 1000);
        this.seed = dev.finisterrae.port.Nbt.intOr(tag, "seed", 0);
        this.origin = BlockPos.of(dev.finisterrae.port.Nbt.longOr(tag, "origin", 0L));
        this.rotation = Rotation.values()[Math.floorMod(dev.finisterrae.port.Nbt.intOr(tag, "rotation", 0), 4)];
        CompoundTag l = dev.finisterrae.port.Nbt.compoundOrEmpty(tag, "loot");
        Map<String, ResourceKey<LootTable>> map = new LinkedHashMap<>();
        for (String role : l.getAllKeys()) {
            ResourceLocation id = ResourceLocation.tryParse(dev.finisterrae.port.Nbt.stringOr(l, role, ""));
            if (id != null) {
                map.put(role, ResourceKey.create(Registries.LOOT_TABLE, id));
            }
        }
        this.loot = Map.copyOf(map);
    }

    public Design design() {
        return this.design;
    }

    public Map<String, ResourceKey<LootTable>> lootTables() {
        return this.loot;
    }

    static BlockPos place(BlockPos local, BlockPos origin, Rotation r) {
        int[] t = DriftLandmarkStructure.turn(r, local.getX(), local.getZ());
        return origin.offset(t[0], local.getY(), t[1]);
    }

    static BoundingBox box(LandmarkVox v, BlockPos origin, Rotation r) {
        int[] b = v.bounds();
        BlockPos a = place(new BlockPos(b[0], b[1], b[2]), origin, r), c = place(new BlockPos(b[3], b[4], b[5]), origin, r);
        return BoundingBox.fromCorners(a, c);
    }

    /** Every container in world space and its loot role. */
    public Map<BlockPos, String> containers() {
        LandmarkVox v = LandmarkDesigns.build(this.design, this.k1000 / 1000.0, this.seed);
        Map<BlockPos, String> out = new LinkedHashMap<>();
        v.loot.forEach((p, role) -> out.put(place(p, this.origin, this.rotation), role));
        return out;
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putString("design", this.design.getSerializedName());
        tag.putInt("k", this.k1000);
        tag.putInt("seed", this.seed);
        tag.putLong("origin", this.origin.asLong());
        tag.putInt("rotation", this.rotation.ordinal());
        CompoundTag l = new CompoundTag();
        this.loot.forEach((role, key) -> l.putString(role, key.location().toString()));
        tag.put("loot", l);
    }

    private Map<Long, List<Cell>> cells() {
        if (this.cells == null) {
            LandmarkVox v = LandmarkDesigns.build(this.design, this.k1000 / 1000.0, this.seed);
            Map<Long, List<Cell>> map = new HashMap<>();
            v.m.forEach((p, s) -> {
                BlockPos w = place(p, this.origin, this.rotation);
                Cell cell = new Cell(w, s.rotate(this.rotation), v.ground.contains(p), v.loot.get(p));
                map.computeIfAbsent(ChunkPos.asLong(w.getX() >> 4, w.getZ() >> 4), x -> new ArrayList<>()).add(cell);
            });
            this.cells = map;
        }
        return this.cells;
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                            BoundingBox chunkBB, ChunkPos chunkPos, BlockPos pivot) {
        List<Cell> list = cells().get(ChunkPos.asLong(chunkPos.x, chunkPos.z));
        if (list == null) {
            return;
        }
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (Cell c : list) {
            if (!chunkBB.isInside(c.pos)) {
                continue;
            }
            m.set(c.pos);
            BlockState now = level.getBlockState(m);
            if (now.is(Blocks.BEDROCK) || now.hasBlockEntity() || now.is(Blocks.END_PORTAL_FRAME) || now.is(Blocks.END_GATEWAY)) {
                continue;
            }
            if (c.ground && !now.isAir() && !now.canBeReplaced()) {
                continue;
            }
            if (c.state.isAir() && now.isAir()) {
                continue;
            }
            level.setBlock(m, c.state, 2);
            if (c.role != null) {
                ResourceKey<LootTable> key = this.loot.get(c.role);
                if (key != null) {
                    RandomizableContainer.setBlockEntityLootTable(level, random, m.immutable(), key);
                }
            }
        }
    }
}
