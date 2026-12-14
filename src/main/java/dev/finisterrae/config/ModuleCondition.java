package dev.finisterrae.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.finisterrae.FinisTerrae;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Data condition {@code {"type": "finisterrae:module", "module": "void_mobs"}}: true while that {@link FTModules} switch
 * is on. Biome modifiers, structure sets and the Glimmerdeep link files carry it under {@code neoforge:conditions}.
 */
public record ModuleCondition(String module) implements ICondition {
    private static final Logger LOG = LoggerFactory.getLogger("finisterrae");

    public static final MapCodec<ModuleCondition> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        Codec.STRING.fieldOf("module").forGetter(ModuleCondition::module)).apply(i, ModuleCondition::new));

    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
        DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, FinisTerrae.MODID);

    static {
        CONDITIONS.register("module", () -> CODEC);
    }

    @Override
    public boolean test(IContext context) {
        if (!FTModules.known(this.module)) {
            LOG.warn("Unknown Finis Terrae module in a data condition: {}", this.module);
        }
        return FTModules.on(this.module);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
