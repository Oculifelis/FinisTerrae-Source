package dev.finisterrae.client.sky;

import com.fundamentum.config.ConfigValue;
import com.fundamentum.config.FConfig;
import com.fundamentum.port.FId;
import dev.finisterrae.FinisTerrae;

/** Client config via Fundamentum FConfig: the per-biome End sky can be turned off, leaving the vanilla End sky. */
public final class SkyConfig {
    private static final FConfig CFG = FConfig.create(FId.of(FinisTerrae.MODID, "sky"));
    public static final ConfigValue<Boolean> ENABLED = CFG.bool("enable_custom_sky", true)
        .side(FConfig.Side.CLIENT)
        .category("visuals")
        .comment("config.finisterrae.sky.enable_custom_sky");

    private SkyConfig() {}

    public static void init() {}

    public static boolean enabled() {
        return ENABLED.getOr(true);
    }
}
