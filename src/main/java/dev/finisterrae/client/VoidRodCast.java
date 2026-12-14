package dev.finisterrae.client;

import dev.finisterrae.edge.VoidBobber;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Item property finisterrae:void_rod_cast: 1 while the holder has a void bobber out. */
public final class VoidRodCast implements ClampedItemPropertyFunction {
    public static final VoidRodCast INSTANCE = new VoidRodCast();

    private VoidRodCast() {}

    public static boolean get(ItemStack stack, @Nullable LivingEntity owner) {
        return owner instanceof Player p && VoidBobber.of(p) != null
            && (VoidBobberRenderer.holdingArm(p) == p.getMainArm() ? p.getMainHandItem() : p.getOffhandItem()) == stack;
    }

    @Override
    public float unclampedCall(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed) {
        return get(stack, owner) ? 1F : 0F;
    }
}
