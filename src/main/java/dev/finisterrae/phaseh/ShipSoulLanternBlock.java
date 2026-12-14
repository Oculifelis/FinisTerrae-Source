package dev.finisterrae.phaseh;

import dev.finisterrae.sound.FTSounds;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * One of the ghost ship's soul lanterns. While any burns the crew keep rising; a player puts one out by using or hitting
 * it. It can't be broken and stays on the ship (the ship removes it when it leaves or sinks).
 */
public class ShipSoulLanternBlock extends LanternBlock {
    public static final MapCodec<ShipSoulLanternBlock> CODEC = simpleCodec(ShipSoulLanternBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public ShipSoulLanternBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(LIT, true));
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public MapCodec<LanternBlock> codec() {
        return (MapCodec) CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return true;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return snuff(state, level, pos) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
        snuff(state, level, pos);
    }

    /** Puts the lantern out. Returns false when it was already out. */
    public static boolean snuff(BlockState state, Level level, BlockPos pos) {
        if (!state.hasProperty(LIT) || !state.getValue(LIT)) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            server.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
            server.sendParticles(ParticleTypes.SOUL, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.2, 0.3, 0.2, 0.02);
            server.playSound(null, pos, FTSounds.ev("block.ship_soul_lantern.release"), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return true;
    }
}
