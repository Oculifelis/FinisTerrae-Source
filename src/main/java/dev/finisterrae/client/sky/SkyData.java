package dev.finisterrae.client.sky;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import java.io.Reader;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;

/** Loaded sky definitions, keyed by biome id. Ids with no sky fall back to the default sky; ids no biome uses do nothing. */
public final class SkyData {
    private static final Logger LOG = LogUtils.getLogger();
    private static Map<ResourceLocation, SkyDef> byId = Map.of();
    private static Map<ResourceLocation, SkyDef> byBiome = Map.of();
    private static @Nullable SkyDef fallback;

    private SkyData() {}

    public static void reload(ResourceManager rm) {
        Map<ResourceLocation, SkyDef> ids = new LinkedHashMap<>();
        Map<ResourceLocation, SkyDef> biomes = new HashMap<>();
        SkyDef def = null;
        for (Map.Entry<ResourceLocation, Resource> e : rm.listResources("finisterrae_sky", p -> p.getPath().endsWith(".json")).entrySet()) {
            ResourceLocation file = e.getKey();
            String path = file.getPath();
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(file.getNamespace(), path.substring("finisterrae_sky/".length(), path.length() - 5));
            try (Reader r = e.getValue().openAsReader()) {
                JsonObject o = JsonParser.parseReader(r).getAsJsonObject();
                SkyDef sky = SkyDef.parse(id, o);
                ids.put(id, sky);
                for (ResourceLocation b : sky.biomes()) biomes.put(b, sky);
                if (sky.isDefault()) def = sky;
            } catch (Exception ex) {
                LOG.warn("Bad End sky file {}: {}", file, ex.toString());
            }
        }
        byId = ids;
        byBiome = biomes;
        fallback = def;
        SkyState.reset();
        LOG.info("Loaded {} End skies for {} biomes", ids.size(), biomes.size());
    }

    public static @Nullable SkyDef get(ResourceLocation id) { return byId.get(id); }

    public static @Nullable SkyDef forBiome(@Nullable ResourceLocation biome) {
        SkyDef d = biome == null ? null : byBiome.get(biome);
        return d != null ? d : fallback;
    }
}
