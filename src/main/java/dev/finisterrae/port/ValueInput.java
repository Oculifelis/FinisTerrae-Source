package dev.finisterrae.port;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import org.jetbrains.annotations.Nullable;

/** Read side of saved data, in the shape the newer versions use, over a plain compound tag. */
public final class ValueInput {
    private final CompoundTag tag;
    private final @Nullable HolderLookup.Provider registries;

    public ValueInput(CompoundTag tag, @Nullable HolderLookup.Provider registries) {
        this.tag = tag;
        this.registries = registries;
    }

    public CompoundTag tag() {
        return this.tag;
    }

    public int getIntOr(String key, int fallback) {
        return this.tag.contains(key, Tag.TAG_ANY_NUMERIC) ? this.tag.getInt(key) : fallback;
    }

    public long getLongOr(String key, long fallback) {
        return this.tag.contains(key, Tag.TAG_ANY_NUMERIC) ? this.tag.getLong(key) : fallback;
    }

    public float getFloatOr(String key, float fallback) {
        return this.tag.contains(key, Tag.TAG_ANY_NUMERIC) ? this.tag.getFloat(key) : fallback;
    }

    public double getDoubleOr(String key, double fallback) {
        return this.tag.contains(key, Tag.TAG_ANY_NUMERIC) ? this.tag.getDouble(key) : fallback;
    }

    public boolean getBooleanOr(String key, boolean fallback) {
        return this.tag.contains(key, Tag.TAG_ANY_NUMERIC) ? this.tag.getBoolean(key) : fallback;
    }

    public String getStringOr(String key, String fallback) {
        return this.tag.contains(key, Tag.TAG_STRING) ? this.tag.getString(key) : fallback;
    }

    public Optional<String> getString(String key) {
        return this.tag.contains(key, Tag.TAG_STRING) ? Optional.of(this.tag.getString(key)) : Optional.empty();
    }

    public Optional<Integer> getInt(String key) {
        return this.tag.contains(key, Tag.TAG_ANY_NUMERIC) ? Optional.of(this.tag.getInt(key)) : Optional.empty();
    }

    public Optional<int[]> getIntArray(String key) {
        return this.tag.contains(key, Tag.TAG_INT_ARRAY) ? Optional.of(this.tag.getIntArray(key)) : Optional.empty();
    }

    public Optional<long[]> getLongArray(String key) {
        return this.tag.contains(key, Tag.TAG_LONG_ARRAY) ? Optional.of(this.tag.getLongArray(key)) : Optional.empty();
    }

    public <T> Optional<T> read(String key, Codec<T> codec) {
        Tag t = this.tag.get(key);
        if (t == null) {
            return Optional.empty();
        }
        return codec.parse(this.ops(), t).result();
    }

    public <T> List<T> listOrEmpty(String key, Codec<T> codec) {
        List<T> out = new ArrayList<>();
        if (this.tag.get(key) instanceof ListTag list) {
            for (Tag t : list) {
                codec.parse(this.ops(), t).result().ifPresent(out::add);
            }
        }
        return out;
    }

    public ValueInput childOrEmpty(String key) {
        return new ValueInput(this.tag.getCompound(key), this.registries);
    }

    private com.mojang.serialization.DynamicOps<Tag> ops() {
        return this.registries == null ? NbtOps.INSTANCE : RegistryOps.create(NbtOps.INSTANCE, this.registries);
    }
}
