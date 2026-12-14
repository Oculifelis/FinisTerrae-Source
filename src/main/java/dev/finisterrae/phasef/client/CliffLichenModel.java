package dev.finisterrae.phasef.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasef.landmark.FTLandmarks;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT)
public final class CliffLichenModel extends DelegateBlockStateModel {
    static final int JOIN_PERCENT = 55;
    /** Bridge pieces sit this far in front of the face texture so the two never fight for depth. */
    private static final float LIFT = 0.002F;

    private final TextureAtlasSprite[] faces;
    /** [palette][0 stacked, 1 side by side][shape][0 upper or left half, 1 lower or right half] */
    private final TextureAtlasSprite[][][][] bridges;
    private final Block block;

    private CliffLichenModel(BlockStateModel delegate, TextureAtlasSprite[] faces, TextureAtlasSprite[][][][] bridges, Block block) {
        super(delegate);
        this.faces = faces;
        this.bridges = bridges;
        this.block = block;
    }

    @SubscribeEvent
    public static void wrap(ModelEvent.ModifyBakingResult event) {
        Function<Identifier, TextureAtlasSprite> sprites = event.getBlockAtlasPreparations()::getSprite;
        TextureAtlasSprite[] faces = new TextureAtlasSprite[CliffLichenTables.VARIANTS];
        for (int v = 0; v < faces.length; v++) {
            faces[v] = sprites.apply(FinisTerrae.id("block/cliff_lichen_" + v));
        }
        TextureAtlasSprite[][][][] bridges = new TextureAtlasSprite[CliffLichenTables.PALETTES][2][CliffLichenTables.SHAPES][2];
        for (int p = 0; p < CliffLichenTables.PALETTES; p++) {
            for (int h = 0; h < 2; h++) {
                for (int s = 0; s < CliffLichenTables.SHAPES; s++) {
                    for (int half = 0; half < 2; half++) {
                        bridges[p][h][s][half] = sprites.apply(FinisTerrae.id("block/cliff_lichen_bridge_" + p + "_"
                            + (h == 1 ? "h" : "v") + s + "_" + (half == 0 ? "a" : "b")));
                    }
                }
            }
        }
        Block block = FTLandmarks.CLIFF_LICHEN.get();
        Map<BlockState, BlockStateModel> models = event.getBakingResult().blockStateModels();
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            BlockStateModel model = models.get(state);
            if (model != null) {
                models.put(state, new CliffLichenModel(model, faces, bridges, block));
            }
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

    // ---------------- parts ----------------

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
        List<BlockStateModelPart> base = new ArrayList<>();
        this.delegate.collectParts(level, pos, state, random, base);
        for (BlockStateModelPart part : base) {
            parts.add(new Part(part, level, pos));
        }
    }

    private final class Part implements BlockStateModelPart {
        private final BlockStateModelPart base;
        private final Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);
        private final List<BakedQuad> unculled;

        Part(BlockStateModelPart base, BlockAndTintGetter level, BlockPos pos) {
            this.base = base;
            this.unculled = convert(base.getQuads(null), level, pos);
            for (Direction d : Direction.values()) {
                this.culled.put(d, convert(base.getQuads(d), level, pos));
            }
        }

        @Override
        public List<BakedQuad> getQuads(Direction direction) {
            return direction == null ? this.unculled : this.culled.get(direction);
        }

        @Override
        @Deprecated
        public boolean useAmbientOcclusion() {
            return this.base.useAmbientOcclusion();
        }

        @Override
        public TriState ambientOcclusion() {
            return this.base.ambientOcclusion();
        }

        @Override
        public Material.Baked particleMaterial() {
            return this.base.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return this.base.materialFlags();
        }
    }

    private List<BakedQuad> convert(List<BakedQuad> quads, BlockAndTintGetter level, BlockPos pos) {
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
                if (toward.getAxis() == side.getAxis()) {
                    continue;
                }
                BlockPos next = pos.relative(toward);
                BlockState there = level.getBlockState(next);
                if (!there.is(this.block) || !MultifaceBlock.hasFace(there, side) || !joins(pos, toward, side)) {
                    continue;
                }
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

    /** The block side the lichen plane lies against, from where the plane sits along its normal. */
    private static Direction attachedSide(BakedQuad quad) {
        Direction.Axis axis = quad.direction().getAxis();
        float sum = 0F;
        for (int i = 0; i < 4; i++) {
            sum += (float) axis.choose(quad.position(i).x(), quad.position(i).y(), quad.position(i).z());
        }
        return Direction.fromAxisAndDirection(axis, sum / 4F < 0.5F ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
    }

    /** The world direction in which the texture's u (or v) grows across this quad. */
    private static Direction gradient(BakedQuad quad, boolean u) {
        Vector3fc p0 = quad.position(0);
        Vector3f d1 = new Vector3f(quad.position(1)).sub(p0);
        Vector3f d2 = new Vector3f(quad.position(2)).sub(p0);
        float u0 = UVPair.unpackU(quad.packedUV(0)), v0 = UVPair.unpackV(quad.packedUV(0));
        float du1 = UVPair.unpackU(quad.packedUV(1)) - u0, dv1 = UVPair.unpackV(quad.packedUV(1)) - v0;
        float du2 = UVPair.unpackU(quad.packedUV(2)) - u0, dv2 = UVPair.unpackV(quad.packedUV(2)) - v0;
        float det = du1 * dv2 - du2 * dv1;
        if (Math.abs(det) < 1.0E-9F) {
            return null;
        }
        Vector3f g = u
            ? new Vector3f(d1).mul(dv2).sub(new Vector3f(d2).mul(dv1)).div(det)
            : new Vector3f(d2).mul(du1).sub(new Vector3f(d1).mul(du2)).div(det);
        return g.lengthSquared() < 1.0E-12F ? null : Direction.getApproximateNearest(g.x(), g.y(), g.z());
    }

    /** The same quad with its UVs moved onto another sprite, optionally lifted along its facing. */
    private static BakedQuad retexture(BakedQuad quad, TextureAtlasSprite sprite, float lift) {
        BakedQuad.MaterialInfo info = quad.materialInfo();
        TextureAtlasSprite from = info.sprite();
        long[] uv = new long[4];
        Vector3fc[] pos = new Vector3fc[4];
        Vector3f n = new Vector3f(quad.direction().getStepX(), quad.direction().getStepY(), quad.direction().getStepZ()).mul(lift);
        for (int i = 0; i < 4; i++) {
            long packed = quad.packedUV(i);
            float fu = (UVPair.unpackU(packed) - from.getU0()) / (from.getU1() - from.getU0());
            float fv = (UVPair.unpackV(packed) - from.getV0()) / (from.getV1() - from.getV0());
            uv[i] = UVPair.pack(sprite.getU(fu), sprite.getV(fv));
            pos[i] = lift == 0F ? quad.position(i) : new Vector3f(quad.position(i)).add(n);
        }
        BakedQuad.MaterialInfo moved = new BakedQuad.MaterialInfo(sprite, info.layer(), info.itemRenderType(), info.itemGlintRenderType(),
            info.itemGlintSpecialRenderType(), info.tintIndex(), info.shadeDirectionOverride(), info.lightEmission(), info.ambientOcclusion());
        return new BakedQuad(pos[0], pos[1], pos[2], pos[3], uv[0], uv[1], uv[2], uv[3], quad.direction(), moved,
            quad.bakedNormals(), quad.bakedColors());
    }
}
