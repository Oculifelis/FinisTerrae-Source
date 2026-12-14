package dev.finisterrae.port.client;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class ItemModelResolver {
    public void updateForNonLiving(ItemStackRenderState out, ItemStack stack, ItemDisplayContext ctx, Entity owner) {
        out.stack = stack;
        out.context = ctx;
        out.level = owner.level();
        out.seed = owner.getId();
    }

    public void updateForLiving(ItemStackRenderState out, ItemStack stack, ItemDisplayContext ctx, LivingEntity owner) {
        this.updateForNonLiving(out, stack, ctx, owner);
    }
}
