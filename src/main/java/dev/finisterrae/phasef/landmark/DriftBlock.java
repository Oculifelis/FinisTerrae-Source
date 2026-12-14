package dev.finisterrae.phasef.landmark;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * A stone whose tint drifts across a surface: each block picks one of its shades from smooth position noise, so a wall
 * of it shows slow bands and patches instead of one repeated texture. Placing it by hand picks the shade of that spot
 * too. With strata set, the shade instead steps with height in thin wavy layers (strata stone).
 */
public class DriftBlock extends Block {
    public static final IntegerProperty SHADE = IntegerProperty.create("shade", 0, 7);
    private static final SimplexNoise NOISE = new SimplexNoise(new LegacyRandomSource(0x5EEDD41F7L));

    private final int bands;
    private final double scale;
    private final double rise;
    private final boolean strata;
    private final MapCodec<DriftBlock> codec;

    /**
     * @param bands  shades in use (1 to 8)
     * @param scale  noise size in blocks: larger gives broader patches
     * @param rise   how fast the shade climbs with height (0 for none)
     * @param strata shade by height layers instead of patches
     */
    public DriftBlock(BlockBehaviour.Properties properties, int bands, double scale, double rise, boolean strata) {
        super(properties);
        this.bands = Math.max(1, Math.min(8, bands));
        this.scale = Math.max(1.0, scale);
        this.rise = rise;
        this.strata = strata;
        this.codec = simpleCodec(p -> new DriftBlock(p, bands, scale, rise, strata));
        registerDefaultState(stateDefinition.any().setValue(SHADE, 0));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SHADE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return at(ctx.getClickedPos().getX(), ctx.getClickedPos().getY(), ctx.getClickedPos().getZ());
    }

    public int bands() {
        return bands;
    }

    /** The shade this block takes at a position. */
    public int shadeAt(int x, int y, int z) {
        if (bands == 1) {
            return 0;
        }
        if (strata) {
            double f = NOISE.getValue(x / 14.0, y / 14.0, z / 14.0) * 0.4;
            return Math.floorMod((int) Math.floor((y + f * 6.0 + Math.sin(x / 13.0) * 1.5) / 3.0), bands);
        }
        double n = NOISE.getValue(x / scale, y / scale, z / scale);
        double t = n * 0.75 + 0.5 + y * rise * 0.5;
        // fold into 0..1 so a rising shade sweeps back down instead of jumping
        double f = t - 2.0 * Math.floor(t / 2.0);
        f = f > 1.0 ? 2.0 - f : f;
        return Math.min(bands - 1, Math.max(0, (int) (f * bands)));
    }

    public BlockState at(int x, int y, int z) {
        return defaultBlockState().setValue(SHADE, shadeAt(x, y, z));
    }

    /**
     * The state to place at a position: drift blocks left at shade 0 take the shade of that spot, while a shade set on
     * purpose (1 to 7, from a feature's JSON) is kept. Other blocks pass through.
     */
    public static BlockState shade(BlockState s, int x, int y, int z) {
        if (s.getBlock() instanceof DriftBlock d && s.getValue(SHADE) == 0) {
            return d.at(x, y, z);
        }
        return s;
    }
}
