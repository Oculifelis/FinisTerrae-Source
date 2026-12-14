package dev.finisterrae.phasee;



import java.util.function.Consumer;import java.util.List;import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Rift Tether: a grappling hook for Fundamentum's hook slot. Everything it does is Fundamentum's hook system; its numbers
 * and look are data in data/finisterrae/fundamentum/hooks/rift_tether.json, and Fundamentum adds the stat lines.
 */
public class RiftTetherItem extends Item {
    public RiftTetherItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level, List<Component> builderList, TooltipFlag flag) {
        Consumer<Component> builder = builderList::add;
        builder.accept(Component.translatable("item.finisterrae.rift_tether.desc").withStyle(ChatFormatting.GRAY));
    }
}
