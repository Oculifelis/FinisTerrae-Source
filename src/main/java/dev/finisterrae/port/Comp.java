package dev.finisterrae.port;

import com.mojang.serialization.Codec;
import dev.finisterrae.FinisTerrae;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * An item stack value kept in the stack's tag under "finisterrae:&lt;name&gt;", standing in for the newer data components.
 * The tag syncs to clients with the stack, as the newer networkSynchronized component did.
 */
public final class Comp<T> {
    private final String key;
    private final Codec<T> codec;

    private Comp(String name, Codec<T> codec) {
        this.key = FinisTerrae.id(name).toString();
        this.codec = codec;
    }

    public static <T> Comp<T> of(String name, Codec<T> codec) {
        return new Comp<>(name, codec);
    }

    public boolean has(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(this.key);
    }

    public @Nullable T get(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(this.key)) {
            return null;
        }
        Tag raw = tag.get(this.key);
        return this.codec.parse(NbtOps.INSTANCE, raw).result().orElse(null);
    }

    public T getOrDefault(ItemStack stack, T fallback) {
        T v = this.get(stack);
        return v == null ? fallback : v;
    }

    public void set(ItemStack stack, @Nullable T value) {
        if (value == null) {
            this.remove(stack);
            return;
        }
        this.codec.encodeStart(NbtOps.INSTANCE, value).result().ifPresent(t -> stack.getOrCreateTag().put(this.key, t));
    }

    public void remove(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            tag.remove(this.key);
            if (tag.isEmpty()) {
                stack.setTag(null);
            }
        }
    }
}
