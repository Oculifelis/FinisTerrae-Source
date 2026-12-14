package dev.finisterrae.phased;

import net.minecraft.util.Prediction;
import dev.finisterrae.sound.FTSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * The lighthouse wick. Lighthouse fuel (item tag finisterrae:lighthouse_fuel, void oil by default) used on it adds burn
 * time; while it burns it lights the lenses around it, shows a beam and keeps hostile mobs from spawning nearby.
 */
public class LighthouseWickBlock extends Block implements EntityBlock {
    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    public LighthouseWickBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(LIT);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WickBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != FTPhaseD.WICK_ENTITY.get()) {
            return null;
        }
        return (l, p, s, be) -> WickBlockEntity.serverTick((ServerLevel) l, p, s, (WickBlockEntity) be);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(LIT)) {
            ItemStack charged = Lighthouses.charge(stack);
            if (!charged.isEmpty()) {
                if (level instanceof ServerLevel sl) {
                    stack.consume(1, player);
                    if (!player.getInventory().add(charged)) {
                        player.drop(charged, false, Prediction.SERVER_ONLY);
                    }
                    sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.25, 0.3, 0.25, 0.02);
                    level.playSound(null, pos, FTSounds.ev("block.lighthouse_wick.resonate"), SoundSource.BLOCKS, 0.8F, 1.0F);
                }
                return InteractionResult.SUCCESS;
            }
        }
        if (!Lighthouses.isFuel(stack)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (level instanceof ServerLevel sl && level.getBlockEntity(pos) instanceof WickBlockEntity wick) {
            if (!wick.addFuel(sl, Lighthouses.burnTicks(stack))) {
                return InteractionResult.FAIL;
            }
            ItemStackTemplate rest = stack.getItem().getCraftingRemainder(stack);
            if (rest != null) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, rest.create()));
            } else {
                stack.consume(1, player);
            }
            sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 8, 0.2, 0.2, 0.2, 0.01);
            level.playSound(null, pos, FTSounds.ev("block.lighthouse_wick.ignite"), SoundSource.BLOCKS, 0.6F, 1.0F);
        }
        return InteractionResult.SUCCESS;
    }

    /** A lit wick taken away puts out the lenses it lit, unless another lit wick still reaches them. */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        if (state.getValue(LIT)) {
            Lighthouses.track(level, pos, false);
            WickBlockEntity.darkenOrphanLenses(level, pos);
        }
    }
}
