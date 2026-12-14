package dev.finisterrae.port.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** Names from the newer render type table, mapped onto this version's RenderType factories. */
public final class RenderTypes {
    private RenderTypes() {
    }

    /** the newer entityCutout draws both faces */
    public static RenderType entityCutout(ResourceLocation tex) {
        return RenderType.entityCutoutNoCull(tex);
    }

    public static RenderType entityCutoutCull(ResourceLocation tex) {
        return RenderType.entityCutout(tex);
    }

    public static RenderType entityTranslucent(ResourceLocation tex) {
        return RenderType.entityTranslucent(tex);
    }

    public static RenderType entityTranslucentCullItemTarget(ResourceLocation tex) {
        return RenderType.itemEntityTranslucentCull(tex);
    }

    public static RenderType eyes(ResourceLocation tex) {
        return RenderType.eyes(tex);
    }

    public static RenderType armorCutoutNoCull(ResourceLocation tex) {
        return RenderType.armorCutoutNoCull(tex);
    }

    public static RenderType outline(ResourceLocation tex) {
        return RenderType.outline(tex);
    }

    public static RenderType textSeeThrough(ResourceLocation tex) {
        return RenderType.textSeeThrough(tex);
    }

    public static RenderType lines() {
        return RenderType.lines();
    }
}
