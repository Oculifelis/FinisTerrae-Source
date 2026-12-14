package dev.finisterrae.compat;

import com.fundamentum.slots.Slots;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

/**
 * Accessory slot helpers backed directly by Fundamentum's {@link Slots} (which requires Curios).
 */
public final class Curios {
    private Curios() {}

    public static boolean loaded() {
        return true;
    }

    /** The first item worn in any Curios slot that {@code test} accepts, or empty. Read only. */
    public static ItemStack find(LivingEntity entity, Predicate<ItemStack> test) {
        return Slots.firstMatching(entity, test).map(Slots.Worn::stack).orElse(ItemStack.EMPTY);
    }

    /** Applies {@code change} to the first worn item {@code test} accepts and stores it back; false when none matched. */
    public static boolean editFirst(LivingEntity entity, Predicate<ItemStack> test, Consumer<ItemStack> change) {
        Optional<Slots.Worn> found = Slots.firstMatching(entity, test);
        if (found.isEmpty()) {
            return false;
        }
        Slots.Worn w = found.get();
        ItemStack copy = w.stack().copy();
        change.accept(copy);
        return Slots.set(entity, w.slot(), w.index(), copy);
    }

    /** Applies {@code change} to every worn item {@code test} accepts and stores each back; returns how many. */
    public static int editAll(LivingEntity entity, Predicate<ItemStack> test, Consumer<ItemStack> change) {
        int changed = 0;
        for (String slot : new String[] {Slots.WINGS, Slots.MOUNT, Slots.HOOK, Slots.SUMMON, Slots.QUIVER,
            "belt", "head", "back", "charm", "ring", "necklace", "hands"}) {
            int n = Slots.size(entity, slot);
            for (int i = 0; i < n; i++) {
                ItemStack cur = Slots.get(entity, slot, i);
                if (!cur.isEmpty() && test.test(cur)) {
                    ItemStack copy = cur.copy();
                    change.accept(copy);
                    if (Slots.set(entity, slot, i, copy)) {
                        changed++;
                    }
                }
            }
        }
        return changed;
    }
}
