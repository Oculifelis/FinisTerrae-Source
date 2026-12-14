package dev.finisterrae.gametest;

import com.mojang.datafixers.util.Pair;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.ashen.EmberCraterFeature;
import dev.finisterrae.ashen.mob.AshMoth;
import dev.finisterrae.ashen.mob.FTAshenMobs;
import dev.finisterrae.ashen.mob.LedgeLurker;
import dev.finisterrae.phasef.landmark.LandmarkFeature;
import dev.finisterrae.phased.world.LighthouseStructure.Variant;
import dev.finisterrae.world.AshenLandmarkPiece;
import dev.finisterrae.world.AshenLandmarkStructure;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Old Salt Mines, Ash Kilns and Fallen Stones, headless. Every result line starts with ASHEN.
 * <ul>
 *   <li>ashen_loot: the four structures load as ashen landmarks and the ashen cache rolls items</li>
 *   <li>ashen_place: each template is placed in the overworld sky at all four rotations over a stone floor three blocks under
 *   its ground line; every chest holds the ashen cache, and the underfill joins the build to the floor</li>
 *   <li>ashen_locate: all three structure sets are found in the End near columns of their biomes, their starts hold one
 *   ashen landmark piece, and a chest of each found landmark is placed with the ashen cache, within a two minute budget</li>
 *   <li>ashen_place also checks the cache guards: each structure names Ledge Lurkers as guards, at least one lurker stands
 *   by the chests of every placement, and each one keeps a chest of that build</li>
 *   <li>ashen_save: an Ash Moth keeps its dust regrow timer and a Ledge Lurker keeps its cache, lair and cooldown through a
 *   save and load</li>
 *   <li>ashen_avoid: the banded mesa, ember vents and both ember craters carry the ashen_landmarks avoid tag, and the tag
 *   holds all four landmarks</li>
 * </ul>
 */
final class AshenTests {
    private AshenTests() {}

    static final String[] STRUCTURES = {"salt_mine", "ash_kiln", "fallen_stone", "fallen_stone_ember"};
    static final String[][] SETS = {{"salt_mine"}, {"ash_kiln"}, {"fallen_stone", "fallen_stone_ember"}};
    static final String[] TESTS = {"ashen_loot", "ashen_place", "ashen_locate", "ashen_save", "ashen_avoid"};
    static final ResourceKey<LootTable> CACHE = WreckTests.table("ashen_cache");

    static void registerFunctions(DeferredRegister<Consumer<GameTestHelper>> functions) {
        functions.register("ashen_loot", () -> AshenTests::loot);
        functions.register("ashen_place", () -> AshenTests::place);
        functions.register("ashen_locate", () -> AshenTests::locate);
        functions.register("ashen_save", () -> AshenTests::save);
        functions.register("ashen_avoid", () -> AshenTests::avoid);
    }

    static void registerTests(RegisterGameTestsEvent event) {
        for (String name : TESTS) {
            Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(Identifier.fromNamespaceAndPath(FightTests.MODID, "solo_" + name));
            ResourceKey<Consumer<GameTestHelper>> fn = ResourceKey.create(Registries.TEST_FUNCTION, Identifier.fromNamespaceAndPath(FightTests.MODID, name));
            event.registerTest(Identifier.fromNamespaceAndPath(FightTests.MODID, name), data -> new FunctionGameTestInstance(fn, data),
                new TestData<>(env, FightTests.ARENA, 600, 0, true));
        }
    }

    static void fail(GameTestHelper helper, String test, String why) {
        FightTests.LOG.info("ASHEN FAIL {} :: {}", test, why);
        helper.fail(why);
    }

    static AshenLandmarkStructure structure(ServerLevel level, String name) {
        Structure s = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(FinisTerrae.id(name));
        return s instanceof AshenLandmarkStructure a ? a : null;
    }

