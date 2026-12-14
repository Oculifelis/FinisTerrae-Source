package dev.finisterrae.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.finisterrae.phased.world.LighthouseStructure.Variant;
import dev.finisterrae.registry.FTStructures;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * An inland landmark built from one template (Old Salt Mine, Ash Kiln, Fallen Stone). One variant is picked by weight and
 * turned a random quarter; the site search tries site_tries spots within site_search blocks of the chunk centre and takes
 * the first whose footprint corners, edge midpoints and anchor column lie within max_slope of each other, at least
 * min_ground high, with ground under every corner. The anchor (template coords) lands on the first air block above the
 * ground. Structure void markers in the template are handled by finisterrae:underfill: underfill blocks of fill at most.
 * Each spot's biome is checked before any height is sampled, since the End terrain heights are costly and most chunks of
 * a placement grid lie outside the landmark's biomes.
 * The optional cache_guards block ({"entity": ..., "min": 1, "max": 2}) spawns that many of the entity beside every chest
 * of the build when it generates (the Ledge Lurkers that keep the ashen caches).
 */
public final class AshenLandmarkStructure extends Structure {
    public static final Codec<AshenLandmarkStructure> CODEC = RecordCodecBuilder.create(i -> i.group(
        settingsCodec(i),
        Codec.INT.optionalFieldOf("min_ground", 40).forGetter(s -> s.minGround),
        Codec.intRange(0, 32).optionalFieldOf("max_slope", 3).forGetter(s -> s.maxSlope),
        Codec.intRange(0, 96).optionalFieldOf("site_search", 32).forGetter(s -> s.siteSearch),
        Codec.intRange(1, 64).optionalFieldOf("site_tries", 16).forGetter(s -> s.siteTries),
        Codec.intRange(0, 16).optionalFieldOf("underfill", 6).forGetter(s -> s.underfill),
        BuiltInRegistries.BLOCK.byNameCodec().optionalFieldOf("fill", Blocks.END_STONE).forGetter(s -> s.fill),
        Codec.BOOL.optionalFieldOf("rotate", true).forGetter(s -> s.rotate),
        dev.finisterrae.port.Codecs.sizedList(Variant.CODEC, 1, 16).fieldOf("variants").forGetter(s -> s.variants),
        AshenLandmarkPiece.Guards.CODEC.optionalFieldOf("cache_guards").forGetter(s -> s.guards)
    ).apply(i, AshenLandmarkStructure::new));

    private final int minGround, maxSlope, siteSearch, siteTries, underfill;
    private final Block fill;
    private final boolean rotate;
    private final List<Variant> variants;
    private final Optional<AshenLandmarkPiece.Guards> guards;

    public AshenLandmarkStructure(StructureSettings settings, int minGround, int maxSlope, int siteSearch, int siteTries, int underfill,
                                  Block fill, boolean rotate, List<Variant> variants, Optional<AshenLandmarkPiece.Guards> guards) {
        super(settings);
        this.minGround = minGround;
        this.maxSlope = maxSlope;
        this.siteSearch = siteSearch;
        this.siteTries = siteTries;
        this.underfill = underfill;
        this.fill = fill;
        this.rotate = rotate;
        this.variants = variants;
        this.guards = guards;
    }

    public List<Variant> variants() {
        return this.variants;
    }

    public Optional<AshenLandmarkPiece.Guards> guards() {
        return this.guards;
    }

    public int underfill() {
        return this.underfill;
    }

    public Block fill() {
        return this.fill;
    }

    private static int height(GenerationContext ctx, int x, int z) {
        return ctx.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState());
    }

    /** True when the column at (x, z) lies in one of this structure's biomes, read at min_ground height. */
    private boolean biomeAt(GenerationContext ctx, int x, int z) {
        return ctx.validBiome().test(ctx.chunkGenerator().getBiomeSource().getNoiseBiome(QuartPos.fromBlock(x),
            QuartPos.fromBlock(this.minGround), QuartPos.fromBlock(z), ctx.randomState().sampler()));
    }

    private static BlockPos turn(int x, int z, Rotation rot) {
        return StructureTemplate.transform(new BlockPos(x, 0, z), Mirror.NONE, rot, BlockPos.ZERO);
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
        Rotation rot = this.rotate ? Rotation.values()[random.nextInt(4)] : Rotation.NONE;
        ChunkPos c = ctx.chunkPos();
        int floor = ctx.heightAccessor().getMinBuildHeight();
        int ax = pick.anchor().get(0), ay = pick.anchor().get(1), az = pick.anchor().get(2);
        int sx = pick.size().get(0) - 1, sz = pick.size().get(2) - 1;
        BlockPos a = turn(ax, az, rot);
        int[][] probe = {{0, 0}, {sx, 0}, {0, sz}, {sx, sz}, {sx / 2, 0}, {sx / 2, sz}, {0, sz / 2}, {sx, sz / 2}};
        for (int t = 0; t < this.siteTries; t++) {
            int x = c.getMiddleBlockX() + (t == 0 ? 0 : random.nextInt(2 * this.siteSearch + 1) - this.siteSearch);
            int z = c.getMiddleBlockZ() + (t == 0 ? 0 : random.nextInt(2 * this.siteSearch + 1) - this.siteSearch);
            if (!biomeAt(ctx, x, z)) {
                continue;
            }
            int h = height(ctx, x, z);
            if (h < this.minGround || h <= floor + 1) {
                continue;
            }
            int px = x - a.getX(), pz = z - a.getZ();
            int lo = h, hi = h;
            boolean ok = true;
            for (int[] p : probe) {
                BlockPos q = turn(p[0], p[1], rot);
                int k = height(ctx, px + q.getX(), pz + q.getZ());
                if (k <= floor + 1) {
                    ok = false;
                    break;
                }
                lo = Math.min(lo, k);
                hi = Math.max(hi, k);
            }
            if (!ok || hi - lo > this.maxSlope) {
                continue;
            }
            BlockPos at = new BlockPos(px, h - ay, pz);
            BlockPos start = new BlockPos(x, h, z);
            Variant v = pick;
            return Optional.of(new GenerationStub(start, b -> b.addPiece(
                new AshenLandmarkPiece(ctx.structureTemplateManager(), v.template(), at, rot, this.underfill, this.fill,
                    this.guards.orElse(null)))));
        }
        return Optional.empty();
    }

    @Override
    public StructureType<?> type() {
        return FTStructures.ASHEN_LANDMARK.get();
    }
}
