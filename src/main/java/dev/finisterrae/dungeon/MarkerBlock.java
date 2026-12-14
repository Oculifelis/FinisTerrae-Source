package dev.finisterrae.dungeon;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * A hidden block the Citadel templates place in a room: no look, no collision, cannot be broken. Its block entity
 * does the work once a second on the server (room groups, boss arenas).
 */
public class MarkerBlock extends Block implements EntityBlock {
    private final Supplier<? extends BlockEntityType<? extends TickingMarker>> type;

    public MarkerBlock(Properties props, Supplier<? extends BlockEntityType<? extends TickingMarker>> type) {
        super(props);
        this.type = type;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.empty();
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return this.type.get().create(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> t) {
        if (level.isClientSide() || t != this.type.get()) {
            return null;
        }
        return (l, p, s, be) -> {
            if (l.getGameTime() % 20L == Math.floorMod(p.asLong(), 20L)) {
                ((TickingMarker) be).secondTick((net.minecraft.server.level.ServerLevel) l);
            }
        };
    }

    /** A marker's block entity: runs once a second, spread over the ticks by position. */
    public interface TickingMarker {
        void secondTick(net.minecraft.server.level.ServerLevel level);
    }
}
