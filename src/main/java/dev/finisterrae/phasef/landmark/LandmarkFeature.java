package dev.finisterrae.phasef.landmark;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.finisterrae.phasef.Antipodes;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * One biome landmark, picked by kind. Each configured feature (data/finisterrae/worldgen/configured_feature/landmark_*.json)
 * names its kind, the blocks of each role, the plants that dress it, the hanging plants under it, its size range and the
 * chances of plants and hangings; the placed feature beside it sets the biome and rarity. Every landmark keeps within
 * 23 blocks of its chunk centre. An optional avoid_structures tag (for example #finisterrae:ashen_landmarks) skips the
 * landmark wherever a structure in that tag touches the chunks it could reach, so it never cuts into one.
 * <ul>
 * <li>pearl_arches: a pearlstone arch with a turf top, sometimes with a broken second arch across it.</li>
 * <li>hanging_gardens: a floating driftstone islet with satellites, stone strands and vines hanging below.</li>
 * <li>bloom_tree: a leaning pale stem under a wide drooping bloom cap with stem veils.</li>
 * <li>understory: a grove of wandering chorus trunks under glowing pith canopies with pod lanterns.</li>
 * <li>bent_cliff_tree: a tree leaning out over a cliff edge with a blossom crown, chalk-streaked cliff faces, and
 * optional wall plants (a "wall" block such as cliff lichen) in patches on the chalk.</li>
 * <li>chorus_coil: a twisted crag spire with a chorus trunk spiralling round it.</li>
 * <li>glass_spikes: a burst of fused ash glass spikes in an ash field.</li>
 * <li>banded_mesa: a stepped strata stone mesa split by a canyon, with dead snags.</li>
 * <li>ember_vents: a charred crater with an ember floor and hollow smoking chimneys.</li>
 * <li>titan_ribs: a half-buried giant skeleton: spine, skull and a ribcage with broken ribs.</li>
 * <li>ink_caps: a tall stem under a ragged ink-dripping bell cap.</li>
 * <li>spine_ridge: a snaking row of giant vertebrae with spikes and wings on shale ground.</li>
 * <li>pearl_domes: sunken nacre domes, the big one cracked across its top.</li>
 * <li>brine_terraces: concentric brine crust shelves rimmed into basins, filled to one block under the rim with the
 * "fill" block (Void Brine) and sealed by the body block, or left dry without one.</li>
 * <li>conch_spires: a banded spiral shell spire, or a fallen open shell.</li>
 * <li>hanging_forest: glowing rock stalactites, root strands and bulbs under an Antipodes slab.</li>
 * <li>halo_garden: a standing stone ring over a halo stone court with small islets orbiting it.</li>
 * <li>root_cathedral: a huge broken trunk on seven arching buttress roots.</li>
 * </ul>
 */
public class LandmarkFeature extends Feature<LandmarkFeature.Config> {
    public record Config(String kind, Map<String, BlockState> blocks, List<BlockState> plants, List<BlockState> hanging,
                         IntProvider size, float plantChance, float hangChance, Optional<HolderSet<Block>> replace,
                         Optional<TagKey<Structure>> avoidStructures)
        implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("kind").forGetter(Config::kind),
            Codec.unboundedMap(Codec.STRING, BlockState.CODEC).fieldOf("blocks").forGetter(Config::blocks),
            BlockState.CODEC.listOf().optionalFieldOf("plants", List.of()).forGetter(Config::plants),
            BlockState.CODEC.listOf().optionalFieldOf("hanging", List.of()).forGetter(Config::hanging),
            net.minecraft.util.valueproviders.IntProvider.codec(1, 64).fieldOf("size").forGetter(Config::size),
            Codec.floatRange(0, 1).optionalFieldOf("plant_chance", 0.3F).forGetter(Config::plantChance),
            Codec.floatRange(0, 1).optionalFieldOf("hang_chance", 0.2F).forGetter(Config::hangChance),
            RegistryCodecs.homogeneousList(Registries.BLOCK).optionalFieldOf("replace").forGetter(Config::replace),
            TagKey.hashedCodec(Registries.STRUCTURE).optionalFieldOf("avoid_structures").forGetter(Config::avoidStructures)
        ).apply(i, Config::new));

        BlockState b(String role) {
            return blocks.get(role);
        }

        HolderSet<Block> rep() {
            return replace.orElse(null);
        }
    }

    private static final double TAU = Math.PI * 2;
    private static final Direction[] SEAL = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN};

    public LandmarkFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> ctx) {
        Config c = ctx.config();
        Sculpt s = new Sculpt(ctx.level(), ctx.random(), ctx.origin());
        int size = c.size().sample(ctx.random());
        if (c.b("body") == null) {
            return false;
        }
        if (c.avoidStructures().isPresent() && nearStructure(ctx.level(), ctx.origin(), c.avoidStructures().get())) {
            return false;
        }
        return switch (c.kind()) {
            case "pearl_arches" -> pearlArches(s, c, size);
            case "hanging_gardens" -> hangingGardens(s, c, size, ctx.origin().getY());
            case "bloom_tree" -> bloomTree(s, c, size);
            case "understory" -> understory(s, c, size);
            case "bent_cliff_tree" -> bentCliffTree(s, c, size);
            case "chorus_coil" -> chorusCoil(s, c, size);
            case "glass_spikes" -> glassSpikes(s, c, size);
            case "banded_mesa" -> bandedMesa(s, c, size);
            case "ember_vents" -> emberVents(s, c, size);
            case "titan_ribs" -> titanRibs(s, c, size);
            case "ink_caps" -> inkCaps(s, c, size);
            case "spine_ridge" -> spineRidge(s, c, size);
            case "pearl_domes" -> pearlDomes(s, c, size);
            case "brine_terraces" -> brineTerraces(s, c, size);
            case "conch_spires" -> conchSpires(s, c, size);
            case "hanging_forest" -> hangingForest(s, c, size);
            case "halo_garden" -> haloGarden(s, c, size);
            case "root_cathedral" -> rootCathedral(s, c, size);
            default -> false;
        };
    }

    // ---------------- helpers ----------------

    /**
     * True when a structure in the tag reaches into the 3x3 chunks around the origin chunk. A landmark keeps within 23
     * blocks of its chunk centre, so it never leaves those chunks. Each chunk holds a reference to every structure whose
     * box touches it, and those references are all in place before any feature is placed.
     */
    public static boolean nearStructure(WorldGenLevel level, BlockPos origin, TagKey<Structure> tag) {
        var reg = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        int cx = origin.getX() >> 4, cz = origin.getZ() >> 4;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (!level.hasChunk(cx + dx, cz + dz)) {
                    continue;
                }
                ChunkAccess chunk = level.getChunk(cx + dx, cz + dz);
                for (var e : chunk.getAllReferences().entrySet()) {
                    if (!e.getValue().isEmpty() && reg.wrapAsHolder(e.getKey()).is(tag)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /** A drift block state held at one shade (taken modulo its band count); other blocks pass through. */
    private static BlockState pin(BlockState st, int shade) {
        if (st.getBlock() instanceof DriftBlock d) {
            return st.setValue(DriftBlock.SHADE, Math.floorMod(shade, d.bands()));
        }
        return st;
    }

    private static double[][] arr(List<double[]> l) {
        return l.toArray(new double[0][]);
    }

    /** A chipped ellipsoid. */
    private static LongSet ellipsoid(Sculpt s, double x0, double y0, double z0, double rx, double ry, double rz,
                                     double coarseAmp, double fineAmp) {
        LongOpenHashSet out = new LongOpenHashSet();
        double band = coarseAmp + fineAmp;
        int ex = (int) Math.ceil(rx + band + 1), ey = (int) Math.ceil(ry + band + 1), ez = (int) Math.ceil(rz + band + 1);
        double rm = Math.min(rx, Math.min(ry, rz));
        for (int dx = -ex; dx <= ex; dx++) {
            for (int dy = -ey; dy <= ey; dy++) {
                for (int dz = -ez; dz <= ez; dz++) {
                    int x = (int) Math.floor(x0) + dx, y = (int) Math.floor(y0) + dy, z = (int) Math.floor(z0) + dz;
                    double qx = (x + 0.5 - x0) / rx, qy = (y + 0.5 - y0) / ry, qz = (z + 0.5 - z0) / rz;
                    double sdf = (Math.sqrt(qx * qx + qy * qy + qz * qz) - 1) * rm;
                    if (sdf > band) {
                        continue;
                    }
                    if (sdf < -band || sdf + s.chip(x, y, z, coarseAmp, fineAmp) < 0) {
                        out.add(BlockPos.asLong(x, y, z));
                    }
                }
            }
        }
        return out;
    }

    private static void fillRaw(Sculpt s, LongSet shape, BlockState st) {
        for (long k : shape) {
            s.setRaw(BlockPos.getX(k), BlockPos.getY(k), BlockPos.getZ(k), st);
        }
    }

    /** Plants on the top faces of a shape, at chance each. */
    private static void plantTops(Sculpt s, Config c, LongSet shape, float chance) {
        if (c.plants().isEmpty()) {
            return;
        }
        for (long k : Sculpt.tops(shape)) {
            if (s.r.nextFloat() < chance) {
                s.plant(c.plants().get(s.r.nextInt(c.plants().size())), BlockPos.getX(k), BlockPos.getY(k) + 1, BlockPos.getZ(k));
            }
        }
    }

    /** Hangs one role's block as wandering strands under a shape's undersides. */
    private static void strands(Sculpt s, BlockState strand, LongArrayList under, float chance, int min, int max) {
        if (strand == null) {
            return;
        }
        for (long k : under) {
            if (s.r.nextFloat() < chance) {
                s.hang(BlockPos.getX(k), BlockPos.getY(k) - 1, BlockPos.getZ(k), strand, min + s.r.nextInt(max - min + 1));
            }
        }
    }

    private static LongArrayList under(LongSet... shapes) {
        LongOpenHashSet all = new LongOpenHashSet();
        for (LongSet sh : shapes) {
            all.addAll(sh);
        }
        return Sculpt.undersides(all);
    }

    private int[] centre(Sculpt s) {
        int x0 = s.cx + s.r.nextInt(5) - 2, z0 = s.cz + s.r.nextInt(5) - 2;
        int g = s.ground(x0, z0);
        return g == Sculpt.NONE ? null : new int[]{x0, g, z0};
    }

    // ---------------- 1A pearl arches ----------------

    private boolean pearlArches(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        int rr = clamp(size, 8, 17);
        if (!s.footing(x0, z0, g, rr)) {
            return false;
        }
        RandomSource r = s.r;
        double yaw = r.nextDouble() * Math.PI;
        LongSet arch = arch(s, x0 + 0.5, g - 1, z0 + 0.5, rr, yaw, 0.05, 3.09, r.nextDouble() * TAU);
        s.fill(arch, c.b("body"));
        LongOpenHashSet all = new LongOpenHashSet(arch);
        if (r.nextBoolean()) {
            double r2 = rr * 0.6;
            LongSet second = arch(s, x0 + 0.5, g - 1, z0 + 0.5, r2, yaw + Math.PI / 2, 1.0, 3.1, r.nextDouble() * TAU);
            s.fillNew(second, c.b("body"));
            all.addAll(second);
        }
        s.topLayer(all, c.b("top"), 1);
        s.commit();
        s.hangUnder(Sculpt.undersides(all), c.hanging(), c.hangChance(), 4);
        s.plants(c.plants(), c.plantChance(), x0, z0, 21, g + rr + 6, rr + 18);
        return true;
    }

    private static LongSet arch(Sculpt s, double x0, double y0, double z0, double rr, double yaw, double a0, double a1, double k) {
        double dx = Math.cos(yaw), dz = Math.sin(yaw);
        List<double[]> p = new ArrayList<>();
        int n = (int) (Math.PI * rr * 1.3) + 8;
        double[] first = null, last = null;
        for (int i = 0; i < n; i++) {
            double a = a0 + (a1 - a0) * i / (n - 1);
            double w = 1 + 0.12 * Math.sin(a * 3 + k);
            double u = -Math.cos(a) * rr * w;
            double[] q = {x0 + dx * u, y0 + Math.sin(a) * rr * w * 1.05, z0 + dz * u};
            p.add(q);
            if (first == null) {
                first = q;
            }
            last = q;
        }
        // legs run on into the ground so uneven footing never leaves a gap
        for (int d = 1; d <= 6; d++) {
            if (a0 < 0.5) {
                p.add(0, new double[]{first[0], first[1] - d, first[2]});
            }
            if (a1 > 2.6) {
                p.add(new double[]{last[0], last[1] - d, last[2]});
            }
        }
        return s.tube(arr(p), 0.17 * rr, 0.15 * rr, 0.8, 1.1);
    }

    // ---------------- 1B hanging gardens ----------------

    private boolean hangingGardens(Sculpt s, Config c, int size, int y0) {
        RandomSource r = s.r;
        int x0 = s.cx + r.nextInt(5) - 2, z0 = s.cz + r.nextInt(5) - 2;
        if (!s.inY(y0 - 24) || !s.inY(y0 + 12)) {
            return false;
        }
        for (int[] d : new int[][]{{0, 0}, {6, 0}, {-6, 0}, {0, 6}, {0, -6}}) {
            if (!s.air(x0 + d[0], y0, z0 + d[1]) || !s.air(x0 + d[0], y0 - 8, z0 + d[1]) || !s.air(x0 + d[0], y0 + 5, z0 + d[1])) {
                return false;
            }
        }
        int rad = clamp(size, 5, 11);
        LongOpenHashSet all = new LongOpenHashSet(s.island(x0 + 0.5, y0, z0 + 0.5, rad, 0.85 * rad, 3, 1.5));
        int sats = 1 + r.nextInt(2);
        for (int i = 0; i < sats; i++) {
            double ang = r.nextDouble() * TAU;
            double sr = rad * 0.4 + 1;
            double d = Math.min(rad * 1.3 + 2 + r.nextDouble() * 3, 20 - sr * 1.4);
            all.addAll(s.island(x0 + 0.5 + Math.cos(ang) * d, y0 + r.nextInt(9) - 4, z0 + 0.5 + Math.sin(ang) * d, sr, 0.9 * sr, 1.5, 1));
        }
        int blocked = 0;
        for (long k : all) {
            if (!s.air(BlockPos.getX(k), BlockPos.getY(k), BlockPos.getZ(k))) {
                blocked++;
            }
        }
        if (blocked > all.size() / 20) {
            return false;
        }
        s.fill(all, c.b("body"));
        s.topLayer(all, c.b("top"), 1);
        s.commit();
        LongArrayList under = Sculpt.undersides(all);
        strands(s, c.b("strand"), under, 0.06F, 4, 16);
        strands(s, c.b("strand_alt"), under, 0.04F, 4, 12);
        s.hangUnder(under, c.hanging(), c.hangChance(), 6);
        plantTops(s, c, all, c.plantChance());
        return true;
    }

    // ---------------- 1C bloom tree ----------------

    private boolean bloomTree(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        RandomSource r = s.r;
        int h = clamp(size, 14, 30);
        double rr = clamp(0.42 * h, 6, 13);
        if (!s.footing(x0, z0, g, 4)) {
            return false;
        }
        double lx = (r.nextDouble() - 0.5) * 0.4, lz = (r.nextDouble() - 0.5) * 0.4;
        List<double[]> p = new ArrayList<>();
        for (int i = -2; i <= h; i++) {
            double t = Math.max(0, i) / (double) h;
            p.add(new double[]{x0 + 0.5 + lx * t * h + Math.sin(t * 3) * 0.6, g + i, z0 + 0.5 + lz * t * h});
        }
        double k = rr / 12.0;
        LongSet stem = s.tube(arr(p), Math.max(1.0, 2.6 * k), Math.max(0.8, 1.4 * k), 0.4, 0.3);
        s.fill(stem, c.b("stem") != null ? c.b("stem") : c.b("body"));
        double tx = x0 + 0.5 + lx * h + Math.sin(3) * 0.6, tz = z0 + 0.5 + lz * h;
        int cy = g + h;
        LongOpenHashSet cap = new LongOpenHashSet();
        int reach = (int) Math.ceil(rr + 3);
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                int x = (int) Math.floor(tx) + dx, z = (int) Math.floor(tz) + dz;
                double ex = x + 0.5 - tx, ez = z + 0.5 - tz;
                double dd = Math.sqrt(ex * ex + ez * ez);
                if (dd - rr + s.chip(x, cy, z, 1.0, 0.8) > 0) {
                    continue;
                }
                double q = (dd / rr) * (dd / rr) * 7;
                for (int y = (int) Math.floor(cy - q); y <= (int) Math.floor(cy + 4 - q); y++) {
                    if (y > cy - q && y < cy + 4 - q + s.chip(x, y, z, 0, 0.6)) {
                        cap.add(BlockPos.asLong(x, y, z));
                    }
                }
            }
        }
        s.fill(cap, c.b("body"));
        s.commit();
        LongArrayList under = Sculpt.undersides(cap);
        strands(s, c.b("veil"), under, 0.05F, 2, 6);
        s.hangUnder(under, c.hanging(), c.hangChance(), 4);
        plantTops(s, c, cap, c.plantChance() * 0.6F);
        s.plants(c.plants(), c.plantChance(), x0, z0, 21, g + 6, 20);
        return true;
    }

    // ---------------- 2A glowing understory ----------------

    private boolean understory(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        RandomSource r = s.r;
        int rad = clamp(size, 7, 11);
        BlockState ground = c.b("ground");
        if (ground != null) {
            s.skin(x0, z0, rad + 3, ground, null, 1, c.rep());
        }
        BlockState trunk = c.b("trunk") != null ? c.b("trunk") : c.b("body");
        BlockState canopy = c.b("canopy") != null ? c.b("canopy") : c.b("body");
        int n = 3 + r.nextInt(3);
        LongOpenHashSet canopies = new LongOpenHashSet();
        for (int i = 0; i < n; i++) {
            double ang = r.nextDouble() * TAU, d = r.nextDouble() * rad * 0.6;
            int bx = (int) Math.floor(x0 + Math.cos(ang) * d), bz = (int) Math.floor(z0 + Math.sin(ang) * d);
            int bg = s.ground(bx, bz);
            if (bg == Sculpt.NONE || Math.abs(bg - g) > 8) {
                continue;
            }
            int hgt = 16 + r.nextInt(9);
            double ph = r.nextDouble() * TAU, ph2 = r.nextDouble() * TAU;
            List<double[]> p = new ArrayList<>();
            for (int y = -2; y <= hgt; y++) {
                p.add(new double[]{bx + 0.5 + 1.8 * Math.sin(y / 5.0 + ph), bg + y, bz + 0.5 + 1.8 * Math.cos(y / 6.0 + ph2)});
            }
            s.fill(s.tube(arr(p), 1.6, 0.9, 0.5, 0.4), trunk);
            double[] top = p.get(p.size() - 1);
            double sc = 0.8 + r.nextDouble() * 0.3;
            canopies.addAll(ellipsoid(s, top[0], top[1], top[2], 6.5 * sc, 2.5, 6.5 * sc, 1.2, 0.8));
        }
        if (canopies.isEmpty()) {
            return false;
        }
        s.fillNew(canopies, canopy);
        s.commit();
        s.hangUnder(Sculpt.undersides(canopies), c.hanging(), c.hangChance(), 3);
        s.plants(c.plants(), c.plantChance(), x0, z0, 18, g + 6, 16);
        return true;
    }

    // ---------------- 2B bent cliff tree ----------------

    private boolean bentCliffTree(Sculpt s, Config c, int size) {
        RandomSource r = s.r;
        int bx = 0, bz = 0, bg = Sculpt.NONE;
        double dx = 0, dz = 0;
        search:
        for (int tries = 0; tries < 16; tries++) {
            int x = s.cx + r.nextInt(9) - 4, z = s.cz + r.nextInt(9) - 4;
            int g = s.ground(x, z);
            if (g == Sculpt.NONE) {
                continue;
            }
            int a0 = r.nextInt(8);
            for (int j = 0; j < 8; j++) {
                double a = (a0 + j) * Math.PI / 4;
                double ux = Math.cos(a), uz = Math.sin(a);
                int og = s.ground((int) Math.floor(x + 0.5 + ux * 4), (int) Math.floor(z + 0.5 + uz * 4));
                if (og == Sculpt.NONE || og < g - 6) {
                    bx = x;
                    bz = z;
                    bg = g;
                    dx = ux;
                    dz = uz;
                    break search;
                }
            }
        }
        if (bg == Sculpt.NONE) {
            return false;
        }
        int len = clamp(size, 10, 16);
        while (len > 8 && (Math.abs(bx + dx * len - s.cx) > 16 || Math.abs(bz + dz * len - s.cz) > 16)) {
            len--;
        }
        List<double[]> p = new ArrayList<>();
        int n = len * 2;
        for (int i = -2; i <= n; i++) {
            double t = Math.max(0, i) / (double) n;
            double rise = 0.64 * len * Math.pow(t, 2.2) - 2 * Math.sin(3.1 * t);
            double y = i < 0 ? bg + i : bg + rise;
            p.add(new double[]{bx + 0.5 - dx + dx * t * len, y, bz + 0.5 - dz + dz * t * len});
        }
        LongSet trunk = s.tube(arr(p), 1.6, 0.7, 0.4, 0.3);
        double[] tip = p.get(p.size() - 1);
        LongSet crown = c.b("crown") == null ? new LongOpenHashSet()
            : ellipsoid(s, tip[0], tip[1] + 1, tip[2], 4.5, 2.8, 4.5, 1.0, 0.7);
        // chalk streaks down the cliff faces round the root
        BlockState face = c.b("face");
        if (face != null) {
            for (int x = bx - 9; x <= bx + 9; x++) {
                for (int z = bz - 9; z <= bz + 9; z++) {
                    if ((x - bx) * (x - bx) + (z - bz) * (z - bz) > 81 || !s.in(x, z)) {
                        continue;
                    }
                    if (s.noise2(x, z, 3.0) < -0.2) {
                        continue;
                    }
                    for (int y = bg + 2; y >= bg - 24; y--) {
                        BlockState at = s.world(x, y, z);
                        if (!at.isSolid() || at.hasBlockEntity() || (c.rep() != null && !at.is(c.rep()))) {
                            continue;
                        }
                        for (Direction d : Direction.Plane.HORIZONTAL) {
                            if (s.air(x + d.getStepX(), y, z + d.getStepZ())) {
                                s.set(x, y, z, face);
                                int ix = x - d.getStepX(), iz = z - d.getStepZ();
                                BlockState in = s.world(ix, y, iz);
                                if (in.isSolid() && !in.hasBlockEntity() && (c.rep() == null || in.is(c.rep()))) {
                                    s.set(ix, y, iz, face);
                                }
                                break;
                            }
                        }
                    }
                }
            }
        }
        s.fill(trunk, c.b("body"));
        if (!crown.isEmpty()) {
            s.fillNew(crown, c.b("crown"));
        }
        s.commit();
        if (face != null) {
            wallPlants(s, c.b("wall"), face, bx, bz, bg);
        }
        s.hangUnder(Sculpt.undersides(trunk), c.hanging(), c.hangChance(), 1);
        s.plants(c.plants(), c.plantChance(), bx, bz, 12, bg + 6, 14);
        return true;
    }

    /**
     * Patches of a multiface wall plant on the open sides of the face block round a cliff root: each air cell beside the
     * face block, inside a noise patch, takes the plant on every side that touches the face block.
     */
    private static void wallPlants(Sculpt s, BlockState wall, BlockState face, int bx, int bz, int bg) {
        if (wall == null || !(wall.getBlock() instanceof MultifaceBlock)) {
            return;
        }
        Block faceBlock = face.getBlock();
        for (int x = bx - 10; x <= bx + 10; x++) {
            for (int z = bz - 10; z <= bz + 10; z++) {
                if ((x - bx) * (x - bx) + (z - bz) * (z - bz) > 100 || !s.in(x, z)) {
                    continue;
                }
                for (int y = bg + 3; y >= bg - 24; y--) {
                    if (!s.air(x, y, z) || s.noise(x, y * 1.6, z, 3.5) < 0.12 || s.r.nextFloat() < 0.3F) {
                        continue;
                    }
                    BlockState st = wall;
                    boolean any = false;
                    for (Direction d : Direction.Plane.HORIZONTAL) {
                        if (s.world(x + d.getStepX(), y, z + d.getStepZ()).is(faceBlock)) {
                            st = st.setValue(MultifaceBlock.getFaceProperty(d), true);
                            any = true;
                        }
                    }
                    if (any) {
                        s.plant(st, x, y, z);
                    }
                }
            }
        }
    }

    // ---------------- 2C chorus coil ----------------

    private boolean chorusCoil(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        if (!s.footing(x0, z0, g, 8)) {
            return false;
        }
        RandomSource r = s.r;
        int h = clamp(size, 36, 56);
        LongSet spire = s.spire(x0 + 0.5, g - 3, z0 + 0.5, 6.5, h, 1.2, 0, 0, 1.2, 1.2, 0.8);
        BlockState ground = c.b("ground");
        if (ground != null) {
            s.skin(x0, z0, 14, ground, null, 1, c.rep());
        }
        s.fill(spire, c.b("body"));
        s.topLayer(spire, c.b("top"), 1);
        LongSet coil = new LongOpenHashSet();
        BlockState wood = c.b("coil");
        if (wood != null) {
            double a0 = r.nextDouble() * TAU, turns = 3.2;
            int n = 280;
            double[][] p = new double[n][];
            for (int i = 0; i < n; i++) {
                double t = i / (double) (n - 1);
                double ang = a0 + t * turns * TAU;
                double rr = 9.5 * (1 - 0.75 * t);
                p[i] = new double[]{x0 + 0.5 + Math.cos(ang) * rr, g - 1 + t * h * 0.85, z0 + 0.5 + Math.sin(ang) * rr};
            }
            coil = s.tube(p, 2.0, 1.1, 0.6, 0.6);
            s.fill(coil, wood);
        }
        s.commit();
        s.hangUnder(Sculpt.undersides(coil), c.hanging(), c.hangChance(), 4);
        s.plants(c.plants(), c.plantChance(), x0, z0, 21, g + 6, 16);
        return true;
    }

    // ---------------- 3A glass spikes ----------------

    private boolean glassSpikes(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        RandomSource r = s.r;
        int n = 5 + r.nextInt(3), c0 = r.nextInt(6);
        for (int k = 0; k < n; k++) {
            boolean main = k == 0;
            double len = main ? clamp(size, 18, 40) : clamp(size, 18, 40) * (0.35 + 0.35 * r.nextDouble());
            double az = r.nextDouble() * TAU;
            double el = Math.toRadians(main ? 65 + r.nextDouble() * 20 : 40 + r.nextDouble() * 40);
            if (len * Math.cos(el) > 16) {
                len = 16 / Math.cos(el);
            }
            double off = main ? 0 : r.nextDouble() * 4;
            double bx = x0 + 0.5 + Math.cos(az) * off, bz = z0 + 0.5 + Math.sin(az) * off;
            int bg = s.ground((int) Math.floor(bx), (int) Math.floor(bz));
            double by = (bg == Sculpt.NONE ? g : bg) - 3;
            int m = (int) Math.ceil(len) + 1;
            double[][] p = new double[m][];
            double[] rad = new double[m];
            for (int i = 0; i < m; i++) {
                double t = i / (double) (m - 1);
                p[i] = new double[]{bx + Math.cos(az) * Math.cos(el) * t * len, by + Math.sin(el) * t * len,
                    bz + Math.sin(az) * Math.cos(el) * t * len};
                rad[i] = (main ? 2.6 : 1.5) * Math.pow(1 - t, 0.9) + 0.35;
            }
            fillRaw(s, s.tube(p, rad, 0.5, 0.3), pin(c.b("body"), c0 + k));
        }
        s.commit();
        s.cover(c.b("cover"), x0, z0, 19, 0.45, g + 10);
        s.plants(c.plants(), c.plantChance(), x0, z0, 20, g + 8, 18);
        return true;
    }

    // ---------------- 3B banded mesa ----------------

    private boolean bandedMesa(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        RandomSource r = s.r;
        int rad = clamp(size, 10, 18);
        if (!s.footing(x0, z0, g, rad * 0.7)) {
            return false;
        }
        double ht = 8 + rad * 0.6;
        double k0 = r.nextDouble() * TAU, k1 = r.nextDouble() * TAU;
        double ca = Math.cos(r.nextDouble() * Math.PI), sa = Math.sin(Math.acos(ca));
        int reach = (int) Math.ceil(rad * 1.3);
        LongOpenHashSet mesa = new LongOpenHashSet();
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                int x = x0 + dx, z = z0 + dz;
                if (!s.in(x, z)) {
                    continue;
                }
                double ang = Math.atan2(dz, dx);
                double redge = rad * (1 + 0.15 * Math.sin(3 * ang + k0) + 0.08 * Math.sin(7 * ang + k1));
                double rho = Math.sqrt(dx * dx + dz * dz) / redge;
                if (rho + s.chip(x, g, z, 0.06, 0.04) > 1) {
                    continue;
                }
                double hh = ht * (1 - rho * rho * rho) + s.noise2(x, z, 4.0) * 1.5;
                int top = g + (int) (Math.floor(hh / 4) * 4);
                int cg = s.ground(x, z);
                int base = (cg == Sculpt.NONE ? g : Math.min(cg, g)) - 2;
                double px = dx * ca - dz * sa, pz = dx * sa + dz * ca;
                double cw = Math.abs(px * 0.6 - pz * 0.8 + 4 * Math.sin(pz / 6));
                for (int y = base; y <= top; y++) {
                    if (y > g + 1 && cw < 2.5 + 2.0 * (y - g) / ht) {
                        continue;
                    }
                    if (y == top && s.chip(x, y, z, 0, 1) > 0.55) {
                        continue;
                    }
                    mesa.add(BlockPos.asLong(x, y, z));
                }
            }
        }
        s.fill(mesa, c.b("body"));
        s.commit();
        int fromY = g + (int) ht + 6;
        s.cover(c.b("cover"), x0, z0, 21, 0.35, fromY);
        BlockState snag = c.b("snag");
        if (snag != null) {
            int ns = 2 + r.nextInt(2);
            for (int i = 0; i < ns; i++) {
                int x = x0 + r.nextInt(rad + 1) - rad / 2, z = z0 + r.nextInt(rad + 1) - rad / 2;
                int y = fromY;
                while (y > g - 4 && s.air(x, y, z)) {
                    y--;
                }
                if (!s.world(x, y, z).isSolid()) {
                    continue;
                }
                int sh = 4 + r.nextInt(4);
                for (int j = 1; j <= sh && s.air(x, y + j, z); j++) {
                    s.level.setBlock(new BlockPos(x, y + j, z), snag.trySetValue(BlockStateProperties.AXIS, Direction.Axis.Y), 2);
                }
            }
        }
        s.plants(c.plants(), c.plantChance(), x0, z0, 21, fromY, (int) ht + 16);
        return true;
    }

    // ---------------- 3C ember vents ----------------

    private boolean emberVents(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        RandomSource r = s.r;
        int rad = clamp(size, 5, 9);
        BlockState body = c.b("body");
        BlockState ember = c.b("ember") != null ? c.b("ember") : body;
        BlockState air = Sculpt.airState();
        double k = r.nextDouble() * TAU;
        int reach = rad + 4;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                int x = x0 + dx, z = z0 + dz;
                double dd = Math.sqrt(dx * dx + dz * dz) + s.chip(x, g, z, 0.5, 0.4);
                double ang = Math.atan2(dz, dx);
                int cg = s.ground(x, z);
                if (cg == Sculpt.NONE) {
                    continue;
                }
                if (dd < rad) {
                    int floor = g - (int) ((rad - dd) * 0.7);
                    for (int y = floor + 1; y <= Math.max(cg, g) + 2; y++) {
                        s.setRaw(x, y, z, air);
                    }
                    s.set(x, floor, z, s.noise(x, floor, z, 2.5) > 0.35 ? ember : body);
                } else if (dd < rad + 2.5) {
                    double edge = (dd - rad) / 2.5;
                    double rimH = 4 + 3 * Math.sin(5 * ang + k);
                    int top = g + (int) (rimH * (1 - Math.abs(edge - 0.35) * 1.2) + s.chip(x, g, z, 0.6, 0.8));
                    for (int y = Math.min(cg, g) - 1; y <= top; y++) {
                        s.set(x, y, z, r.nextFloat() < 0.08F ? ember : body);
                    }
                }
            }
        }
        int chimneys = 1 + r.nextInt(3);
        for (int i = 0; i < chimneys; i++) {
            double ang = r.nextDouble() * TAU, d = Math.min(rad + 4 + r.nextDouble() * 4, 15);
            double hx = x0 + 0.5 + Math.cos(ang) * d, hz = z0 + 0.5 + Math.sin(ang) * d;
            int cg = s.ground((int) Math.floor(hx), (int) Math.floor(hz));
            if (cg == Sculpt.NONE) {
                continue;
            }
            int h = 8 + r.nextInt(9);
            int floorY = cg + h - 6;
            for (long kk : s.spire(hx, cg - 2, hz, 3.5, h, 1.6, 0, 0, 0.8, 0.8, 0.6)) {
                int x = BlockPos.getX(kk), y = BlockPos.getY(kk), z = BlockPos.getZ(kk);
                double ex = x + 0.5 - hx, ez = z + 0.5 - hz;
                boolean core = ex * ex + ez * ez < 1.3 * 1.3;
                if (core && y > floorY) {
                    continue;
                }
                s.set(x, y, z, core && y == floorY ? ember : body);
            }
        }
        s.commit();
        s.plants(c.plants(), c.plantChance(), x0, z0, 20, g + 12, 30);
        return true;
    }

    // ---------------- 4A titan ribs ----------------

    private boolean titanRibs(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        RandomSource r = s.r;
        double len = clamp(size, 30, 34);
        if (!s.footing(x0, z0, g, len / 2)) {
            return false;
        }
        double th = (r.nextBoolean() ? 0 : Math.PI / 2) + (r.nextDouble() - 0.5) * 0.3 + (r.nextBoolean() ? Math.PI : 0);
        double dx = Math.cos(th), dz = Math.sin(th), px = -dz, pz = dx;
        double cx = x0 + 0.5, cz = z0 + 0.5;
        LongOpenHashSet bones = new LongOpenHashSet();
        List<double[]> sp = new ArrayList<>();
        for (double u = -len / 2; u <= len / 2 - 3; u += 0.5) {
            sp.add(new double[]{cx + dx * u, g + 1 + 1.5 * Math.sin((u / len + 0.5) * Math.PI), cz + dz * u});
        }
        bones.addAll(s.tube(arr(sp), 1.4, 1.0, 0.4, 0.4));
        double sx = cx + dx * (len / 2 - 1), sz = cz + dz * (len / 2 - 1), sy = g + 2.5;
        LongSet skull = ellipsoid(s, sx, sy, sz, 3.5, 2.8, 3.5, 0.4, 0.5);
        for (int side = -1; side <= 1; side += 2) {
            double ex = sx + dx * 2 + px * side * 1.4, ez = sz + dz * 2 + pz * side * 1.4, ey = sy + 0.6;
            skull.removeIf((long kk) -> {
                double ax = BlockPos.getX(kk) + 0.5 - ex, ay = BlockPos.getY(kk) + 0.5 - ey, az = BlockPos.getZ(kk) + 0.5 - ez;
                return ax * ax + ay * ay + az * az < 1.2 * 1.2;
            });
        }
        bones.addAll(skull);
        int broke1 = r.nextInt(10), broke2 = r.nextInt(10);
        for (int i = 0; i < 5; i++) {
            double u = -len / 2 + 5 + i * (len - 12) / 4.0;
            double rl = 13 - Math.abs(i - 2) * 1.3;
            double rr = rl / 2;
            for (int side = -1; side <= 1; side += 2) {
                int id = i * 2 + (side > 0 ? 1 : 0);
                double phiMax = id == broke1 || id == broke2 ? 0.4 * Math.PI : 0.78 * Math.PI;
                List<double[]> p = new ArrayList<>();
                int n = 30;
                for (int j = 0; j <= n; j++) {
                    double phi = phiMax * j / n;
                    double t = j / (double) n;
                    double perp = side * rr * 0.9 * Math.sin(phi);
                    double uu = u - t * 1.5;
                    p.add(new double[]{cx + dx * uu + px * perp, g + 1.5 + rr * 1.3 * (1 - Math.cos(phi)), cz + dz * uu + pz * perp});
                }
                bones.addAll(s.tube(arr(p), 1.0, 0.6, 0.4, 0.3));
            }
        }
        s.fill(bones, c.b("body"));
        s.commit();
        s.hangUnder(Sculpt.undersides(bones), c.hanging(), c.hangChance(), 2);
        s.plants(c.plants(), c.plantChance(), x0, z0, 21, g + 4, 16);
        return true;
    }

    // ---------------- 4B ink caps ----------------

    private boolean inkCaps(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        RandomSource r = s.r;
        int h = clamp(size, 16, 34);
        double rr = clamp(4 + 0.22 * h, 6, 11);
        if (!s.footing(x0, z0, g, 3)) {
            return false;
        }
        double lx = (r.nextDouble() - 0.5) * 0.3, lz = (r.nextDouble() - 0.5) * 0.3;
        List<double[]> p = new ArrayList<>();
        for (int i = -2; i <= h; i++) {
            double t = Math.max(0, i) / (double) h;
            p.add(new double[]{x0 + 0.5 + lx * t * h, g + i, z0 + 0.5 + lz * t * h});
        }
        LongSet stem = s.tube(arr(p), 1.8 * rr / 9, 1.1 * rr / 9, 0.4, 0.3);
        s.fill(stem, c.b("stem") != null ? c.b("stem") : c.b("body"));
        double tx = x0 + 0.5 + lx * h, tz = z0 + 0.5 + lz * h;
        int top = g + h + 2;
        double hb = 1.3 * rr;
        LongOpenHashSet bell = new LongOpenHashSet();
        int reach = (int) Math.ceil(rr + 2);
        for (int y = (int) Math.floor(top - hb - 3); y <= top; y++) {
            double t = (top - y) / hb;
            double rb = rr * Math.sqrt(Math.min(1, t)) + 0.6;
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    int x = (int) Math.floor(tx) + dx, z = (int) Math.floor(tz) + dz;
                    if (t > 1 + s.noise2(x, z, 2.0) * 0.25) {
                        continue;
                    }
                    double ex = x + 0.5 - tx, ez = z + 0.5 - tz;
                    double dd = Math.sqrt(ex * ex + ez * ez) + s.chip(x, y, z, 0.3, 0.5);
                    if (dd < rb && (dd > rb - 1.6 || t < 0.12)) {
                        bell.add(BlockPos.asLong(x, y, z));
                    }
                }
            }
        }
        s.fill(bell, c.b("body"));
        s.commit();
        s.hangUnder(Sculpt.undersides(bell), c.hanging(), c.hangChance(), 4);
        s.plants(c.plants(), c.plantChance(), x0, z0, 21, g + 5, 14);
        return true;
    }

    // ---------------- 4C spine ridge ----------------

    private boolean spineRidge(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        RandomSource r = s.r;
        BlockState ground = c.b("ground");
        if (ground != null) {
            s.skin(x0, z0, 18, ground, c.b("under"), 3, c.rep());
        }
        int count = clamp(size, 7, 11);
        double th = r.nextDouble() * Math.PI, ph = r.nextDouble() * TAU;
        double dx = Math.cos(th), dz = Math.sin(th), px = -dz, pz = dx;
        BlockState bone = c.b("body");
        LongOpenHashSet all = new LongOpenHashSet();
        int maxY = g;
        for (int i = 0; i < count; i++) {
            double u = -15 + 30.0 * i / (count - 1);
            double off = 3 * Math.sin(u / 8 + ph);
            double vx = x0 + 0.5 + dx * u + px * off, vz = z0 + 0.5 + dz * u + pz * off;
            int cg = s.ground((int) Math.floor(vx), (int) Math.floor(vz));
            if (cg == Sculpt.NONE) {
                continue;
            }
            double vy = cg + 1.5 + i % 2 * 0.5;
            maxY = Math.max(maxY, cg + 10);
            double slope = 3.0 / 8 * Math.cos(u / 8 + ph);
            double tx = dx + px * slope, tz = dz + pz * slope, tl = Math.sqrt(tx * tx + tz * tz);
            tx /= tl;
            tz /= tl;
            double qx = -tz, qz = tx;
            Direction.Axis ax = Math.abs(tx) > Math.abs(tz) ? Direction.Axis.X : Direction.Axis.Z;
            BlockState disc = bone.trySetValue(BlockStateProperties.AXIS, ax);
            for (int ox = -4; ox <= 4; ox++) {
                for (int oy = -4; oy <= 4; oy++) {
                    for (int oz = -4; oz <= 4; oz++) {
                        int x = (int) Math.floor(vx) + ox, y = (int) Math.floor(vy) + oy, z = (int) Math.floor(vz) + oz;
                        double ex = x + 0.5 - vx, ey = y + 0.5 - vy, ez = z + 0.5 - vz;
                        double a = ex * tx + ez * tz;
                        double rx = ex - tx * a, rz = ez - tz * a;
                        double rad = Math.sqrt(rx * rx + ey * ey + rz * rz);
                        if (Math.abs(a) <= 0.9 && rad >= 1.0 && rad <= 2.8 + s.chip(x, y, z, 0.3, 0.4)) {
                            s.set(x, y, z, disc);
                            all.add(BlockPos.asLong(x, y, z));
                        }
                    }
                }
            }
            double lean = -1 + r.nextDouble() * 0.5;
            double[][] spike = new double[8][];
            for (int j = 0; j < 8; j++) {
                double t = j / 7.0;
                spike[j] = new double[]{vx + tx * lean * t, vy + 2.5 + 5 * t, vz + tz * lean * t};
            }
            LongSet sk = s.tube(spike, 0.9, 0.3, 0.3, 0.2);
            s.fill(sk, bone);
            all.addAll(sk);
            for (int side = -1; side <= 1; side += 2) {
                double[][] wing = new double[6][];
                for (int j = 0; j < 6; j++) {
                    double t = j / 5.0;
                    wing[j] = new double[]{vx + qx * side * (2.4 + 3.5 * t), vy - 0.8 * t, vz + qz * side * (2.4 + 3.5 * t)};
                }
                LongSet wg = s.tube(wing, 0.7, 0.35, 0.3, 0.2);
                s.fill(wg, bone);
                all.addAll(wg);
            }
        }
        if (all.isEmpty()) {
            return false;
        }
        s.commit();
        s.plants(c.plants(), c.plantChance(), x0, z0, 21, maxY, 24);
        return true;
    }

    // ---------------- 5A pearl domes ----------------

    private boolean pearlDomes(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        RandomSource r = s.r;
        int rad = clamp(size, 6, 13);
        if (!s.footing(x0, z0, g, rad * 0.7)) {
            return false;
        }
        double cy = g - 0.18 * rad, ry = 0.8 * rad;
        LongSet big = ellipsoid(s, x0 + 0.5, cy, z0 + 0.5, rad, ry, rad, 0.35, 0.6);
        double ca = Math.cos(r.nextDouble() * Math.PI), sa = Math.sqrt(1 - ca * ca);
        big.removeIf((long k) -> {
            double ex = BlockPos.getX(k) + 0.5 - x0 - 0.5, ez = BlockPos.getZ(k) + 0.5 - z0 - 0.5;
            return BlockPos.getY(k) > cy + 0.45 * ry && Math.abs(ex * ca - ez * sa) < 0.9 + s.noise(BlockPos.getX(k), 0, BlockPos.getZ(k), 2) * 0.4;
        });
        LongOpenHashSet all = new LongOpenHashSet(big);
        int small = 1 + r.nextInt(2);
        for (int i = 0; i < small; i++) {
            int rs = 3 + r.nextInt(3);
            double ang = r.nextDouble() * TAU, d = Math.min(rad + rs + 1, 20 - rs);
            double sx = x0 + 0.5 + Math.cos(ang) * d, sz = z0 + 0.5 + Math.sin(ang) * d;
            int sg = s.ground((int) Math.floor(sx), (int) Math.floor(sz));
            if (sg == Sculpt.NONE) {
                continue;
            }
            all.addAll(ellipsoid(s, sx, sg - 0.18 * rs, sz, rs, 0.8 * rs, rs, 0.35, 0.6));
        }
        all.removeIf((long k) -> BlockPos.getY(k) < g - 4);
        s.fill(all, c.b("body"));
        s.commit();
        s.plants(c.plants(), c.plantChance(), x0, z0, 21, g + (int) ry + 4, (int) ry + 14);
        return true;
    }

    // ---------------- 5B brine terraces ----------------

    private boolean brineTerraces(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        RandomSource r = s.r;
        int rad = clamp(size, 12, 19);
        if (!s.footing(x0, z0, g, rad * 0.7)) {
            return false;
        }
        double w = 3.5, k0 = r.nextDouble() * TAU;
        BlockState body = c.b("body");
        BlockState fill = c.b("fill");
        BlockState air = Sculpt.airState();
        LongOpenHashSet pool = new LongOpenHashSet();
        int reach = (int) Math.ceil(rad * 1.1);
        int topMax = g;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                int x = x0 + dx, z = z0 + dz;
                double ang = Math.atan2(dz, dx);
                double dd = Math.sqrt(dx * dx + dz * dz) * (1 + 0.08 * Math.sin(3 * ang + k0)) + s.noise2(x, z, 3.0) * 0.8;
                if (dd > rad) {
                    continue;
                }
                int shelf = (int) ((rad - dd) / w);
                double inner = (rad - dd) - shelf * w;
                int top = g + 2 * shelf;
                topMax = Math.max(topMax, top);
                int cg = s.ground(x, z);
                int base = (cg == Sculpt.NONE ? g : Math.min(cg, g)) - 1;
                for (int y = base; y <= top; y++) {
                    s.set(x, y, z, body);
                }
                boolean rim = inner < 1.0;
                if (rim) {
                    for (int y = top + 1; y <= top + 2; y++) {
                        if (s.chip(x, y, z, 0.4, 0.6) > -0.5) {
                            s.set(x, y, z, body);
                        }
                    }
                } else {
                    if (cg != Sculpt.NONE) {
                        // the basin of the shelf: clear whatever ground stood above its floor
                        for (int y = top + 1; y <= cg + 1; y++) {
                            s.setRaw(x, y, z, air);
                        }
                    }
                    if (fill != null && s.in(x - 1, z - 1) && s.in(x + 1, z + 1)) {
                        pool.add(BlockPos.asLong(x, top + 1, z));
                    }
                }
            }
        }
        // the brine stands one block under the rim; any open side or floor under it is sealed with the body block
        for (long k : pool) {
            s.setRaw(BlockPos.getX(k), BlockPos.getY(k), BlockPos.getZ(k), fill);
        }
        for (long k : pool) {
            int x = BlockPos.getX(k), y = BlockPos.getY(k), z = BlockPos.getZ(k);
            for (Direction d : SEAL) {
                int nx = x + d.getStepX(), ny = y + d.getStepY(), nz = z + d.getStepZ();
                if (pool.contains(BlockPos.asLong(nx, ny, nz))) {
                    continue;
                }
                BlockState at = s.get(nx, ny, nz);
                if (!at.isSolid() || !at.getFluidState().isEmpty()) {
                    s.set(nx, ny, nz, body);
                }
            }
        }
        s.commit();
        s.plants(c.plants(), c.plantChance(), x0, z0, 21, topMax + 5, topMax - g + 16);
        return true;
    }

    // ---------------- 5C conch spires ----------------

    private boolean conchSpires(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        RandomSource r = s.r;
        BlockState body = c.b("body");
        double cx = x0 + 0.5, cz = z0 + 0.5;
        int topY;
        if (r.nextFloat() < 0.7F) {
            int h = clamp(size, 14, 42);
            double rr = clamp(h / 5.4, 4, 8);
            if (!s.footing(x0, z0, g, rr)) {
                return false;
            }
            double turns = 3.5, a0 = r.nextDouble() * TAU;
            int reach = (int) Math.ceil(rr + 3);
            for (int y = g - 3; y <= g + h; y++) {
                double t = Math.max(0, (y - g) / (double) h);
                double base = rr * Math.pow(1 - t, 1.1) + 0.5;
                for (int dx = -reach; dx <= reach; dx++) {
                    for (int dz = -reach; dz <= reach; dz++) {
                        int x = x0 + dx, z = z0 + dz;
                        double ang = Math.atan2(dz, dx) + Math.PI;
                        double ph = (ang + a0) / TAU - t * turns;
                        double ridge = Math.pow(Math.max(0, Math.cos(TAU * ph)), 4);
                        double rad = base + ridge * (1.0 + base * 0.12);
                        double sdf = Math.sqrt(dx * dx + dz * dz) - rad + s.chip(x, y, z, 0.3, 0.4);
                        if (sdf < 0) {
                            int band = Math.floorMod((int) Math.floor(ang / TAU * 4 + (y - g) / (0.6 * rr)), 4);
                            s.setRaw(x, y, z, pin(body, band));
                        }
                    }
                }
            }
            topY = g + h;
        } else {
            double th = r.nextDouble() * TAU, dx = Math.cos(th), dz = Math.sin(th);
            double len = 22;
            int reach = 18;
            for (int ox = -reach; ox <= reach; ox++) {
                for (int oz = -reach; oz <= reach; oz++) {
                    int x = x0 + ox, z = z0 + oz;
                    double ex = x + 0.5 - cx, ez = z + 0.5 - cz;
                    double a = ex * dx + ez * dz;
                    if (Math.abs(a) > len / 2) {
                        continue;
                    }
                    double t = (a + len / 2) / len;
                    double rad = 6 * Math.pow(1 - t, 1.1) + 0.6;
                    double hperp = -ex * dz + ez * dx;
                    double axisY = g + rad * 0.45;
                    for (int y = g - 3; y <= g + 13; y++) {
                        double dy = y + 0.5 - axisY;
                        double q = Math.sqrt(dy * dy + hperp * hperp) + s.chip(x, y, z, 0.3, 0.4);
                        if (q < rad && (t > 0.4 || q > rad - 1.6)) {
                            double around = Math.atan2(dy, hperp) + Math.PI;
                            int band = Math.floorMod((int) Math.floor(around / TAU * 4 + a / 3.6), 4);
                            s.setRaw(x, y, z, pin(body, band));
                        }
                    }
                }
            }
            topY = g + 13;
        }
        s.commit();
        s.plants(c.plants(), c.plantChance(), x0, z0, 21, g + 8, 16);
        return topY > g;
    }

    // ---------------- 6A hanging forest ----------------

    private boolean hangingForest(Sculpt s, Config c, int size) {
        Optional<Antipodes.Slab> slab = Antipodes.slabFor(s.cx, s.cz);
        if (slab.isEmpty()) {
            return false;
        }
        RandomSource r = s.r;
        BlockState body = c.b("body");
        List<int[]> cols = new ArrayList<>();
        for (int x = s.cx - 21; x <= s.cx + 21; x++) {
            for (int z = s.cz - 21; z <= s.cz + 21; z++) {
                Antipodes.Column col = Antipodes.column(slab.get(), x, z);
                if (col == null || col.top() - col.bottom() < 3) {
                    continue;
                }
                cols.add(new int[]{x, col.bottom(), z});
                if (s.noise2(x, z, 7.0) > -0.3) {
                    for (int y = col.bottom(); y <= col.bottom() + 1; y++) {
                        BlockState at = s.world(x, y, z);
                        if (at.isSolid() && !at.hasBlockEntity()) {
                            s.set(x, y, z, body);
                        }
                    }
                }
            }
        }
        if (cols.size() < 200) {
            return false;
        }
        LongOpenHashSet rock = new LongOpenHashSet();
        int n = 3 + r.nextInt(5);
        for (int i = 0; i < n; i++) {
            int[] at = cols.get(r.nextInt(cols.size()));
            int h = clamp(size, 6, 26) - r.nextInt(6);
            double r0 = 1.4 + h * 0.1;
            int top = at[1] + 1;
            int reach = (int) Math.ceil(r0 * 1.3 + 2);
            double k = r.nextDouble() * TAU;
            for (int y = top; y >= top - h; y--) {
                double t = (top - y) / (double) h;
                double rad = r0 * Math.pow(1 - t, 1.2) + 0.3;
                for (int dx = -reach; dx <= reach; dx++) {
                    for (int dz = -reach; dz <= reach; dz++) {
                        int x = at[0] + dx, z = at[2] + dz;
                        double ang = Math.atan2(dz, dx);
                        double rl = rad * (1 + 0.2 * Math.sin(3 * ang + k + t * 4));
                        if (Math.sqrt(dx * dx + dz * dz) - rl + s.chip(x, y, z, 0.4, 0.5) < 0) {
                            rock.add(BlockPos.asLong(x, y, z));
                        }
                    }
                }
            }
        }
        s.fillNew(rock, body);
        s.commit();
        LongArrayList under = Sculpt.undersides(rock);
        for (int[] col : cols) {
            under.add(BlockPos.asLong(col[0], col[1], col[2]));
        }
        strands(s, c.b("strand"), under, 0.03F, 3, 14);
        s.hangUnder(under, c.hanging(), c.hangChance(), 5);
        return true;
    }

    // ---------------- 6B halo garden ----------------

    private boolean haloGarden(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        RandomSource r = s.r;
        if (!s.footing(x0, z0, g, 10)) {
            return false;
        }
        BlockState body = c.b("body");
        s.skin(x0, z0, 14, body, body, 2, c.rep());
        int rr = clamp(size, 8, 12);
        double cyR = g + rr + 9, yaw = r.nextDouble() * Math.PI;
        int n = (int) (TAU * rr * 1.5);
        double[][] p = new double[n + 1][];
        for (int i = 0; i <= n; i++) {
            double a = TAU * i / n;
            p[i] = new double[]{x0 + 0.5 + Math.cos(yaw) * Math.cos(a) * rr, cyR + Math.sin(a) * rr, z0 + 0.5 + Math.sin(yaw) * Math.cos(a) * rr};
        }
        LongSet ring = s.tube(p, 1.7, 1.7, 0.5, 0.4);
        s.fill(ring, c.b("ring") != null ? c.b("ring") : body);
        LongOpenHashSet islets = new LongOpenHashSet();
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4 + (r.nextDouble() - 0.5) * 0.4;
            double d = rr * 0.9 + 3 + r.nextDouble() * 2;
            double ir = 2 + r.nextDouble() * 1.5;
            islets.addAll(s.island(x0 + 0.5 + Math.cos(a) * d, cyR + Math.sin(k * 1.7) * rr * 0.6, z0 + 0.5 + Math.sin(a) * d,
                ir, ir * 1.2, 1.0, 1.0));
        }
        islets.removeAll(ring);
        s.fillNew(islets, body);
        s.topLayer(islets, c.b("top"), 1);
        s.commit();
        s.hangUnder(Sculpt.undersides(islets), c.hanging(), c.hangChance(), 3);
        plantTops(s, c, islets, c.plantChance());
        s.plants(c.plants(), c.plantChance(), x0, z0, 20, g + 6, 16);
        return true;
    }

    // ---------------- 6C root cathedral ----------------

    private boolean rootCathedral(Sculpt s, Config c, int size) {
        int[] o = centre(s);
        if (o == null) {
            return false;
        }
        int x0 = o[0], g = o[1], z0 = o[2];
        RandomSource r = s.r;
        if (!s.footing(x0, z0, g, 8)) {
            return false;
        }
        BlockState ground = c.b("ground");
        if (ground != null) {
            s.skin(x0, z0, 18, ground, ground, 2, c.rep());
        }
        BlockState wood = c.b("body");
        int h = 26 + r.nextInt(9);
        s.fill(s.spire(x0 + 0.5, g - 3, z0 + 0.5, 5.5, h, 3.8, 0, 0, 0.6, 1.0, 0.8), wood);
        LongOpenHashSet limbs = new LongOpenHashSet();
        for (int i = 0; i < 4; i++) {
            double ang = i * Math.PI / 2 + r.nextDouble() * 1.2;
            double hy = g + h * (0.6 + 0.35 * r.nextDouble());
            double ll = 6 + r.nextDouble() * 3;
            double[][] p = new double[12][];
            for (int j = 0; j < 12; j++) {
                double t = j / 11.0, d = 2.5 + t * ll;
                p[j] = new double[]{x0 + 0.5 + Math.cos(ang) * d, hy + t * ll * 0.5, z0 + 0.5 + Math.sin(ang) * d};
            }
            limbs.addAll(s.tube(p, 1.6, 1.0, 0.5, 0.5));
        }
        s.fill(limbs, wood);
        LongOpenHashSet roots = new LongOpenHashSet();
        double a0 = r.nextDouble() * TAU;
        for (int i = 0; i < 7; i++) {
            double ang = a0 + i * TAU / 7 + (r.nextDouble() - 0.5) * 0.4;
            double reach = Math.min(21, clamp(size, 13, 18) + 1.5 * (i % 3));
            List<double[]> p = new ArrayList<>();
            int n = (int) (reach * 2);
            double[] last = null;
            for (int j = 0; j <= n; j++) {
                double t = j / (double) n, d = 3 + t * (reach - 3);
                double y = g - 1 + 12 * Math.pow(1 - t, 1.4) + 8 * Math.sin(Math.PI * t) * (1 - t);
                last = new double[]{x0 + 0.5 + Math.cos(ang) * d, y, z0 + 0.5 + Math.sin(ang) * d};
                p.add(last);
            }
            for (int d = 1; d <= 4; d++) {
                p.add(new double[]{last[0], last[1] - d, last[2]});
            }
            roots.addAll(s.tube(arr(p), 2.6, 0.9, 0.5, 0.4));
        }
        s.fill(roots, wood);
        s.commit();
        LongArrayList under = under(limbs, roots);
        strands(s, c.b("strand"), Sculpt.undersides(limbs), 0.25F, 3, 14);
        s.hangUnder(under, c.hanging(), c.hangChance(), 3);
        s.plants(c.plants(), c.plantChance(), x0, z0, 21, g + 4, 14);
        return true;
    }
}
