package dev.finisterrae.phasef.wild;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.finisterrae.phasef.FTPhaseF;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * A void titan's remains in one of three looks. bridge: the spine spans a void gap of min_gap to max_gap blocks between two
 * islands, ribs arching over it, the skull on the far side. skull: a skull big enough to walk into, mouth to the void, marrow
 * coral on its floor and broken ribs standing on the ground round it. buried: a giant lying under the ground with rib tips,
 * a spine ridge and one finger breaking the surface and fossil stone round its bones.
 */
public final class OssariumStructure extends Structure {
    public enum Look implements StringRepresentable {
        BRIDGE("bridge"), SKULL("skull"), BURIED("buried");

        public static final Codec<Look> CODEC = StringRepresentable.fromEnum(Look::values);
        private final String name;

        Look(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public static final MapCodec<OssariumStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        settingsCodec(i),
        Look.CODEC.fieldOf("look").forGetter(s -> s.look),
        Codec.floatRange(0.5F, 2.0F).optionalFieldOf("scale", 1.0F).forGetter(s -> s.scale),
        Codec.INT.optionalFieldOf("min_ground", 40).forGetter(s -> s.minGround),
        Codec.intRange(4, 48).optionalFieldOf("min_gap", 10).forGetter(s -> s.minGap),
        Codec.intRange(8, 64).optionalFieldOf("max_gap", 40).forGetter(s -> s.maxGap),
        Codec.intRange(1, 64).optionalFieldOf("site_tries", 12).forGetter(s -> s.siteTries)
    ).apply(i, OssariumStructure::new));

