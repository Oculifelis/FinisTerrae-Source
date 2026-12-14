package dev.finisterrae.phasee;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** Shard Lens: held in either hand or worn, it shows open rifts in range through walls (see {@link Lenses}). */
public class ShardLensItem extends Item {
    public ShardLensItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
        Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("item.finisterrae.shard_lens.desc", (int) Lenses.range()).withStyle(ChatFormatting.GRAY));
    }
}
