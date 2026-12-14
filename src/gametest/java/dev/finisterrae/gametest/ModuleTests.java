package dev.finisterrae.gametest;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.config.FTModules;
import dev.finisterrae.link.FTLink;
import dev.finisterrae.registry.FTEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The module switches (config/fundamentum/finisterrae/modules.json5). Every result line starts with MODULES.
 * With {@code -Dfinisterrae.gametest.modulesoff=true} (Gradle {@code -Pmodulesoff=1}) every switch must read off, the
 * gated biome modifiers and structure sets must be gone, the Glimmerdeep link must not register, and the rest of the mod
 * (mobs, ungated features) must still be there. Without it every switch must read on and the same entries must exist.
 */
final class ModuleTests {
    private ModuleTests() {}

    static final String TEST = "modules_state";

    static boolean offRun() {
        return Boolean.getBoolean("finisterrae.gametest.modulesoff");
    }

    static final String[] SETS = {"void_citadels", "void_lighthouses", "ash_kilns", "fallen_stones", "salt_mines",
        "ossarium_titans", "anchor_stones", "drift_wrecks"};
    static final String[] SPAWNS = {"void_serpent", "veilwing", "rimhook", "rift_narwhal", "void_hunter", "void_shell",
        "void_fish", "ash_grazer", "ash_heron", "ash_moth", "crater_toad", "ember_beetle", "ledge_lurker", "bell_jelly",
        "bone_moth", "glow_ink_squid", "marrow_mite", "nacre_crab", "vertebra_crab"};
    /** Never gated: must load in both runs. */
    static final String[] ALWAYS_MODIFIERS = {"abyssal_underside", "rim_lichen", "highlands_ash_lichen"};

    static void registerFunctions(DeferredRegister<Consumer<GameTestHelper>> functions) {
        functions.register(TEST, () -> ModuleTests::check);
    }

    static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(Identifier.fromNamespaceAndPath(FightTests.MODID, "solo_" + TEST));
        ResourceKey<Consumer<GameTestHelper>> fn = ResourceKey.create(Registries.TEST_FUNCTION, Identifier.fromNamespaceAndPath(FightTests.MODID, TEST));
        event.registerTest(Identifier.fromNamespaceAndPath(FightTests.MODID, TEST), data -> new FunctionGameTestInstance(fn, data),
            new TestData<>(env, FightTests.ARENA, 100, 0, true));
    }

    static void check(GameTestHelper helper) {
        boolean off = offRun();
        boolean want = !off;
        List<String> bad = new ArrayList<>();
        for (Map.Entry<String, ?> e : FTModules.all().entrySet()) {
            if (FTModules.on(e.getKey()) != want) {
                bad.add("switch " + e.getKey() + " reads " + FTModules.on(e.getKey()));
            }
        }
        if (off && FTLink.ON) {
            bad.add("Glimmerdeep link registered while off");
        }
        RegistryAccess access = helper.getLevel().registryAccess();
        Registry<?> sets = access.lookupOrThrow(Registries.STRUCTURE_SET);
        for (String s : SETS) {
            if (sets.containsKey(FinisTerrae.id(s)) != want) {
                bad.add("structure set " + s + (want ? " missing" : " still loaded"));
            }
        }
        if (sets.containsKey(FinisTerrae.id("lightfalls"))) {
            bad.add("structure set lightfalls loaded without the Glimmerdeep link");
        }
        Registry<?> mods = access.lookupOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS);
        for (String s : SPAWNS) {
            if (mods.containsKey(FinisTerrae.id(s)) != want) {
                bad.add("biome modifier " + s + (want ? " missing" : " still loaded"));
            }
        }
        for (String s : ALWAYS_MODIFIERS) {
            if (!mods.containsKey(FinisTerrae.id(s))) {
                bad.add("ungated biome modifier " + s + " missing");
            }
        }
        // mobs stay registered either way, so saved worlds, loot and spawn eggs keep working
        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(FinisTerrae.id("void_serpent")) || FTEntities.VOID_SERPENT.get() == null) {
            bad.add("void_serpent entity type not registered");
        }
        Registry<?> structures = access.lookupOrThrow(Registries.STRUCTURE);
        if (!structures.containsKey(FinisTerrae.id("void_citadel"))) {
            bad.add("void_citadel structure missing");
        }
        FightTests.LOG.info("MODULES INFO run={} switches={} sets={} modifiers={}", off ? "all-off" : "defaults",
            FTModules.all().size(), SETS.length, SPAWNS.length);
        if (!bad.isEmpty()) {
            String why = String.join("; ", bad);
            FightTests.LOG.info("MODULES FAIL {} :: {}", TEST, why);
            helper.fail(why);
            return;
        }
        FightTests.LOG.info("MODULES PASS {} ({})", TEST, off ? "all-off" : "defaults");
        helper.succeed();
    }
}
