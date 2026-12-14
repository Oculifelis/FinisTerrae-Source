package dev.finisterrae.registry;

import dev.finisterrae.FinisTerrae;
import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FTComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, FinisTerrae.MODID);

    /** Where a Kelp Tether is tied. */
    public static final Supplier<DataComponentType<GlobalPos>> TETHER_ANCHOR = COMPONENTS.registerComponentType("tether_anchor",
        b -> b.persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC));

    /** A packed Drift Ray's health and feed count (its name is the stack's custom name). */
    public static final Supplier<DataComponentType<Float>> RAY_HEALTH = COMPONENTS.registerComponentType("ray_health",
        b -> b.persistent(Codec.FLOAT).networkSynchronized(ByteBufCodecs.FLOAT));
    public static final Supplier<DataComponentType<Integer>> RAY_FED = COMPONENTS.registerComponentType("ray_fed",
        b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Charges left on a Rift Anchor; a stack without it is full. */
    public static final Supplier<DataComponentType<Integer>> ANCHOR_CHARGES = COMPONENTS.registerComponentType("anchor_charges",
        b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    private FTComponents() {}
}
