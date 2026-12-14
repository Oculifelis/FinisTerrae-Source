package dev.finisterrae.phaseh;

import com.fundamentum.config.ConfigValue;
import com.fundamentum.config.FConfig;
import com.fundamentum.port.FId;
import dev.finisterrae.FinisTerrae;

/** Server config via Fundamentum FConfig for the ghost ship. */
public final class GhostShipConfig {
    private static final FConfig CFG = FConfig.create(FId.of(FinisTerrae.MODID, "ghost_ship"));
    public static final ConfigValue<Boolean> NEW_MOON = CFG.bool("new_moon_arrival", true)
        .side(FConfig.Side.SERVER)
        .category("ghost_ship")
        .comment("config.finisterrae.ghost_ship.new_moon_arrival");
    public static final ConfigValue<Integer> NEW_MOON_CHANCE = CFG.integer("new_moon_chance", 100, 0, 100)
        .side(FConfig.Side.SERVER)
        .category("ghost_ship")
        .comment("config.finisterrae.ghost_ship.new_moon_chance");

    private GhostShipConfig() {}

    public static void init() {}

    public static boolean newMoon() {
        return NEW_MOON.getOr(true);
    }

    public static int newMoonChance() {
        return NEW_MOON_CHANCE.getOr(100);
    }
}
