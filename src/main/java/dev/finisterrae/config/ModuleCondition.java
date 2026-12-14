package dev.finisterrae.config;

import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Data condition {@code {"type": "finisterrae:module", "module": "void_mobs"}}: true while that {@link FTModules} switch
 * is on. Biome modifiers, structure sets, recipes and advancements carry it under {@code forge:conditions}. Loot tables
 * read no conditions on 1.20.1, so the Glimmerdeep link tables sit in a compat pack gated by {@link FTModules#modPresent}.
 */
public record ModuleCondition(String module) implements ICondition {
    private static final Logger LOG = LoggerFactory.getLogger("finisterrae");
    public static final ResourceLocation ID = FinisTerrae.id("module");

    public static void register() {
        CraftingHelper.register(Serializer.INSTANCE);
    }

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public boolean test(IContext context) {
        if (!FTModules.known(this.module)) {
            LOG.warn("Unknown Finis Terrae module in a data condition: {}", this.module);
        }
        return FTModules.on(this.module);
    }

    public static final class Serializer implements IConditionSerializer<ModuleCondition> {
        public static final Serializer INSTANCE = new Serializer();

        @Override
        public void write(JsonObject json, ModuleCondition value) {
            json.addProperty("module", value.module());
        }

        @Override
        public ModuleCondition read(JsonObject json) {
            return new ModuleCondition(GsonHelper.getAsString(json, "module"));
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    }
}
