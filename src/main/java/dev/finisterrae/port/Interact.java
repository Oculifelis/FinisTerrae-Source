package dev.finisterrae.port;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;

/** Bridges between the newer single InteractionResult and this version's holder results. */
public final class Interact {
    private Interact() {}

    public static InteractionResultHolder<ItemStack> holder(InteractionResult r, ItemStack held) {
        return new InteractionResultHolder<>(r, held);
    }

    /** Block use with an item: this version has one use() result, so the newer result passes through unchanged. */
    public static InteractionResult itemOn(InteractionResult r) {
        return r;
    }
}