    private static void loot(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        int items = 0;
        for (int i = 0; i < 40; i++) {
            List<ItemStack> got = WreckTests.roll(level, CACHE);
            if (got.isEmpty()) {
                fail(helper, "ashen_loot", "ashen_cache roll " + (i + 1) + " gave nothing (missing table or bad item id)");
                return;
            }
            items += got.size();
        }
        for (String name : STRUCTURES) {
            if (structure(level, name) == null) {
                fail(helper, "ashen_loot", "structure " + name + " did not load as an ashen landmark");
                return;
            }
        }
        FightTests.LOG.info("ASHEN PASS ashen_loot :: ashen_cache 40 rolls {} stacks, 4 structures loaded", items);
        helper.succeed();
    }

    /** Writes a piece into the level chunk by chunk, as world generation would. */
    static void build(ServerLevel level, AshenLandmarkPiece piece) {
        BoundingBox b = piece.getBoundingBox();
        for (int cx = b.minX() >> 4; cx <= b.maxX() >> 4; cx++) {
            for (int cz = b.minZ() >> 4; cz <= b.maxZ() >> 4; cz++) {
                level.getChunk(cx, cz);
                ChunkPos cp = new ChunkPos(cx, cz);
                BoundingBox cb = new BoundingBox(cx << 4, level.getMinY(), cz << 4, (cx << 4) + 15, level.getMaxY(), (cz << 4) + 15);
                piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(), cb, cp,
                    b.getCenter());
            }
        }
    }

    /** Every container inside the piece box, with the loot table it holds. */
    static List<Pair<BlockPos, ResourceKey<LootTable>>> containers(ServerLevel level, BoundingBox b) {
        List<Pair<BlockPos, ResourceKey<LootTable>>> out = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ())) {
            BlockEntity be = level.getBlockEntity(p);
            if (be instanceof RandomizableContainer rc) {
                out.add(Pair.of(p.immutable(), rc.getLootTable()));
            }
        }
        return out;
    }

    private static void place(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        int n = 0;
        for (int si = 0; si < STRUCTURES.length; si++) {
            String name = STRUCTURES[si];
            AshenLandmarkStructure s = structure(level, name);
            if (s == null) {
                fail(helper, "ashen_place", name + " did not load");
                return;
            }
            Variant v = s.variants().get(0);
            int ay = v.anchor().get(1);
            for (Rotation rot : Rotation.values()) {
                BlockPos at = new BlockPos(26000 + si * 128, 180, 26000 + rot.ordinal() * 128);
                if (s.guards().isEmpty() || s.guards().get().entity() != FTAshenMobs.LEDGE_LURKER.get()) {
                    fail(helper, "ashen_place", name + " names no Ledge Lurker cache guards");
                    return;
                }
                AshenLandmarkPiece piece = new AshenLandmarkPiece(level.getStructureManager(), v.template(), at, rot, s.underfill(), s.fill(),
                    s.guards().get());
                BoundingBox b = piece.getBoundingBox();
                int floorY = at.getY() + ay - 4;
                for (int cx = b.minX() >> 4; cx <= b.maxX() >> 4; cx++) {
                    for (int cz = b.minZ() >> 4; cz <= b.maxZ() >> 4; cz++) {
                        level.getChunk(cx, cz);
                    }
                }
                for (BlockPos p : BlockPos.betweenClosed(b.minX() - 1, floorY, b.minZ() - 1, b.maxX() + 1, floorY, b.maxZ() + 1)) {
                    level.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
                }
                build(level, piece);
                List<Pair<BlockPos, ResourceKey<LootTable>>> boxes = containers(level, b);
                if (boxes.isEmpty()) {
                    fail(helper, "ashen_place", name + " rot " + rot + " has no chests");
                    return;
                }
                for (Pair<BlockPos, ResourceKey<LootTable>> e : boxes) {
                    if (!CACHE.equals(e.getSecond())) {
                        fail(helper, "ashen_place", name + " rot " + rot + ": chest at " + e.getFirst().toShortString() + " has loot "
                            + e.getSecond());
                        return;
                    }
                }
                int filled = 0, voids = 0;
                for (BlockPos p : BlockPos.betweenClosed(b.minX(), floorY + 1, b.minZ(), b.maxX(), at.getY() + ay - 1, b.maxZ())) {
                    if (level.getBlockState(p).is(s.fill())) {
                        filled++;
                    }
                }
                for (BlockPos p : BlockPos.betweenClosed(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ())) {
                    if (level.getBlockState(p).is(Blocks.STRUCTURE_VOID)) {
                        voids++;
                    }
                }
                if (filled == 0) {
                    fail(helper, "ashen_place", name + " rot " + rot + ": no underfill between the build and the floor");
                    return;
                }
                if (voids > 0) {
                    fail(helper, "ashen_place", name + " rot " + rot + ": " + voids + " structure void markers left in the world");
                    return;
                }
                List<LedgeLurker> guards = level.getEntitiesOfClass(LedgeLurker.class, AABB.of(b).inflate(4));
                List<BlockPos> chests = boxes.stream().map(Pair::getFirst).toList();
                for (LedgeLurker g : guards) {
                    if (g.guardedCache() == null || !chests.contains(g.guardedCache())) {
                        fail(helper, "ashen_place", name + " rot " + rot + ": a lurker at " + g.blockPosition().toShortString()
                            + " keeps " + g.guardedCache() + ", not a chest of the build");
                        return;
                    }
                    if (!g.isPersistenceRequired()) {
                        fail(helper, "ashen_place", name + " rot " + rot + ": a cache guard can despawn");
                        return;
                    }
                }
                guards.forEach(LedgeLurker::discard);
                if (guards.isEmpty()) {
                    fail(helper, "ashen_place", name + " rot " + rot + ": no Ledge Lurker spawned by the caches");
                    return;
                }
                FightTests.LOG.info("ASHEN INFO place {} rot {} :: {} chests, {} guards, {} underfill blocks, box {}x{}x{}", name, rot,
                    boxes.size(), guards.size(), filled, b.getXSpan(), b.getYSpan(), b.getZSpan());
                n++;
            }
        }
        FightTests.LOG.info("ASHEN PASS ashen_place :: {} placements, every chest holds the ashen cache, underfill reaches the floor", n);
        helper.succeed();
    }

    /** Wall-clock budget of ashen_locate; the search runs inside one tick, so the tick timeout can't stop it. */
    static final long LOCATE_BUDGET_NANOS = 120_000_000_000L;

    /**
     * Up to eight block spots, nearest first, whose column lies in one of the structure's biomes, on a 256 block grid out to
     * 12800 blocks. Reads only the biome source, which is cheap next to the terrain heights.
     */
    static List<BlockPos> biomeSpots(ServerLevel end, Structure s, int max) {
        var source = end.getChunkSource().getGenerator().getBiomeSource();
        var sampler = end.getChunkSource().randomState().sampler();
        List<BlockPos> out = new ArrayList<>();
        for (int r = 0; r <= 50 && out.size() < max; r++) {
            for (int x = -r; x <= r && out.size() < max; x++) {
                for (int z = -r; z <= r && out.size() < max; z++) {
                    if (x != -r && x != r && z != -r && z != r) {
                        continue;
                    }
                    int bx = x * 256, bz = z * 256;
                    if (Math.abs(bx) < 1200 && Math.abs(bz) < 1200) {
                        continue;
                    }
                    if (s.biomes().contains(source.getNoiseBiome(QuartPos.fromBlock(bx), QuartPos.fromBlock(64), QuartPos.fromBlock(bz), sampler))) {
                        out.add(new BlockPos(bx, 64, bz));
                    }
                }
            }
        }
        return out;
    }

    /**
     * The GameTest world is made with structures turned off, so /locate never sees a start. This starts at spots inside the
     * landmark's biomes, walks the placement grid with the structure's own placement and site test (WreckTests.nearest),
     * runs the real structure-start pass on the hit chunk and places the start into the world as chunk decoration would.
     * The whole search stops at LOCATE_BUDGET_NANOS.
     */
    private static void locate(GameTestHelper helper) {
        long deadline = System.nanoTime() + LOCATE_BUDGET_NANOS;
        MinecraftServer server = helper.getLevel().getServer();
        ServerLevel end = server.getLevel(Level.END);
        if (end == null) {
            fail(helper, "ashen_locate", "no End level");
            return;
        }
        ChunkGenerator gen = end.getChunkSource().getGenerator();
        ChunkGeneratorStructureState state = end.getChunkSource().getGeneratorState();
        StructureManager sm = end.structureManager();
        Registry<Structure> reg = end.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        List<String> found = new ArrayList<>();
        for (String[] set : SETS) {
            List<Holder<Structure>> holders = new ArrayList<>();
            for (String s : set) {
                holders.add(reg.getOrThrow(ResourceKey.create(Registries.STRUCTURE, FinisTerrae.id(s))));
            }
            RandomSpreadStructurePlacement spread = null;
            for (Holder<Structure> h : holders) {
                for (StructurePlacement pl : state.getPlacementsForStructure(h)) {
                    if (pl instanceof RandomSpreadStructurePlacement rs) {
                        spread = rs;
                    }
                }
            }
            if (spread == null) {
                fail(helper, "ashen_locate", String.join(", ", set) + " has no random spread placement in the End");
                return;
            }
            List<BlockPos> spots = new ArrayList<>();
            for (Holder<Structure> h : holders) {
                spots.addAll(biomeSpots(end, h.value(), 8 / holders.size()));
            }
            if (spots.isEmpty()) {
                fail(helper, "ashen_locate", "no column of the biomes of " + String.join(", ", set) + " within 12800 blocks");
                return;
            }
            boolean any = false;
            int misses = 0;
            for (BlockPos from : spots) {
                if (any) {
                    break;
                }
                if (System.nanoTime() > deadline) {
                    fail(helper, "ashen_locate", "out of time looking for " + String.join(", ", set) + " (found so far " + found + ")");
                    return;
                }
                ChunkPos hit = WreckTests.nearest(sm, state, holders, spread, from, 8, deadline);
                if (hit == null) {
                    continue;
                }
                ChunkAccess chunk = end.getChunk(hit.x(), hit.z());
                gen.createStructures(end.registryAccess(), state, sm, chunk, server.getStructureManager(), end.dimension());
                StructureStart start = null;
                String name = "?";
                for (Holder<Structure> h : holders) {
                    StructureStart st = chunk.getStartForStructure(h.value());
                    if (st != null && st.isValid() && !st.getPieces().isEmpty()) {
                        start = st;
                        name = h.unwrapKey().map(k -> k.identifier().getPath()).orElse("?");
                    }
                }
                if (start == null) {
                    misses++;
                    FightTests.LOG.info("ASHEN INFO locate chunk {} {} passed the fast check but the start pass made nothing", hit.x(), hit.z());
                    continue;
                }
                StructurePiece p0 = start.getPieces().get(0);
                if (!(p0 instanceof AshenLandmarkPiece)) {
                    fail(helper, "ashen_locate", name + " start holds " + p0.getClass().getSimpleName());
                    return;
                }
                BoundingBox bb = start.getBoundingBox();
                for (int x = bb.minX() >> 4; x <= bb.maxX() >> 4; x++) {
                    for (int z = bb.minZ() >> 4; z <= bb.maxZ() >> 4; z++) {
                        end.getChunk(x, z);
                        BoundingBox cb = new BoundingBox(x << 4, end.getMinY(), z << 4, (x << 4) + 15, end.getMaxY(), (z << 4) + 15);
                        start.placeInChunk(end, sm, gen, end.getRandom(), cb, new ChunkPos(x, z));
                    }
                }
                BlockPos at = p0.getBoundingBox().getCenter();
                List<Pair<BlockPos, ResourceKey<LootTable>>> boxes = containers(end, p0.getBoundingBox());
                if (boxes.isEmpty() || !CACHE.equals(boxes.get(0).getSecond())) {
                    fail(helper, "ashen_locate", name + " at " + at.toShortString() + ": "
                        + (boxes.isEmpty() ? "no chest placed" : "chest has loot " + boxes.get(0).getSecond()));
                    return;
                }
                FightTests.LOG.info("ASHEN INFO locate {} at {} (searched from {}) :: start ok, {} chests with the ashen cache", name,
                    at.toShortString(), from.toShortString(), boxes.size());
                found.add(name);
                any = true;
            }
            if (!any) {
                fail(helper, "ashen_locate", "none of " + String.join(", ", set) + " found within 8 placement cells of " + spots.size()
                    + " spots in its biomes" + (misses > 0 ? ", " + misses + " hits made no start" : "")
                    + (System.nanoTime() > deadline ? " (out of time)" : ""));
                return;
            }
        }
        FightTests.LOG.info("ASHEN PASS ashen_locate :: found and placed {}", found);
        helper.succeed();
    }

    static CompoundTag saved(Entity e) {
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, e.registryAccess());
        e.saveWithoutId(out);
        return out.buildResult();
    }

    static void load(Entity e, CompoundTag tag) {
        e.load(TagValueInput.create(ProblemReporter.DISCARDING, e.registryAccess(), tag));
    }

    private static void save(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        AshMoth moth = FTAshenMobs.ASH_MOTH.get().create(level, EntitySpawnReason.LOAD);
        AshMoth moth2 = FTAshenMobs.ASH_MOTH.get().create(level, EntitySpawnReason.LOAD);
        LedgeLurker lurker = FTAshenMobs.LEDGE_LURKER.get().create(level, EntitySpawnReason.LOAD);
        LedgeLurker lurker2 = FTAshenMobs.LEDGE_LURKER.get().create(level, EntitySpawnReason.LOAD);
        if (moth == null || moth2 == null || lurker == null || lurker2 == null) {
            fail(helper, "ashen_save", "could not create the mobs");
            return;
        }
        CompoundTag mt = saved(moth);
        mt.putInt("DustRegrow", 1234);
        load(moth2, mt);
        if (moth2.dustRegrow() != 1234 || saved(moth2).getIntOr("DustRegrow", -1) != 1234) {
            fail(helper, "ashen_save", "moth dust timer did not survive a save: read " + moth2.dustRegrow());
            return;
        }
        BlockPos cache = new BlockPos(12, 70, -40);
        lurker.guardCache(cache);
        CompoundTag lt = saved(lurker);
        lt.putInt("Cooldown", 33);
        load(lurker2, lt);
        CompoundTag lt2 = saved(lurker2);
        if (!cache.equals(lurker2.guardedCache()) || lt2.getIntOr("Cooldown", -1) != 33) {
            fail(helper, "ashen_save", "lurker cache " + lurker2.guardedCache() + " or cooldown " + lt2.getIntOr("Cooldown", -1)
                + " did not survive a save");
            return;
        }
        FightTests.LOG.info("ASHEN PASS ashen_save :: moth dust timer and lurker cache and cooldown survive a save and load");
        helper.succeed();
    }

    private static void avoid(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        TagKey<Structure> tag = TagKey.create(Registries.STRUCTURE, FinisTerrae.id("ashen_landmarks"));
        Registry<Structure> sreg = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (String name : STRUCTURES) {
            if (!sreg.getOrThrow(ResourceKey.create(Registries.STRUCTURE, FinisTerrae.id(name))).is(tag)) {
                fail(helper, "ashen_avoid", name + " is not in #finisterrae:ashen_landmarks");
                return;
            }
        }
        Registry<ConfiguredFeature<?, ?>> freg = level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE);
        for (String name : new String[] {"landmark_banded_mesa", "landmark_ember_vents", "ember_crater", "ember_crater_small"}) {
            ConfiguredFeature<?, ?> f = freg.getValue(FinisTerrae.id(name));
            Optional<TagKey<Structure>> avoid = f == null ? Optional.empty()
                : f.config() instanceof LandmarkFeature.Config c ? c.avoidStructures()
                : f.config() instanceof EmberCraterFeature.Config c ? c.avoidStructures() : Optional.empty();
            if (avoid.isEmpty() || !avoid.get().equals(tag)) {
                fail(helper, "ashen_avoid", name + " does not avoid #finisterrae:ashen_landmarks");
                return;
            }
        }
        FightTests.LOG.info("ASHEN PASS ashen_avoid :: 4 features avoid the 4 ashen landmarks");
        helper.succeed();
    }
}
