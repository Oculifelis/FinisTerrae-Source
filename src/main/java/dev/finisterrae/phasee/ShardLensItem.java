package dev.finisterrae.phasee;



import java.util.function.Consumer;import java.util.List;import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Shard Lens: held in either hand or worn, it shows open rifts in range through walls (see {@link Lenses}). */
public class ShardLensItem extends Item {
    public ShardLensItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level, List<Component> builderList, TooltipFlag flag) {
        Consumer<Component> builder = builderList::add;
        builder.accept(Component.translatable("item.finisterrae.shard_lens.desc", (int) Lenses.range()).withStyle(ChatFormatting.GRAY));
    }
}
