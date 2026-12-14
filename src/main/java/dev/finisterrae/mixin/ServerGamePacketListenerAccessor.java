package dev.finisterrae.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets a teleport clear the flying-kick counters, as newer versions do with resetFlyingTicks(). */
@Mixin(ServerGamePacketListenerImpl.class)
public interface ServerGamePacketListenerAccessor {
    @Accessor("aboveGroundTickCount")
    void finisterrae$setAboveGroundTickCount(int ticks);

    @Accessor("aboveGroundVehicleTickCount")
    void finisterrae$setAboveGroundVehicleTickCount(int ticks);
}
