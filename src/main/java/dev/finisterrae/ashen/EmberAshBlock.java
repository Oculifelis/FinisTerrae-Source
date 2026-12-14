package dev.finisterrae.ashen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Ash with live coals in it. Glows, heats cauldrons above it, and sears bare feet unless sneaking or fire-immune. */
public class EmberAshBlock extends Block {
    public static final MapCodec<EmberAshBlock> CODEC = simpleCodec(EmberAshBlock::new);

    public EmberAshBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!entity.isSteppingCarefully() && entity instanceof LivingEntity living && !living.fireImmune()
            && level instanceof ServerLevel server) {
            living.hurtServer(server, level.damageSources().hotFloor(), 1.0F);
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(6) != 0 || !level.getBlockState(pos.above()).isAir()) {
            return;
        }
        double x = pos.getX() + 0.2 + random.nextDouble() * 0.6;
        double z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
        level.addParticle(ParticleTypes.SMALL_FLAME, x, pos.getY() + 1.02, z,
            (random.nextDouble() - 0.5) * 0.01, 0.015 + random.nextDouble() * 0.02, (random.nextDouble() - 0.5) * 0.01);
    }
}
