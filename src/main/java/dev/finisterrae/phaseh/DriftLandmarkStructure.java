package dev.finisterrae.phaseh;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.finisterrae.phaseh.LandmarkDesigns.Design;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * A Drift Isles landmark: one of three Drift Wrecks or three Anchor Stones. The JSON picks the design, the hull length
 * (wrecks) or size (anchor stones), how far to look for an island rim, and which loot table each container role rolls.
 */
public final class DriftLandmarkStructure extends Structure {
    public static final MapCodec<DriftLandmarkStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        settingsCodec(i),
        Design.CODEC.fieldOf("design").forGetter(s -> s.design),
        Codec.intRange(20, 64).optionalFieldOf("hull_length", 42).forGetter(s -> s.hullLength),
        Codec.floatRange(0.5F, 2.0F).optionalFieldOf("scale", 1.0F).forGetter(s -> s.scale),
        Codec.intRange(8, 64).optionalFieldOf("edge_search", 48).forGetter(s -> s.edgeSearch),
        Codec.INT.optionalFieldOf("min_ground", 40).forGetter(s -> s.minGround),
        Codec.unboundedMap(Codec.STRING, ResourceKey.codec(Registries.LOOT_TABLE)).optionalFieldOf("loot", Map.of())
            .forGetter(s -> s.loot)
    ).apply(i, DriftLandmarkStructure::new));

    private static final int[][] DIRS = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

    private final Design design;
    private final int hullLength, edgeSearch, minGround;
    private final float scale;
    private final Map<String, ResourceKey<LootTable>> loot;

    public DriftLandmarkStructure(StructureSettings settings, Design design, int hullLength, float scale, int edgeSearch, int minGround,
                                  Map<String, ResourceKey<LootTable>> loot) {
        super(settings);
        this.design = design;
        this.hullLength = hullLength;
        this.scale = scale;
        this.edgeSearch = edgeSearch;
        this.minGround = minGround;
        this.loot = Map.copyOf(loot);
    }

    /** Wrecks scale with hull length (30 = 1.0); anchor stones with their scale. */
    public double k() {
        return this.design.wreck ? this.hullLength / 30.0 : this.scale;
    }

    private static int top(GenerationContext ctx, int x, int z) {
        return ctx.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState()) - 1;
    }

    private boolean land(GenerationContext ctx, int x, int z) {
        return top(ctx, x, z) >= this.minGround;
    }

    /** True when the island column at (x, z) lies in one of this structure's biomes. */
    private static boolean biomeAt(GenerationContext ctx, int x, int z) {
        int y = top(ctx, x, z);
        return ctx.validBiome().test(ctx.chunkGenerator().getBiomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y),
            QuartPos.fromBlock(z), ctx.randomState().sampler()));
    }

    /**
     * The biome check runs on the island inside findGenerationPoint (the chunk middle, and an anchor stone's own spot).
     * Vanilla reads it at the stub, and a wreck's stub hangs past the rim over open void, whose biome is the void sea's,
     * so wrecks were almost never placed.
     */
    @Override
    public Optional<GenerationStub> findValidGenerationPoint(GenerationContext ctx) {
        return findGenerationPoint(ctx);
    }

    /** The rotation that turns local direction (lx, lz) into world direction (wx, wz). */
    static Rotation facing(int lx, int lz, int wx, int wz) {
        for (Rotation r : Rotation.values()) {
            int[] t = turn(r, lx, lz);
            if (t[0] == wx && t[1] == wz) {
                return r;
            }
        }
        return Rotation.NONE;
    }

    static int[] turn(Rotation r, int x, int z) {
        return switch (r) {
            case NONE -> new int[] {x, z};
            case CLOCKWISE_90 -> new int[] {-z, x};
            case CLOCKWISE_180 -> new int[] {-x, -z};
            case COUNTERCLOCKWISE_90 -> new int[] {z, -x};
        };
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        WorldgenRandom random = ctx.random();
        ChunkPos c = ctx.chunkPos();
        int x = c.getMiddleBlockX(), z = c.getMiddleBlockZ();
        int sd = random.nextInt(1000);
        if (!land(ctx, x, z) || !biomeAt(ctx, x, z)) {
            return Optional.empty();
        }
        double k = k();
        if (this.design == Design.ANCHOR_CHAINED) {
            int h = top(ctx, x, z), reach = (int) Math.round(12 * k);
            for (int[] d : DIRS) {
                int t = top(ctx, x + d[0] * reach, z + d[1] * reach);
                if (t < this.minGround || Math.abs(t - h) > 5) {
                    return Optional.empty();
                }
            }
            Rotation rot = Rotation.values()[random.nextInt(4)];
            return stub(new BlockPos(x, h, z), rot, k, sd);
        }
        int first = random.nextInt(4);
        for (int n = 0; n < 4; n++) {
            int[] d = DIRS[(first + n) % 4];
            int rim = -1;
            for (int s = 2; s <= this.edgeSearch; s += 2) {
                if (!land(ctx, x + d[0] * s, z + d[1] * s)) {
                    rim = s - 2;
                    break;
                }
            }
            if (rim < 0) {
                continue;
            }
            // a real rim: open void for a good way past it, not a pit or a gap to a near island
            boolean open = true;
            for (int s = rim + 4; s <= rim + 24; s += 4) {
                if (top(ctx, x + d[0] * s, z + d[1] * s) > ctx.heightAccessor().getMinBuildHeight() + 1) {
                    open = false;
                    break;
                }
            }
            if (!open) {
                continue;
            }
            int rx = x + d[0] * rim, rz = z + d[1] * rim;
            int rimTop = top(ctx, rx, rz);
            switch (this.design) {
                case WRECK_WEDGED, WRECK_BROKEN -> {
                    double out = (this.design == Design.WRECK_WEDGED ? 4 : 3) * k;
                    int ox = rx + (int) Math.round(d[0] * out), oz = rz + (int) Math.round(d[1] * out);
                    int ix = rx - (int) Math.round(d[0] * 11 * k), iz = rz - (int) Math.round(d[1] * 11 * k);
                    if (!land(ctx, ix, iz)) {
                        continue;
                    }
                    int y = Math.min(top(ctx, ix, iz), rimTop + 3);
                    return stub(new BlockPos(ox, y, oz), facing(1, 0, -d[0], -d[1]), k, sd);
                }
                case WRECK_SUNK -> {
                    double out = 15 * k + 3;
                    int ox = rx + (int) Math.round(d[0] * out), oz = rz + (int) Math.round(d[1] * out);
                    return stub(new BlockPos(ox, rimTop - 3, oz), facing(0, 1, d[0], d[1]), k, sd);
                }
                case ANCHOR_PLANTED, ANCHOR_MOORING -> {
                    double in = (this.design == Design.ANCHOR_PLANTED ? 8 : 6) * k;
                    int ox = rx - (int) Math.round(d[0] * in), oz = rz - (int) Math.round(d[1] * in);
                    if (!land(ctx, ox, oz) || !biomeAt(ctx, ox, oz)) {
                        continue;
                    }
                    return stub(new BlockPos(ox, top(ctx, ox, oz), oz), facing(1, 0, d[0], d[1]), k, sd);
                }
                default -> {
                }
            }
        }
        return Optional.empty();
    }

    private Optional<GenerationStub> stub(BlockPos origin, Rotation rot, double k, int sd) {
        DriftLandmarkPiece piece = new DriftLandmarkPiece(this.design, k, sd, origin, rot, this.loot);
        return Optional.of(new GenerationStub(origin, builder -> builder.addPiece(piece)));
    }

    @Override
    public StructureType<?> type() {
        return FTPhaseH.DRIFT_LANDMARK.get();
    }
}
