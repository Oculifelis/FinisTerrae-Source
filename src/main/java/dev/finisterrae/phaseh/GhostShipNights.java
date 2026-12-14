package dev.finisterrae.phaseh;

import com.mojang.serialization.Codec;
import dev.finisterrae.FinisTerrae;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The overworld day of the last new moon ship in this level, saved with the world so a restart during a new moon night
 * does not send a second ship.
 */
public final class GhostShipNights extends SavedData {
    private static final SavedDataType<GhostShipNights> TYPE = new SavedDataType<>(FinisTerrae.id("ghost_ship_nights"),
        GhostShipNights::new, Codec.LONG.xmap(GhostShipNights::new, n -> n.lastNight).fieldOf("last_night").codec());

    private long lastNight;

    private GhostShipNights() {
        this(Long.MIN_VALUE);
    }

    private GhostShipNights(long lastNight) {
        this.lastNight = lastNight;
    }

    public static GhostShipNights get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public long lastNight() {
        return this.lastNight;
    }

    public void mark(long day) {
        if (this.lastNight != day) {
            this.lastNight = day;
            this.setDirty();
        }
    }
}
