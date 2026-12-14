package dev.finisterrae.client;

import com.mojang.serialization.MapCodec;
import dev.finisterrae.edge.VoidBobber;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Item model condition finisterrae:void_rod_cast: true while the holder has a void bobber out. */
public record VoidRodCast() implements ConditionalItemModelProperty {
    public static final MapCodec<VoidRodCast> MAP_CODEC = MapCodec.unit(new VoidRodCast());

    @Override
    public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext ctx) {
        return owner instanceof Player p && VoidBobber.of(p) != null
            && p.getItemHeldByArm(VoidBobberRenderer.holdingArm(p)) == stack;
    }

    @Override
    public MapCodec<VoidRodCast> type() {
        return MAP_CODEC;
    }
}
