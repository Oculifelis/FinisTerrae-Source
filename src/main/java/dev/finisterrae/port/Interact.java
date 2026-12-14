package dev.finisterrae.port;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;

/** Bridges between the newer single InteractionResult and the 1.21.1 holder and item-on-block results. */
public final class Interact {
    private Interact() {}

    public static InteractionResultHolder<ItemStack> holder(InteractionResult r, ItemStack held) {
        return new InteractionResultHolder<>(r, held);
    }

    public static ItemInteractionResult itemOn(InteractionResult r) {
        return switch (r) {
            case SUCCESS, SUCCESS_NO_ITEM_USED -> ItemInteractionResult.SUCCESS;
            case CONSUME -> ItemInteractionResult.CONSUME;
            case CONSUME_PARTIAL -> ItemInteractionResult.CONSUME_PARTIAL;
            case FAIL -> ItemInteractionResult.FAIL;
            case PASS -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        };
    }
}
