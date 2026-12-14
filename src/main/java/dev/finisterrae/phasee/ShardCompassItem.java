package dev.finisterrae.phasee;



import java.util.function.Consumer;import java.util.List;import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

/** Shard Compass: points at the nearest open rift in the dimension, else the last rift its holder saw closed (see {@link Compasses}). */
public class ShardCompassItem extends Item {
    public ShardCompassItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, net.minecraft.world.level.Level rawLevel, Entity entity, int slot, boolean selected) {
        if (rawLevel instanceof ServerLevel level && entity instanceof Player p && level.getGameTime() % Compasses.refreshTicks() == 0) {
            Compasses.point(stack, Compasses.target(level, p));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level, List<Component> builderList, TooltipFlag flag) {
        Consumer<Component> builder = builderList::add;
        builder.accept(Component.translatable("item.finisterrae.shard_compass.desc").withStyle(ChatFormatting.GRAY));
    }
}
