package dev.finisterrae.port;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;

/** A stack and the container slot it sits in. */
public record ItemStackWithSlot(int slot, ItemStack stack) {
    public static final Codec<ItemStackWithSlot> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.BYTE.optionalFieldOf("Slot", (byte) 0).forGetter(s -> (byte) s.slot()),
        ItemStack.CODEC.fieldOf("item").forGetter(ItemStackWithSlot::stack)
    ).apply(i, (slot, stack) -> new ItemStackWithSlot(slot & 0xFF, stack)));

    public boolean isValidInContainer(int size) {
        return this.slot >= 0 && this.slot < size;
    }
}
