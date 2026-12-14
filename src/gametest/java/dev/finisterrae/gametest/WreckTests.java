package dev.finisterrae.gametest;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phaseh.DriftLandmarkPiece;
import dev.finisterrae.phaseh.GhostShipArrivals;
import dev.finisterrae.phaseh.LandmarkDesigns;
import dev.finisterrae.phaseh.LandmarkDesigns.Design;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Drift Wrecks and Anchor Stones, headless. Every result line starts with WRECK.
 * <ul>
 *   <li>landmark_loot: the six structures load from data, each loot role they name is a real table, and every table rolls items</li>
 *   <li>landmark_place: each design is placed in the overworld sky at three hull sizes and four rotations; every container
 *   gets the loot table its role names, and the build has its blocks</li>
 *   <li>landmark_locate: both structure sets are found in the End, their starts hold one landmark piece, and the first
 *   container of each found landmark is placed with its loot table</li>
 * </ul>
 */
final class WreckTests {
    private WreckTests() {}

    static final String[] STRUCTURES = {"drift_wreck_wedged", "drift_wreck_broken", "drift_wreck_sunk", "anchor_stone_planted",
        "anchor_stone_mooring", "anchor_stone_chained"};
    static final String[] TABLES = {"drift_wreck_captain", "drift_wreck_hold", "drift_wreck_cargo", "anchor_stone_cache"};
    static final String[] TESTS = {"landmark_loot", "landmark_place", "landmark_locate"};

    static void registerFunctions(DeferredRegister<Consumer<GameTestHelper>> functions) {
        functions.register("landmark_loot", () -> WreckTests::loot);
        functions.register("landmark_place", () -> WreckTests::place);
        functions.register("landmark_locate", () -> WreckTests::locate);
    }

    static void registerTests(RegisterGameTestsEvent event) {
        for (String name : TESTS) {
            Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(Identifier.fromNamespaceAndPath(FightTests.MODID, "solo_" + name));
            ResourceKey<Consumer<GameTestHelper>> fn = ResourceKey.create(Registries.TEST_FUNCTION, Identifier.fromNamespaceAndPath(FightTests.MODID, name));
            event.registerTest(Identifier.fromNamespaceAndPath(FightTests.MODID, name), data -> new FunctionGameTestInstance(fn, data),
                new TestData<>(env, FightTests.ARENA, 400, 0, true));
        }
    }

    static void fail(GameTestHelper helper, String test, String why) {
        FightTests.LOG.info("WRECK FAIL {} :: {}", test, why);
        helper.fail(why);
    }

