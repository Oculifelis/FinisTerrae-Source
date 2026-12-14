package dev.finisterrae.dungeon;


import net.minecraft.world.ItemInteractionResult;import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** A seal socket by a seal door. Using a seal on it sets the seal in; it cannot be taken back out. */
public class SealSocketBlock extends Block implements EntityBlock {
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");

    public SealSocketBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(FILLED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FILLED);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SealSocketBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        return dev.finisterrae.port.Interact.itemOn(this.useItemOn26(stack, state, level, pos, player, hand, hit));
    }

    private InteractionResult useItemOn26(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SealSocketBlockEntity socket) || !socket.accepts(stack)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            socket.insert(server, stack.getItem());
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }
}
