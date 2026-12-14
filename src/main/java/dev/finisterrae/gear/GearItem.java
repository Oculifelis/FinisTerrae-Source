package dev.finisterrae.gear;



import java.util.function.Consumer;import java.util.List;import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * A boss bag gear piece. Its tooltip shows the line from lang key &lt;item&gt;.desc, and carried pieces (charms, ring,
 * belt) add a line saying they work from anywhere in the inventory.
 */
public class GearItem extends dev.finisterrae.port.PortItem {
    private final boolean carried;

    public GearItem(Item.Properties properties, boolean carried) {
        super(properties);
        this.carried = carried;
    }

    public GearItem(Item.Properties properties) {
        this(properties, false);
    }

    @Override
    public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level, List<Component> builderList, TooltipFlag flag) {
        Consumer<Component> builder = builderList::add;
        builder.accept(Component.translatable(this.getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
        if (this.carried) {
            builder.accept(Component.translatable("tooltip.finisterrae.carried").withStyle(ChatFormatting.DARK_PURPLE));
        }
    }
}
