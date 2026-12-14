package dev.finisterrae.phasee;



import java.util.List;import net.minecraft.world.InteractionResultHolder;import dev.finisterrae.registry.FTComponents;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Rift Anchor: works from anywhere in the inventory. On a void fall it lifts the carrier, then flings them back to the last
 * block they stood on (see {@link Anchors}). Charges sit in the finisterrae:anchor_charges component; a stack without it is
 * full. Used on or near a lit lighthouse wick, it refills.
 */
public class RiftAnchorItem extends Item {
    public RiftAnchorItem(Item.Properties properties) {
        super(properties);
    }

    public static int charges(ItemStack stack) {
        return Mth.clamp(FTComponents.ANCHOR_CHARGES.getOrDefault(stack, Anchors.maxCharges()), 0, Anchors.maxCharges());
    }

    public static void setCharges(ItemStack stack, int n) {
        FTComponents.ANCHOR_CHARGES.set(stack, Mth.clamp(n, 0, Anchors.maxCharges()));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return dev.finisterrae.port.Interact.holder(this.use26(level, player, hand), player.getItemInHand(hand));
    }

    private InteractionResult use26(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
            if (Anchors.recharge(sl, sp, true) == 0) {
                sp.displayClientMessage(Component.translatable("message.finisterrae.rift_anchor.no_light"), true);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        return player == null ? InteractionResult.PASS : this.use(context.getLevel(), player, context.getHand()).getResult();
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return charges(stack) < Anchors.maxCharges();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * charges(stack) / Math.max(1, Anchors.maxCharges()));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x26E7DB;
    }

    @Override
    public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level, List<Component> builderList, TooltipFlag flag) {
        Consumer<Component> builder = builderList::add;
        builder.accept(Component.translatable("item.finisterrae.rift_anchor.desc").withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("tooltip.finisterrae.rift_anchor.charges", charges(stack), Anchors.maxCharges())
            .withStyle(ChatFormatting.DARK_AQUA));
        builder.accept(Component.translatable("tooltip.finisterrae.carried").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
