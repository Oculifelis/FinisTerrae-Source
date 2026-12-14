package dev.finisterrae.phased.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.finisterrae.phased.FTPhaseD;
import dev.finisterrae.world.TilePiece;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * Void Lighthouse: one of the variant templates (weighted pick), set on a flat patch of ground near an island rim. The
 * site search tries site_tries spots within site_search blocks of the chunk centre; a spot counts when the template's
 * footprint corners and centre lie within max_slope of each other, at least min_ground high, with open void within
 * edge_search blocks. Each variant names its template, its anchor (template coords of the design origin, which sits on
 * the ground) and its size.
 */
public final class LighthouseStructure extends Structure {
    public record Variant(ResourceLocation template, List<Integer> anchor, List<Integer> size, int weight) {
        public static final Codec<Variant> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("template").forGetter(Variant::template),
            dev.finisterrae.port.Codecs.sizedList(Codec.INT, 3, 3).fieldOf("anchor").forGetter(Variant::anchor),
            dev.finisterrae.port.Codecs.sizedList(Codec.INT, 3, 3).fieldOf("size").forGetter(Variant::size),
            Codec.intRange(1, 1000).optionalFieldOf("weight", 1).forGetter(Variant::weight)
        ).apply(i, Variant::new));
    }

    public static final Codec<LighthouseStructure> CODEC = RecordCodecBuilder.create(i -> i.group(
        settingsCodec(i),
        Codec.INT.optionalFieldOf("min_ground", 40).forGetter(s -> s.minGround),
        Codec.INT.optionalFieldOf("max_slope", 4).forGetter(s -> s.maxSlope),
        Codec.intRange(4, 64).optionalFieldOf("edge_search", 28).forGetter(s -> s.edgeSearch),
        Codec.intRange(0, 96).optionalFieldOf("site_search", 48).forGetter(s -> s.siteSearch),
        Codec.intRange(1, 64).optionalFieldOf("site_tries", 16).forGetter(s -> s.siteTries),
        dev.finisterrae.port.Codecs.sizedList(Variant.CODEC, 1, 16).fieldOf("variants").forGetter(s -> s.variants)
    ).apply(i, LighthouseStructure::new));

    private static final int[][] DIRS = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}};

    private final int minGround, maxSlope, edgeSearch, siteSearch, siteTries;
    private final List<Variant> variants;

    public LighthouseStructure(StructureSettings settings, int minGround, int maxSlope, int edgeSearch, int siteSearch, int siteTries,
                               List<Variant> variants) {
        super(settings);
        this.minGround = minGround;
        this.maxSlope = maxSlope;
        this.edgeSearch = edgeSearch;
        this.siteSearch = siteSearch;
        this.siteTries = siteTries;
        this.variants = variants;
    }

    private static int height(GenerationContext ctx, int x, int z) {
        return ctx.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState());
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        WorldgenRandom random = ctx.random();
        int total = 0;
        for (Variant v : this.variants) {
            total += v.weight();
        }
        int roll = random.nextInt(total);
        Variant pick = this.variants.get(0);
        for (Variant v : this.variants) {
            roll -= v.weight();
            if (roll < 0) {
                pick = v;
                break;
            }
        }
        ChunkPos c = ctx.chunkPos();
        int floor = ctx.heightAccessor().getMinBuildHeight();
        int ax = pick.anchor().get(0), ay = pick.anchor().get(1), az = pick.anchor().get(2);
        int sx = pick.size().get(0), sz = pick.size().get(2);
        for (int t = 0; t < this.siteTries; t++) {
            int x = c.getMiddleBlockX() + (t == 0 ? 0 : random.nextInt(2 * this.siteSearch + 1) - this.siteSearch);
            int z = c.getMiddleBlockZ() + (t == 0 ? 0 : random.nextInt(2 * this.siteSearch + 1) - this.siteSearch);
            int x0 = x - ax, z0 = z - az, x1 = x0 + sx - 1, z1 = z0 + sz - 1;
            int h = height(ctx, x, z);
            if (h < this.minGround || h <= floor + 1) {
                continue;
            }
            int lo = h, hi = h;
            boolean ok = true;
            for (int[] p : new int[][] {{x0, z0}, {x1, z0}, {x0, z1}, {x1, z1}, {x0, z}, {x1, z}, {x, z0}, {x, z1}}) {
                int k = height(ctx, p[0], p[1]);
                if (k <= floor + 1) {
                    ok = false;
                    break;
                }
                lo = Math.min(lo, k);
                hi = Math.max(hi, k);
            }
            if (!ok || hi - lo > this.maxSlope || !nearVoid(ctx, x, z, Math.max(sx, sz) / 2, floor)) {
                continue;
            }
            BlockPos at = new BlockPos(x0, h - ay, z0);
            ResourceLocation tpl = pick.template();
            BlockPos start = new BlockPos(x, h, z);
            return Optional.of(new GenerationStub(start, b -> b.addPiece(new TilePiece(ctx.structureTemplateManager(), tpl, at))));
        }
        return Optional.empty();
    }

    /** Open void within edge_search blocks beyond the footprint's half width. */
    private boolean nearVoid(GenerationContext ctx, int x, int z, int half, int floor) {
        for (int d = half + 4; d <= half + this.edgeSearch; d += 4) {
            for (int[] dir : DIRS) {
                int k = dir[0] != 0 && dir[1] != 0 ? d * 7 / 10 : d;
                if (height(ctx, x + dir[0] * k, z + dir[1] * k) <= floor + 1) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public StructureType<?> type() {
        return FTPhaseD.VOID_LIGHTHOUSE.get();
    }
}
