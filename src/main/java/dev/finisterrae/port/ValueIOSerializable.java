package dev.finisterrae.port;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/** Attachment data written through the {@link ValueOutput}/{@link ValueInput} wrappers, saved as a compound tag. */
public interface ValueIOSerializable extends INBTSerializable<CompoundTag> {
    void serialize(ValueOutput output);

    void deserialize(ValueInput input);

    @Override
    default CompoundTag serializeNBT(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        this.serialize(new ValueOutput(tag, registries));
        return tag;
    }

    @Override
    default void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
        this.deserialize(new ValueInput(tag, registries));
    }
}
