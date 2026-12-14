package dev.finisterrae.port;

import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.util.INBTSerializable;

/** Capability data written through the {@link ValueOutput}/{@link ValueInput} wrappers, saved as a compound tag. */
public interface ValueIOSerializable extends INBTSerializable<CompoundTag> {
    void serialize(ValueOutput output);

    void deserialize(ValueInput input);

    @Override
    default CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        this.serialize(new ValueOutput(tag, null));
        return tag;
    }

    @Override
    default void deserializeNBT(CompoundTag tag) {
        this.deserialize(new ValueInput(tag, null));
    }
}
