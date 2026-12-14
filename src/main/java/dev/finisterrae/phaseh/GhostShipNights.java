package dev.finisterrae.phaseh;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The overworld day of the last new moon ship in this level, saved with the world so a restart during a new moon night
 * does not send a second ship.
 */
public final class GhostShipNights extends SavedData {
    private static final String NAME = "finisterrae_ghost_ship_nights";
    private static final SavedData.Factory<GhostShipNights> FACTORY = new SavedData.Factory<>(GhostShipNights::new,
        (tag, registries) -> new GhostShipNights(tag.contains("last_night") ? tag.getLong("last_night") : Long.MIN_VALUE), null);

    private long lastNight;

    private GhostShipNights() {
        this(Long.MIN_VALUE);
    }

    private GhostShipNights(long lastNight) {
        this.lastNight = lastNight;
    }

    public static GhostShipNights get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("last_night", this.lastNight);
        return tag;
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
