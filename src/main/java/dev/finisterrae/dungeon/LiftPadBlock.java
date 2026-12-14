package dev.finisterrae.dungeon;

import dev.finisterrae.sound.FTSounds;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Nullable;

/**
 * The shortcut lift in the golem vault floor. It sleeps until the golem dies; after that a player stepping on it is
 * carried up to the deck (the landing spot is stored in its block entity as an offset).
 */
public class LiftPadBlock extends Block implements EntityBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    private static final String COOLDOWN = "finisterrae:lift_cooldown";

    public LiftPadBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(ACTIVE);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LiftPadBlockEntity(pos, state);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (state.getValue(ACTIVE) && entity instanceof ServerPlayer player && level instanceof ServerLevel server
            && level.getBlockEntity(pos) instanceof LiftPadBlockEntity pad) {
            lift(server, pos, pad, player);
        }
        super.stepOn(level, pos, state, entity);
    }

    /** Carries the player to the pad's landing spot, at most once every three seconds. */
    public static boolean lift(ServerLevel server, BlockPos pos, LiftPadBlockEntity pad, ServerPlayer player) {
        long now = server.getGameTime();
        if (now - dev.finisterrae.port.Nbt.longOr(player.getPersistentData(), COOLDOWN, -100L) < 60L) {
            return false;
        }
        player.getPersistentData().putLong(COOLDOWN, now);
        BlockPos to = pos.offset(pad.target);
        server.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 30,
            0.4, 0.6, 0.4, 0.05);
        player.teleportTo(server, to.getX() + 0.5, to.getY() + 1.0, to.getZ() + 0.5, Set.of(), player.getYRot(),
            player.getXRot());
        server.playSound(null, to, FTSounds.ev("block.lift_pad.use"), SoundSource.BLOCKS, 1.0F, 1.0F);
        return true;
    }

    /** Wakes every lift pad within {@code radius} of {@code center}. Returns how many pads were found. */
    public static int activateAround(ServerLevel level, BlockPos center, int radius) {
        int n = 0;
        for (BlockEntity be : DungeonBlocks.blockEntitiesAround(level, center, radius)) {
            if (be instanceof LiftPadBlockEntity pad) {
                BlockState s = pad.getBlockState();
                if (s.hasProperty(ACTIVE) && !s.getValue(ACTIVE)) {
                    level.setBlock(pad.getBlockPos(), s.setValue(ACTIVE, true), 3);
                }
                n++;
            }
        }
        return n;
    }
}