    static ResourceKey<LootTable> table(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, FinisTerrae.id("chests/" + name));
    }

    static List<ItemStack> roll(ServerLevel level, ResourceKey<LootTable> key) {
        LootTable t = level.getServer().reloadableRegistries().getLootTable(key);
        if (t == LootTable.EMPTY) {
            return List.of();
        }
        return t.getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
            .create(LootContextParamSets.CHEST));
    }

    private static void loot(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (String name : TABLES) {
            int items = 0;
            for (int i = 0; i < 40; i++) {
                List<ItemStack> got = roll(level, table(name));
                if (got.isEmpty()) {
                    fail(helper, "landmark_loot", name + " roll " + (i + 1) + " gave nothing (missing table or bad item id)");
                    return;
                }
                items += got.size();
            }
            FightTests.LOG.info("WRECK INFO loot {} :: 40 rolls, {} stacks", name, items);
        }
        Registry<Structure> structures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (String name : STRUCTURES) {
            Structure s = structures.getValue(FinisTerrae.id(name));
            if (s == null) {
                fail(helper, "landmark_loot", "structure " + name + " did not load");
                return;
            }
            if (!(s instanceof dev.finisterrae.phaseh.DriftLandmarkStructure)) {
                fail(helper, "landmark_loot", name + " is not a drift landmark");
                return;
            }
        }
        FightTests.LOG.info("WRECK PASS landmark_loot :: 4 tables roll items, 6 structures loaded");
        helper.succeed();
    }

    /** Loot each design asks for; the table names come from the structure JSONs. */
    static Map<String, ResourceKey<LootTable>> lootFor(Design d) {
        Map<String, ResourceKey<LootTable>> m = new LinkedHashMap<>();
        if (d.wreck) {
            m.put(LandmarkDesigns.CAPTAIN, table("drift_wreck_captain"));
            m.put(LandmarkDesigns.HOLD, table("drift_wreck_hold"));
            m.put(LandmarkDesigns.CARGO, table("drift_wreck_cargo"));
        } else {
            m.put(LandmarkDesigns.CACHE, table("anchor_stone_cache"));
            m.put(LandmarkDesigns.CARGO, table("drift_wreck_cargo"));
        }
        return m;
    }

    /** Writes a piece into the level chunk by chunk, as world generation would. */
    static void build(ServerLevel level, DriftLandmarkPiece piece) {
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

    private static void place(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        double[][] sizes = {{30, 42, 49}, {0.8, 1.0, 1.3}};
        int n = 0;
        for (Design d : Design.values()) {
            double[] ks = d.wreck ? sizes[0] : sizes[1];
            for (int i = 0; i < ks.length; i++) {
                double k = d.wreck ? ks[i] / 30.0 : ks[i];
                Rotation rot = Rotation.values()[(d.ordinal() + i) % 4];
                BlockPos origin = new BlockPos(24000 + d.ordinal() * 160, 200, 24000 + i * 160);
                DriftLandmarkPiece piece = new DriftLandmarkPiece(d, k, 7 + i, origin, rot, lootFor(d));
                build(level, piece);
                Map<BlockPos, String> boxes = piece.containers();
                if (boxes.isEmpty()) {
                    fail(helper, "landmark_place", d.getSerializedName() + " has no containers");
                    return;
                }
                for (Map.Entry<BlockPos, String> e : boxes.entrySet()) {
                    BlockEntity be = level.getBlockEntity(e.getKey());
                    if (!(be instanceof RandomizableContainer rc)) {
                        fail(helper, "landmark_place", d.getSerializedName() + " k " + k + ": no container at " + e.getKey().toShortString());
                        return;
                    }
                    ResourceKey<LootTable> want = lootFor(d).get(e.getValue());
                    if (want == null || !want.equals(rc.getLootTable())) {
                        fail(helper, "landmark_place", d.getSerializedName() + ": container " + e.getValue() + " has loot "
                            + rc.getLootTable() + ", wanted " + want);
                        return;
                    }
                }
                BoundingBox b = piece.getBoundingBox();
                FightTests.LOG.info("WRECK INFO place {} size {} rot {} :: {} containers, box {}x{}x{}", d.getSerializedName(), ks[i],
                    rot, boxes.size(), b.getXSpan(), b.getYSpan(), b.getZSpan());
                n++;
            }
        }
        FightTests.LOG.info("WRECK PASS landmark_place :: {} placements, every container has its loot table", n);
        helper.succeed();
    }

    /**
     * The GameTest world is made with structures turned off, so chunks never get structure starts and /locate returns nothing
     * (26.2 and later return at once). This walks the placement grid the way /locate does, rings of cells outward from the
     * spot, with the same fast check (the structure's own placement and biome test), then runs the generator's real
     * structure-start pass on the hit chunk and writes the start into the world as chunk decoration would.
     */
    static ChunkPos nearest(StructureManager sm, ChunkGeneratorStructureState state, List<Holder<Structure>> holders,
        RandomSpreadStructurePlacement spread, BlockPos from, int maxRadius) {
        return nearest(sm, state, holders, spread, from, maxRadius, Long.MAX_VALUE);
    }

    /** As nearest, giving up (null) once System.nanoTime() passes the deadline, checked once per ring. */
    static ChunkPos nearest(StructureManager sm, ChunkGeneratorStructureState state, List<Holder<Structure>> holders,
        RandomSpreadStructurePlacement spread, BlockPos from, int maxRadius, long deadline) {
        int ox = from.getX() >> 4;
        int oz = from.getZ() >> 4;
        int spacing = spread.spacing();
        for (int r = 0; r <= maxRadius; r++) {
            if (System.nanoTime() > deadline) {
                return null;
            }
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    if (x != -r && x != r && z != -r && z != r) {
                        continue;
                    }
                    ChunkPos c = spread.getPotentialStructureChunk(state.getLevelSeed(), ox + spacing * x, oz + spacing * z);
                    for (Holder<Structure> h : holders) {
                        if (sm.checkStructurePresence(c, h.value(), spread, false) != StructureCheckResult.START_NOT_PRESENT) {
                            return c;
                        }
                    }
                }
            }
        }
        return null;
    }

    private static void locate(GameTestHelper helper) {
        long deadline = System.nanoTime() + AshenTests.LOCATE_BUDGET_NANOS;
        MinecraftServer server = helper.getLevel().getServer();
        ServerLevel end = server.getLevel(Level.END);
        if (end == null) {
            fail(helper, "landmark_locate", "no End level");
            return;
        }
        ChunkGenerator gen = end.getChunkSource().getGenerator();
        ChunkGeneratorStructureState state = end.getChunkSource().getGeneratorState();
        StructureManager sm = end.structureManager();
        Registry<Structure> reg = end.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        List<String> found = new ArrayList<>();
        for (String[] set : new String[][] {{STRUCTURES[0], STRUCTURES[1], STRUCTURES[2]}, {STRUCTURES[3], STRUCTURES[4], STRUCTURES[5]}}) {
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
            boolean possible = gen.getBiomeSource().possibleBiomes().stream().anyMatch(b -> b.is(GhostShipArrivals.DRIFT_ISLES));
            if (spread == null || !possible) {
                fail(helper, "landmark_locate", String.join(", ", set) + " cannot place in the End (spread placement " + (spread != null)
                    + ", drift_isles possible " + possible + ")");
                return;
            }
            boolean any = false;
            int misses = 0;
            for (int a = 0; a < 8 && !any; a++) {
                double ang = a * Math.PI / 4;
                BlockPos from = new BlockPos((int) (Math.cos(ang) * 2400), 64, (int) (Math.sin(ang) * 2400));
                if (System.nanoTime() > deadline) {
                    fail(helper, "landmark_locate", "out of time looking for " + String.join(", ", set) + " (found so far " + found + ")");
                    return;
                }
                ChunkPos hit = nearest(sm, state, holders, spread, from, 40, deadline);
                if (hit == null) {
                    continue;
                }
                ChunkAccess chunk = end.getChunk(hit.x(), hit.z());
                gen.createStructures(end.registryAccess(), state, sm, chunk, end.getStructureTemplateManager(), end.dimension());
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
                    FightTests.LOG.info("WRECK INFO locate chunk {} {} passed the fast check but the start pass made nothing", hit.x(), hit.z());
                    continue;
                }
                StructurePiece p0 = start.getPieces().get(0);
                if (!(p0 instanceof DriftLandmarkPiece piece)) {
                    fail(helper, "landmark_locate", name + " start holds " + p0.getClass().getSimpleName());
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
                BlockPos at = piece.getBoundingBox().getCenter();
                Map.Entry<BlockPos, String> box = piece.containers().entrySet().iterator().next();
                BlockEntity be = end.getBlockEntity(box.getKey());
                ResourceKey<LootTable> want = piece.lootTables().get(box.getValue());
                if (!(be instanceof RandomizableContainer rc) || want == null || !want.equals(rc.getLootTable())) {
                    fail(helper, "landmark_locate", name + " at " + at.toShortString() + ": first container (" + box.getValue() + ") at "
                        + box.getKey().toShortString() + " is " + (be == null ? "missing" : be.getType() + " loot " + (be instanceof RandomizableContainer r ? r.getLootTable() : null)));
                    return;
                }
                FightTests.LOG.info("WRECK INFO locate {} at {} ({} blocks from {}) :: start ok, {} container {} has {}", name, at.toShortString(),
                    (int) Math.sqrt(at.distSqr(from)), from.toShortString(), box.getValue(), box.getKey().toShortString(), want.identifier());
                found.add(name);
                any = true;
            }
            if (!any) {
                fail(helper, "landmark_locate", "none of " + String.join(", ", set) + " found within 40 cells of 8 spots at r 2400 ("
                    + misses + " fast-check hits made no start)");
                return;
            }
        }
        FightTests.LOG.info("WRECK PASS landmark_locate :: found and placed {}", found);
        helper.succeed();
    }
}