    private static final int[][] DIRS = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}};

    private final Look look;
    private final float scale;
    private final int minGround, minGap, maxGap, siteTries;

    public OssariumStructure(StructureSettings settings, Look look, float scale, int minGround, int minGap, int maxGap, int siteTries) {
        super(settings);
        this.look = look;
        this.scale = scale;
        this.minGround = minGround;
        this.minGap = minGap;
        this.maxGap = maxGap;
        this.siteTries = siteTries;
    }

    /** The top solid block's y, or below the floor for void. */
    private static int top(GenerationContext ctx, int x, int z) {
        return ctx.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState()) - 1;
    }

    private boolean land(GenerationContext ctx, int x, int z) {
        return top(ctx, x, z) >= this.minGround;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        WorldgenRandom random = ctx.random();
        ChunkPos c = ctx.chunkPos();
        int minY = ctx.heightAccessor().getMinBuildHeight();
        long seed = random.nextLong();
        for (int t = 0; t < this.siteTries; t++) {
            int x = c.getMiddleBlockX() + (t == 0 ? 0 : random.nextInt(33) - 16);
            int z = c.getMiddleBlockZ() + (t == 0 ? 0 : random.nextInt(33) - 16);
            if (!land(ctx, x, z)) {
                continue;
            }
            Optional<GenerationStub> stub = switch (this.look) {
                case BRIDGE -> bridge(ctx, x, z, random.nextInt(8), seed, minY);
                case SKULL -> skull(ctx, x, z, random, seed, minY);
                case BURIED -> buried(ctx, x, z, random, seed, minY);
            };
            if (stub.isPresent()) {
                return stub;
            }
        }
        return Optional.empty();
    }

    /** Walks out from (x, z) in each direction: over land to the rim, across void, onto the next island. */
    private Optional<GenerationStub> bridge(GenerationContext ctx, int x, int z, int first, long seed, int minY) {
        for (int k = 0; k < 8; k++) {
            int[] d = DIRS[(first + k) % 8];
            double len = d[0] != 0 && d[1] != 0 ? 1.4142 : 1.0;
            int rim = -1;
            for (int s = 2; s <= 40; s += 2) {
                if (!land(ctx, x + (int) (d[0] * s / len), z + (int) (d[1] * s / len))) {
                    rim = s;
                    break;
                }
            }
            if (rim < 0) {
                continue;
            }
            int far = -1;
            for (int s = rim + 2; s <= rim + this.maxGap + 2; s += 2) {
                int top = top(ctx, x + (int) (d[0] * s / len), z + (int) (d[1] * s / len));
                if (top > minY + 1) {
                    far = top >= this.minGround ? s : -1;
                    break;
                }
            }
            if (far < 0 || far - rim < this.minGap) {
                continue;
            }
            int sa = Math.max(0, rim - 4), sb = far + 5;
            int ax = x + (int) (d[0] * sa / len), az = z + (int) (d[1] * sa / len);
            int bx = x + (int) (d[0] * sb / len), bz = z + (int) (d[1] * sb / len);
            if (!land(ctx, ax, az) || !land(ctx, bx, bz)) {
                continue;
            }
            BlockPos a = new BlockPos(ax, top(ctx, ax, az), az);
            BlockPos b = new BlockPos(bx, top(ctx, bx, bz), bz);
            if (Math.abs(a.getY() - b.getY()) > 24) {
                continue;
            }
            TitanPiece piece = new TitanPiece(TitanPiece.BRIDGE, seed, this.scale, Direction.NORTH, minY, List.of(a, b));
            return Optional.of(new GenerationStub(a, builder -> builder.addPiece(piece)));
        }
        return Optional.empty();
    }

    /** A flat spot near a rim; the skull's mouth faces the nearest void and broken ribs go on land 20 to 40 blocks round it. */
    private Optional<GenerationStub> skull(GenerationContext ctx, int x, int z, WorldgenRandom random, long seed, int minY) {
        int h = top(ctx, x, z);
        int r = (int) Math.ceil(10 * this.scale);
        int lo = h, hi = h;
        for (int[] d : DIRS) {
            int k = top(ctx, x + d[0] * r * 7 / 10, z + d[1] * r * 7 / 10);
            lo = Math.min(lo, k);
            hi = Math.max(hi, k);
        }
        if (lo < this.minGround || hi - lo > 6) {
            return Optional.empty();
        }
        Direction facing = null;
        for (int s = r + 2; s <= r + 30 && facing == null; s += 3) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                if (top(ctx, x + dir.getStepX() * s, z + dir.getStepZ() * s) <= minY + 1) {
                    facing = dir;
                    break;
                }
            }
        }
        if (facing == null) {
            facing = Direction.from2DDataValue(random.nextInt(4));
        }
        BlockPos g = new BlockPos(x, Math.min(h, lo + 2), z);
        List<BlockPos> anchors = new ArrayList<>();
        anchors.add(g);
        int start = random.nextInt(12);
        for (int k = 0; k < 12 && anchors.size() < 6; k++) {
            double ang = (start + k) * Math.PI / 6;
            int dist = 20 + random.nextInt(21);
            int sx = x + (int) Math.round(Math.cos(ang) * dist), sz = z + (int) Math.round(Math.sin(ang) * dist);
            int sh = top(ctx, sx, sz);
            if (sh > minY + 8 && k % 2 == 0) {
                anchors.add(new BlockPos(sx, sh, sz));
            }
        }
        TitanPiece piece = new TitanPiece(TitanPiece.SKULL, seed, this.scale, facing, minY, anchors);
        return Optional.of(new GenerationStub(g, builder -> builder.addPiece(piece)));
    }

    /** Broad ground along a random axis, so the whole body lies under land. */
    private Optional<GenerationStub> buried(GenerationContext ctx, int x, int z, WorldgenRandom random, long seed, int minY) {
        Direction axis = Direction.from2DDataValue(random.nextInt(4));
        Direction side = axis.getClockWise();
        int half = (int) Math.ceil(20 * this.scale), wide = (int) Math.ceil(14 * this.scale);
        int h = top(ctx, x, z);
        int lo = h;
        for (int a = -half; a <= half; a += half / 2) {
            for (int b = -wide; b <= wide; b += wide) {
                int k = top(ctx, x + axis.getStepX() * a + side.getStepX() * b, z + axis.getStepZ() * a + side.getStepZ() * b);
                if (k < this.minGround || Math.abs(k - h) > 8) {
                    return Optional.empty();
                }
                lo = Math.min(lo, k);
            }
        }
        BlockPos g = new BlockPos(x, Math.min(h, lo + 2), z);
        TitanPiece piece = new TitanPiece(TitanPiece.BURIED, seed, this.scale, axis, minY, List.of(g));
        return Optional.of(new GenerationStub(g, builder -> builder.addPiece(piece)));
    }

    @Override
    public StructureType<?> type() {
        return FTPhaseF.OSSARIUM_TITAN.get();
    }
}
