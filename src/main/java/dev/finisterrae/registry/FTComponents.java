package dev.finisterrae.registry;

import com.mojang.serialization.Codec;
import dev.finisterrae.port.Comp;
import net.minecraft.core.GlobalPos;

/** Item stack values (newer versions register these as data components; here they live in the stack tag). */
public final class FTComponents {
    /** Where a Kelp Tether is tied. */
    public static final Comp<GlobalPos> TETHER_ANCHOR = Comp.of("tether_anchor", GlobalPos.CODEC);
    /** Uses a tied Kelp Tether has before it breaks (newer versions set the stack's max damage component). */
    public static final Comp<Integer> TETHER_USES = Comp.of("tether_uses", Codec.INT);

    /** A packed Drift Ray's health and feed count (its name is the stack's custom name). */
    public static final Comp<Float> RAY_HEALTH = Comp.of("ray_health", Codec.FLOAT);
    public static final Comp<Integer> RAY_FED = Comp.of("ray_fed", Codec.INT);

    /** Charges left on a Rift Anchor; a stack without it is full. */
    public static final Comp<Integer> ANCHOR_CHARGES = Comp.of("anchor_charges", Codec.INT);

    private FTComponents() {}
}
