package dev.finisterrae.port;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.Level;

/** Small stand-ins for newer-version helpers. */
public final class Port {
    private Port() {}

    /** Day time of the overworld clock; the End has no clock of its own here. */
    public static long overworldTime(Level level) {
        if (level instanceof ServerLevel sl) {
            return sl.getServer().overworld().getDayTime();
        }
        return level.getDayTime();
    }

    /** Every stack in the inventory: main, armor and off hand, as newer inventories iterate. */
    public static List<ItemStack> stacks(Inventory inv) {
        List<ItemStack> out = new ArrayList<>(inv.getContainerSize());
        for (int i = 0; i < inv.getContainerSize(); i++) {
            out.add(inv.getItem(i));
        }
        return out;
    }

    /** Sets a boolean property by name when the state has it. */
    public static BlockState trySet(BlockState state, String name, boolean value) {
        for (Property<?> p : state.getProperties()) {
            if (p instanceof BooleanProperty b && p.getName().equals(name)) {
                return state.setValue(b, value);
            }
        }
        return state;
    }

    /** Hanging filament bottom: pale hanging moss is not in this version, so cave vines stand in (a non-growing head). */
    public static BlockState hangTip(BlockState filament) {
        if (filament.is(net.minecraft.world.level.block.Blocks.CAVE_VINES_PLANT)) {
            return net.minecraft.world.level.block.Blocks.CAVE_VINES.defaultBlockState()
                .setValue(net.minecraft.world.level.block.GrowingPlantHeadBlock.AGE, 25);
        }
        return trySet(filament, "tip", true);
    }

    /** True for the hanging filament blocks used in place of pale hanging moss. */
    public static boolean isHangingMoss(BlockState s) {
        return s.is(net.minecraft.world.level.block.Blocks.CAVE_VINES_PLANT) || s.is(net.minecraft.world.level.block.Blocks.CAVE_VINES);
    }

    public static BoundingBox encapsulating(BoundingBox a, BoundingBox b) {
        return new BoundingBox(Math.min(a.minX(), b.minX()), Math.min(a.minY(), b.minY()), Math.min(a.minZ(), b.minZ()),
            Math.max(a.maxX(), b.maxX()), Math.max(a.maxY(), b.maxY()), Math.max(a.maxZ(), b.maxZ()));
    }
}
