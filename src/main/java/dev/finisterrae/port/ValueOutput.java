package dev.finisterrae.port;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import org.jetbrains.annotations.Nullable;

/** Write side of saved data, in the shape the newer versions use, over a plain compound tag. */
public final class ValueOutput {
    private final CompoundTag tag;
    private final @Nullable HolderLookup.Provider registries;

    public ValueOutput(CompoundTag tag, @Nullable HolderLookup.Provider registries) {
        this.tag = tag;
        this.registries = registries;
    }

    public CompoundTag tag() {
        return this.tag;
    }

    public void putInt(String key, int v) {
        this.tag.putInt(key, v);
    }

    public void putLong(String key, long v) {
        this.tag.putLong(key, v);
    }

    public void putFloat(String key, float v) {
        this.tag.putFloat(key, v);
    }

    public void putDouble(String key, double v) {
        this.tag.putDouble(key, v);
    }

    public void putBoolean(String key, boolean v) {
        this.tag.putBoolean(key, v);
    }

    public void putString(String key, String v) {
        this.tag.putString(key, v);
    }

    public void putIntArray(String key, int[] v) {
        this.tag.putIntArray(key, v);
    }

    public void putLongArray(String key, long[] v) {
        this.tag.putLongArray(key, v);
    }

    public <T> void store(String key, Codec<T> codec, T value) {
        codec.encodeStart(this.ops(), value).result().ifPresent(t -> this.tag.put(key, t));
    }

    public <T> void storeNullable(String key, Codec<T> codec, @Nullable T value) {
        if (value != null) {
            this.store(key, codec, value);
        }
    }

    public <T> TypedOutputList<T> list(String key, Codec<T> codec) {
        ListTag list = new ListTag();
        this.tag.put(key, list);
        return new TypedOutputList<>(list, codec, this.ops());
    }

    public ValueOutput child(String key) {
        CompoundTag c = new CompoundTag();
        this.tag.put(key, c);
        return new ValueOutput(c, this.registries);
    }

    private DynamicOps<Tag> ops() {
        return this.registries == null ? NbtOps.INSTANCE : RegistryOps.create(NbtOps.INSTANCE, this.registries);
    }

    public static final class TypedOutputList<T> {
        private final ListTag list;
        private final Codec<T> codec;
        private final DynamicOps<Tag> ops;

        TypedOutputList(ListTag list, Codec<T> codec, DynamicOps<Tag> ops) {
            this.list = list;
            this.codec = codec;
            this.ops = ops;
        }

        public void add(T value) {
            this.codec.encodeStart(this.ops, value).result().ifPresent(this.list::add);
        }

        public boolean isEmpty() {
            return this.list.isEmpty();
        }
    }
}
