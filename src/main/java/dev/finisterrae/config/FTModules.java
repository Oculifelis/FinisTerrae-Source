package dev.finisterrae.config;

import com.fundamentum.config.ConfigValue;
import com.fundamentum.config.FConfig;
import com.fundamentum.port.FId;
import dev.finisterrae.FinisTerrae;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraftforge.fml.ModList;

/**
 * The common config of on/off switches by group, file {@code config/fundamentum/finisterrae/modules.json5}. Every
 * switch is read once while the game starts (a change needs a restart) and defaults to on.
 * <ul>
 * <li>Compat: {@code glimmerdeep_link} registers the Glimmerdeep content only when on (and Glimmerdeep is loaded).</li>
 * <li>Mob spawns and structures: data files carry the {@code finisterrae:module} condition, so a group that is off
 * drops its biome modifiers or structure sets. The mobs and blocks stay registered, so saved worlds, loot and recipes
 * that name them still load.</li>
 * <li>Features: a group that is off never adds its event listeners.</li>
 * </ul>
 * Data-driven parts (fishing catches, quests, night events, bosses, survival meters, End terrain and biome slices) are
 * changed by datapacks and have no switch here.
 */
public final class FTModules {
    private static final FConfig CFG = FConfig.create(FId.of(FinisTerrae.MODID, "modules"));
    private static final Map<String, ConfigValue<Boolean>> ALL = new LinkedHashMap<>();

    // compat
    public static final ConfigValue<Boolean> GLIMMERDEEP_LINK = sw("glimmerdeep_link", "compat");
    // mob spawns
    public static final ConfigValue<Boolean> VOID_MOBS = sw("void_mobs", "mobs");
    public static final ConfigValue<Boolean> ASHEN_MOBS = sw("ashen_mobs", "mobs");
    public static final ConfigValue<Boolean> SHORE_CRITTERS = sw("shore_critters", "mobs");
    // structures
    public static final ConfigValue<Boolean> VOID_CITADEL = sw("void_citadel", "structures");
    public static final ConfigValue<Boolean> VOID_LIGHTHOUSES = sw("void_lighthouses", "structures");
    public static final ConfigValue<Boolean> ASHEN_LANDMARKS = sw("ashen_landmarks", "structures");
    public static final ConfigValue<Boolean> DRIFT_LANDMARKS = sw("drift_landmarks", "structures");
    // features
    public static final ConfigValue<Boolean> GHOST_SHIP = sw("ghost_ship", "features");
    public static final ConfigValue<Boolean> VOID_LEVIATHAN = sw("void_leviathan", "features");
    public static final ConfigValue<Boolean> RIFTS = sw("rifts", "features");
    public static final ConfigValue<Boolean> VOID_DIVING = sw("void_diving", "features");
    public static final ConfigValue<Boolean> VOID_TRANSMUTATION = sw("void_transmutation", "features");
    public static final ConfigValue<Boolean> VOID_OIL = sw("void_oil", "features");

    private FTModules() {}

    private static ConfigValue<Boolean> sw(String key, String category) {
        ConfigValue<Boolean> v = CFG.bool(key, true)
            .side(FConfig.Side.STARTUP)
            .category(category)
            .comment("config.finisterrae.modules." + key);
        ALL.put(key, v);
        return v;
    }

    public static void init() {}

    public static boolean known(String key) {
        return ALL.containsKey(key);
    }

    /** True while the switch is on; unknown keys count as on. */
    public static boolean on(String key) {
        ConfigValue<Boolean> v = ALL.get(key);
        return v == null || v.getOr(true);
    }

    public static boolean on(ConfigValue<Boolean> v) {
        return v.getOr(true);
    }

    public static Map<String, ConfigValue<Boolean>> all() {
        return Collections.unmodifiableMap(ALL);
    }

    /**
     * For "requires_mod" in Finis Terrae's own data tables: the mod is loaded and, for Glimmerdeep, the link is on.
     */
    public static boolean modPresent(String modid) {
        if (!ModList.get().isLoaded(modid)) {
            return false;
        }
        return !"glimmerdeep".equals(modid) || on(GLIMMERDEEP_LINK);
    }
}
