package dev.finisterrae.phaseh;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.eventbus.api.Event;

/**
 * Posted on the NeoForge event bus once the ghost ship has finished sinking after its captain died. {@code origin} is the
 * ship's template origin (stern, keel line) and the ship faced +x. The Drift Wreck hangs off this event to place a wreck
 * where the ship went down.
 */
public class GhostShipSunkEvent extends Event {
    private final ServerLevel level;
    private final BlockPos origin;

    public GhostShipSunkEvent(ServerLevel level, BlockPos origin) {
        this.level = level;
        this.origin = origin;
    }

    public ServerLevel level() {
        return this.level;
    }

    public BlockPos origin() {
        return this.origin;
    }
}
