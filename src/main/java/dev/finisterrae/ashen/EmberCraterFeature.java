package dev.finisterrae.ashen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import dev.finisterrae.phasef.landmark.LandmarkFeature;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * One burn crater: a round bowl dug into the island top, its floor heaped with ember ash round a hot core, a raised rim of
 * charred rock flecked with embers, loose ash drifted against the rim, and scorch rays thrown out across the ground beyond.
 * Only blocks in the replace set are changed. Everything stays within 15 blocks of the origin. An optional avoid_structures
 * tag skips the crater wherever a structure in that tag touches the chunks it could reach.
 */
public class EmberCraterFeature extends Feature<EmberCraterFeature.Config> {
    public record Config(HolderSet<Block> replace, IntProvider radius, float depth, BlockState floor, BlockState rim,
                         BlockState scorch, BlockState ash, float emberChance, float rimHeight, int rayReach,
                         Optional<TagKey<Structure>> avoidStructures)
        implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
            RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("replace").forGetter(Config::replace),
            net.minecraft.util.valueproviders.IntProvider.codec(2, 8).fieldOf("radius").forGetter(Config::radius),
            Codec.floatRange(0.1F, 1F).fieldOf("depth").forGetter(Config::depth),
            BlockState.CODEC.fieldOf("floor").forGetter(Config::floor),
            BlockState.CODEC.fieldOf("rim").forGetter(Config::rim),
            BlockState.CODEC.fieldOf("scorch").forGetter(Config::scorch),
            BlockState.CODEC.fieldOf("ash").forGetter(Config::ash),
            Codec.floatRange(0F, 1F).fieldOf("ember_chance").forGetter(Config::emberChance),
            Codec.floatRange(0F, 3F).fieldOf("rim_height").forGetter(Config::rimHeight),
            Codec.intRange(0, 5).fieldOf("ray_reach").forGetter(Config::rayReach),
            TagKey.hashedCodec(Registries.STRUCTURE).optionalFieldOf("avoid_structures").forGetter(Config::avoidStructures)
        ).apply(i, Config::new));
    }

    public EmberCraterFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> ctx) {
        WorldGenLevel level = ctx.level();
        Config c = ctx.config();
        RandomSource rand = ctx.random();
        BlockPos o = ctx.origin();
        int ground = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, o.getX(), o.getZ()) - 1;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        if (ground <= level.getMinBuildHeight() + 8 || !level.getBlockState(p.set(o.getX(), ground, o.getZ())).is(c.replace())) {
            return false;
        }
        if (c.avoidStructures().isPresent() && LandmarkFeature.nearStructure(level, o, c.avoidStructures().get())) {
            return false;
        }
        int r = c.radius().sample(rand);
        // ragged outline: radius scale per 16 headings, and ray strength per 12 headings
        float[] edge = new float[16];
        for (int k = 0; k < 16; k++) {
            edge[k] = 0.88F + rand.nextFloat() * 0.22F;
        }
        float[] ray = new float[12];
        for (int k = 0; k < 12; k++) {
            ray[k] = rand.nextFloat() < 0.5F ? 0.55F + rand.nextFloat() * 0.45F : rand.nextFloat() * 0.2F;
        }
        // smooth patches instead of per-block dice, so embers, ash and scorch lie in clumps
        SimplexNoise n = new SimplexNoise(new LegacyRandomSource(rand.nextLong()));
        float bowl = r * c.depth();
        float rimOut = 1.45F;
        int reach = Math.min(15, Mth.ceil(r * rimOut) + c.rayReach() + 1);
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double ang = Math.atan2(dz, dx);
                float e = lerpRing(edge, ang);
                float d = (float) Math.sqrt(dx * dx + dz * dz) / (r * e);
                int x = o.getX() + dx, z = o.getZ() + dz;
                int g = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                if (g <= level.getMinBuildHeight() || Math.abs(g - ground) > 4 + r / 2) {
                    continue;
                }
                if (!level.getBlockState(p.set(x, g, z)).is(c.replace())) {
                    continue;
                }
                double blot = n.getValue(dx * 0.32, dz * 0.32);
                double fine = n.getValue(dx * 0.9 + 40, dz * 0.9 - 40);
                if (d < 1F) {
                    int bottom = Math.min(g, ground - Math.round(bowl * (1 - d * d)));
                    for (int y = g; y > bottom; y--) {
                        if (level.getBlockState(p.set(x, y, z)).is(c.replace())) {
                            level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                    if (!level.getBlockState(p.set(x, bottom, z)).is(c.replace())) {
                        continue;
                    }
                    // hot core heaped with ember ash, cooling outwards into charred rock with ember seams
                    float heat = 1 - d + (float) blot * 0.25F;
                    boolean hot = heat > 0.42F || (heat > 0.2F && fine > 0.55 - c.emberChance());
                    level.setBlock(p, hot ? c.floor() : c.rim(), 2);
                    for (int k = 1; k <= 2; k++) {
                        if (level.getBlockState(p.set(x, bottom - k, z)).is(c.replace())) {
                            level.setBlock(p, hot && k == 1 ? c.floor() : c.rim(), 2);
                        }
                    }
                    if (!hot && d > 0.8F && blot > 0.35 && level.getBlockState(p.set(x, bottom + 1, z)).isAir()) {
                        setAsh(level, p, c.ash(), 1 + (blot > 0.6 ? 1 : 0));
                    }
                } else if (d < rimOut) {
                    float t = 1 - (d - 1) / (rimOut - 1);
                    int lift = Math.round(c.rimHeight() * t * t * (0.8F + 0.4F * (float) (blot * 0.5 + 0.5)));
                    level.setBlock(p.set(x, g, z), c.rim(), 2);
                    if (level.getBlockState(p.set(x, g - 1, z)).is(c.replace())) {
                        level.setBlock(p, c.rim(), 2);
                    }
                    int y = g;
                    for (int k = 1; k <= lift; k++) {
                        if (!level.getBlockState(p.set(x, g + k, z)).isAir()) {
                            break;
                        }
                        level.setBlock(p, c.rim(), 2);
                        y = g + k;
                    }
                    if (fine > 0.75 - c.emberChance() * 0.5) {
                        level.setBlock(p.set(x, y, z), c.floor(), 2);
                    } else if (blot < -0.45 && level.getBlockState(p.set(x, y + 1, z)).isAir()) {
                        setAsh(level, p, c.ash(), 1);
                    }
                } else {
                    float out = (d - rimOut) * r * e;
                    float strength = lerpRing(ray, ang);
                    float reachHere = c.rayReach() * strength + 1.5F;
                    float f = 1 - out / reachHere + (float) blot * 0.3F;
                    if (f > 0.5F) {
                        level.setBlock(p.set(x, g, z), c.rim(), 2);
                    } else if (f > 0.15F) {
                        level.setBlock(p.set(x, g, z), c.scorch(), 2);
                    }
                }
            }
        }
        return true;
    }

    private static void setAsh(WorldGenLevel level, BlockPos pos, BlockState ash, int layers) {
        BlockState s = ash.hasProperty(SnowLayerBlock.LAYERS) ? ash.setValue(SnowLayerBlock.LAYERS, layers) : ash;
        level.setBlock(pos, s, 2);
    }

    private static float lerpRing(float[] ring, double ang) {
        double t = (ang / (Math.PI * 2) + 1) % 1 * ring.length;
        int a = (int) t;
        float f = (float) (t - a);
        return ring[a % ring.length] * (1 - f) + ring[(a + 1) % ring.length] * f;
    }
}
