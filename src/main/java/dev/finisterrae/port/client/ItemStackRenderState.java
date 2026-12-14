package dev.finisterrae.port.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** An item ready to draw: the stack, how it is shown, and the seed for its model. */
public class ItemStackRenderState {
    public ItemStack stack = ItemStack.EMPTY;
    public ItemDisplayContext context = ItemDisplayContext.NONE;
    public Level level;
    public int seed;

    public void clear() {
        this.stack = ItemStack.EMPTY;
    }

    public boolean isEmpty() {
        return this.stack.isEmpty();
    }

    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, int overlay, int outlineColor) {
        if (this.stack.isEmpty()) {
            return;
        }
        Minecraft.getInstance().getItemRenderer().renderStatic(this.stack, this.context, light, overlay, pose, collector.buffers(),
            this.level, this.seed);
    }
}
