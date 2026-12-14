package dev.finisterrae.phasef.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasef.landmark.FTLandmarks;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CliffLichenModel extends BakedModelWrapper<BakedModel> {
    static final int JOIN_PERCENT = 55;
    /** Bridge pieces sit this far in front of the face texture so the two never fight for depth. */
    private static final float LIFT = 0.002F;
    /** Vertex layout of block quads: 8 ints a vertex, position at 0..2, uv at 4..5. */
    private static final int STRIDE = 8;
    private static final ModelProperty<BlockPos> POS = new ModelProperty<>();
    /** Bit side * 6 + toward is set when the face on side joins the lichen face next to it in direction toward. */
    private static final ModelProperty<Long> JOINS = new ModelProperty<>();

    private final TextureAtlasSprite[] faces;
    /** [palette][0 stacked, 1 side by side][shape][0 upper or left half, 1 lower or right half] */
    private final TextureAtlasSprite[][][][] bridges;
    private final Block block;

    private CliffLichenModel(BakedModel delegate, TextureAtlasSprite[] faces, TextureAtlasSprite[][][][] bridges, Block block) {
        super(delegate);
        this.faces = faces;
        this.bridges = bridges;
        this.block = block;
    }

    @SubscribeEvent
    public static void wrap(ModelEvent.ModifyBakingResult event) {
        // The block atlas is not uploaded while models bake here, so the sprites are looked up at first draw.
        TextureAtlasSprite[] faces = new TextureAtlasSprite[CliffLichenTables.VARIANTS];
        TextureAtlasSprite[][][][] bridges = new TextureAtlasSprite[CliffLichenTables.PALETTES][2][CliffLichenTables.SHAPES][2];
        Block block = FTLandmarks.CLIFF_LICHEN.get();
        Map<net.minecraft.resources.ResourceLocation, BakedModel> models = event.getModels();
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            ModelResourceLocation key = BlockModelShaper.stateToModelLocation(state);
            BakedModel model = models.get(key);
            if (model != null && !(model instanceof CliffLichenModel)) {
                models.put(key, new CliffLichenModel(model, faces, bridges, block));
            }
        }
    }

    private static synchronized void fill(TextureAtlasSprite[] faces, TextureAtlasSprite[][][][] bridges) {
        Function<net.minecraft.resources.ResourceLocation, TextureAtlasSprite> atlas =
            net.minecraft.client.Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        Function<String, TextureAtlasSprite> sprites = path -> atlas.apply(FinisTerrae.id(path));
        for (int p = 0; p < CliffLichenTables.PALETTES; p++) {
            for (int h = 0; h < 2; h++) {
                for (int s = 0; s < CliffLichenTables.SHAPES; s++) {
                    for (int half = 0; half < 2; half++) {
                        bridges[p][h][s][half] = sprites.apply("block/cliff_lichen_bridge_" + p + "_"
                            + (h == 1 ? "h" : "v") + s + "_" + (half == 0 ? "a" : "b"));
                    }
                }
            }
        }
        // faces[0] is the filled mark, so it goes last.
        for (int v = faces.length - 1; v >= 0; v--) {
            faces[v] = sprites.apply("block/cliff_lichen_" + v);
        }
    }


    static int mix(int x, int y, int z, int salt) {
        int h = x * 0x27D4EB2D ^ y * 0x165667B1 ^ z * 0x02F0D3D9 ^ salt * 0x9E3779B9;
        h ^= h >>> 16;
        h *= 0x85EBCA6B;
        h ^= h >>> 13;
        h *= 0xC2B2AE35;
        h ^= h >>> 16;
        return h;
    }

    static int variant(BlockPos pos, Direction side) {
        return Integer.remainderUnsigned(mix(pos.getX(), pos.getY(), pos.getZ(), side.get3DDataValue()), CliffLichenTables.VARIANTS);
    }

    /** Whether the faces at pos and pos + toward join. Both blocks hash the same edge: the one lower along the axis. */
    static boolean joins(BlockPos pos, Direction toward, Direction side) {
        BlockPos lo = toward.getAxisDirection() == Direction.AxisDirection.POSITIVE ? pos : pos.relative(toward);
        int salt = 64 + side.get3DDataValue() * 3 + toward.getAxis().ordinal();
        return Integer.remainderUnsigned(mix(lo.getX(), lo.getY(), lo.getZ(), salt), 100) < JOIN_PERCENT;
    }

    // ---------------- quads ----------------

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        long joins = 0L;
        for (Direction side : Direction.values()) {
            if (!MultifaceBlock.hasFace(state, side)) {
                continue;
            }
            for (Direction toward : Direction.values()) {
                if (toward.getAxis() == side.getAxis()) {
                    continue;
                }
                BlockState there = level.getBlockState(pos.relative(toward));
                if (there.is(this.block) && MultifaceBlock.hasFace(there, side) && joins(pos, toward, side)) {
                    joins |= 1L << (side.ordinal() * 6 + toward.ordinal());
                }
            }
        }
        return super.getModelData(level, pos, state, data).derive().with(POS, pos.immutable()).with(JOINS, joins).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType) {
        List<BakedQuad> quads = super.getQuads(state, side, rand, data, renderType);
        BlockPos pos = data.get(POS);
        Long joins = data.get(JOINS);
        if (this.faces[0] == null) {
            fill(this.faces, this.bridges);
        }
        return pos == null || joins == null ? quads : this.convert(quads, pos, joins);
    }

    private List<BakedQuad> convert(List<BakedQuad> quads, BlockPos pos, long joins) {
        if (quads.isEmpty()) {
            return quads;
        }
        List<BakedQuad> out = new ArrayList<>(quads.size() * 2);
        for (BakedQuad quad : quads) {
            Direction side = attachedSide(quad);
            int self = variant(pos, side);
            out.add(retexture(quad, this.faces[self], 0F));
            Direction plusU = gradient(quad, true);
            Direction plusV = gradient(quad, false);
            if (plusU == null || plusV == null) {
                continue;
            }
            for (Direction toward : Direction.values()) {
                if (toward.getAxis() == side.getAxis() || (joins & 1L << (side.ordinal() * 6 + toward.ordinal())) == 0L) {
                    continue;
                }
                BlockPos next = pos.relative(toward);
                int other = variant(next, side);
                int horizontal;
                int half;
                int first;
                int second;
                if (toward == plusV.getOpposite()) {        // neighbour above in the texture: this face is the lower half
                    horizontal = 0; half = 1; first = other; second = self;
                } else if (toward == plusV) {               // neighbour below
                    horizontal = 0; half = 0; first = self; second = other;
                } else if (toward == plusU.getOpposite()) { // neighbour to the left: this face is the right half
                    horizontal = 1; half = 1; first = other; second = self;
                } else if (toward == plusU) {               // neighbour to the right
                    horizontal = 1; half = 0; first = self; second = other;
                } else {
                    continue;
                }
                int shape = CliffLichenTables.shape(horizontal, first, second);
                int palette = first / CliffLichenTables.LAYOUTS;
                out.add(retexture(quad, this.bridges[palette][horizontal][shape][half], LIFT));
            }
        }
        return out;
    }

    private static Vector3f position(BakedQuad quad, int i) {
        int[] v = quad.getVertices();
        int o = i * STRIDE;
        return new Vector3f(Float.intBitsToFloat(v[o]), Float.intBitsToFloat(v[o + 1]), Float.intBitsToFloat(v[o + 2]));
    }

    private static float u(BakedQuad quad, int i) {
        return Float.intBitsToFloat(quad.getVertices()[i * STRIDE + 4]);
    }

    private static float v(BakedQuad quad, int i) {
        return Float.intBitsToFloat(quad.getVertices()[i * STRIDE + 5]);
    }

    /** The block side the lichen plane lies against, from where the plane sits along its normal. */
    private static Direction attachedSide(BakedQuad quad) {
        Direction.Axis axis = quad.getDirection().getAxis();
        float sum = 0F;
        for (int i = 0; i < 4; i++) {
            Vector3f p = position(quad, i);
            sum += (float) axis.choose(p.x(), p.y(), p.z());
        }
        return Direction.fromAxisAndDirection(axis, sum / 4F < 0.5F ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
    }

    /** The world direction in which the texture's u (or v) grows across this quad. */
    private static @Nullable Direction gradient(BakedQuad quad, boolean u) {
        Vector3f p0 = position(quad, 0);
        Vector3f d1 = position(quad, 1).sub(p0);
        Vector3f d2 = position(quad, 2).sub(p0);
        float u0 = u(quad, 0), v0 = v(quad, 0);
        float du1 = u(quad, 1) - u0, dv1 = v(quad, 1) - v0;
        float du2 = u(quad, 2) - u0, dv2 = v(quad, 2) - v0;
        float det = du1 * dv2 - du2 * dv1;
        if (Math.abs(det) < 1.0E-9F) {
            return null;
        }
        Vector3f g = u
            ? new Vector3f(d1).mul(dv2).sub(new Vector3f(d2).mul(dv1)).div(det)
            : new Vector3f(d2).mul(du1).sub(new Vector3f(d1).mul(du2)).div(det);
        return g.lengthSquared() < 1.0E-12F ? null : Direction.getNearest(g.x(), g.y(), g.z());
    }

    /** The same quad with its UVs moved onto another sprite, optionally lifted along its facing. */
    private static BakedQuad retexture(BakedQuad quad, TextureAtlasSprite sprite, float lift) {
        TextureAtlasSprite from = quad.getSprite();
        int[] v = quad.getVertices().clone();
        float nx = quad.getDirection().getStepX() * lift, ny = quad.getDirection().getStepY() * lift, nz = quad.getDirection().getStepZ() * lift;
        for (int i = 0; i < 4; i++) {
            int o = i * STRIDE;
            float fu = (Float.intBitsToFloat(v[o + 4]) - from.getU0()) / (from.getU1() - from.getU0());
            float fv = (Float.intBitsToFloat(v[o + 5]) - from.getV0()) / (from.getV1() - from.getV0());
            v[o + 4] = Float.floatToRawIntBits(sprite.getU(fu));
            v[o + 5] = Float.floatToRawIntBits(sprite.getV(fv));
            if (lift != 0F) {
                v[o] = Float.floatToRawIntBits(Float.intBitsToFloat(v[o]) + nx);
                v[o + 1] = Float.floatToRawIntBits(Float.intBitsToFloat(v[o + 1]) + ny);
                v[o + 2] = Float.floatToRawIntBits(Float.intBitsToFloat(v[o + 2]) + nz);
            }
        }
        return new BakedQuad(v, quad.getTintIndex(), quad.getDirection(), sprite, quad.isShade(), quad.hasAmbientOcclusion());
    }
}
