package dev.finisterrae.gametest;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import io.netty.channel.embedded.EmbeddedChannel;
import dev.finisterrae.ashen.mob.FTAshenMobs;
import dev.finisterrae.entity.CitadelMob;
import dev.finisterrae.entity.RuneBolt;
import dev.finisterrae.registry.FTDungeon;
import dev.finisterrae.registry.FTEntities;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

/**
 * Headless fight tests: each hostile Citadel mob, the Rune Wisp and the three minibosses get a survival player in a
 * walled arena. The test checks that the mob takes the player as its target, closes in or fires, hurts the player, uses
 * each of its special moves, moves about, then dies to player hits and drops its loot (and its bag for a boss).
 * Run with `gradlew runGameTestServer -Pgametest=1`; every result line starts with FIGHT.
 */
@Mod(FightTests.MODID)
public class FightTests {
    public static final String MODID = "finisterrae_gametest";
    static final Logger LOG = LogUtils.getLogger();
    static final Identifier ARENA = Identifier.fromNamespaceAndPath(MODID, "arena");
    static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, MODID);

    /**
     * One fight: the mob, whether it floats, the moves it must show while fighting, the moves checked once it is hurt,
     * the tick budget and whether it is a boss with a bag.
     */
    record Spec(String name, Supplier<? extends EntityType<? extends Mob>> type, boolean flying, Set<String> fightMoves,
                Set<String> hurtMoves, int maxTicks, boolean boss) {}

    static final List<Spec> SPECS = List.of(
        new Spec("chained_thrall", FTEntities.CHAINED_THRALL, false, Set.of("melee"), Set.of(), 600, false),
        new Spec("husk_knight", FTEntities.HUSK_KNIGHT, false, Set.of("melee"), Set.of(), 600, false),
        new Spec("gloomshell", FTEntities.GLOOMSHELL, false, Set.of("melee"), Set.of(), 600, false),
        new Spec("voidslate_sentinel", FTEntities.VOIDSLATE_SENTINEL, false, Set.of("melee"), Set.of(), 600, false),
        new Spec("voidslate_beam_sentinel", FTEntities.VOIDSLATE_BEAM_SENTINEL, false, Set.of("beam_charge", "beam_hit"), Set.of(), 600, false),
        new Spec("rune_wisp", FTEntities.RUNE_WISP, true, Set.of("bolt", "bolt_hit", "levitation"), Set.of(), 600, false),
        new Spec("reliquary_warden", FTEntities.RELIQUARY_WARDEN, true, Set.of("bolt", "bolt_hit", "raise", "tether"), Set.of(), 1000, true),
        new Spec("orrery", FTEntities.ORRERY, true, Set.of("bolt", "shard", "bolt_hit"), Set.of("core_shielded", "rings_break"), 800, true),
        new Spec("chain_warden", FTEntities.CHAIN_WARDEN, true, Set.of("melee", "yank"), Set.of("part_hit", "call"), 800, true)
    );

    /** Live fights by player id, so the damage listener can credit hits. */
    static final Map<UUID, Fight> FIGHTS = new ConcurrentHashMap<>();

    public FightTests(IEventBus modBus) {
        for (Spec spec : SPECS) {
            FUNCTIONS.register(spec.name(), () -> helper -> new Fight(helper, spec).start());
        }
        AimTests.registerFunctions(FUNCTIONS);
        WreckTests.registerFunctions(FUNCTIONS);
        AshenTests.registerFunctions(FUNCTIONS);
        ModuleTests.registerFunctions(FUNCTIONS);
        for (DropSpec drop : DROP_SPECS) {
            FUNCTIONS.register(drop.name() + "_drops", () -> helper -> dropsTest(helper, drop));
        }
        FUNCTIONS.register(modBus);
        modBus.addListener(FightTests::registerTests);
        NeoForge.EVENT_BUS.addListener(FightTests::onDamage);
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        ModuleTests.registerTests(event);
        if (ModuleTests.offRun()) {
            // every module off: only the module check, the fights and landmark tests need their groups on
            return;
        }
        for (Spec spec : SPECS) {
            // one environment each, so every fight runs in its own batch with no other player in reach
            Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(Identifier.fromNamespaceAndPath(MODID, "solo_" + spec.name()));
            ResourceKey<Consumer<GameTestHelper>> fn = ResourceKey.create(Registries.TEST_FUNCTION, Identifier.fromNamespaceAndPath(MODID, spec.name()));
            event.registerTest(Identifier.fromNamespaceAndPath(MODID, spec.name()), data -> new FunctionGameTestInstance(fn, data),
                new TestData<>(env, ARENA, spec.maxTicks(), 0, true));
        }
        AimTests.registerTests(event);
        WreckTests.registerTests(event);
        AshenTests.registerTests(event);
        for (DropSpec drop : DROP_SPECS) {
            String id = drop.name() + "_drops";
            Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(Identifier.fromNamespaceAndPath(MODID, "solo_" + id));
            ResourceKey<Consumer<GameTestHelper>> fn = ResourceKey.create(Registries.TEST_FUNCTION, Identifier.fromNamespaceAndPath(MODID, id));
            event.registerTest(Identifier.fromNamespaceAndPath(MODID, id), data -> new FunctionGameTestInstance(fn, data),
                new TestData<>(env, ARENA, DROP_KILLS * 10 + 100, 0, true));
        }
    }

    static final int DROP_KILLS = 30;

    /** A dungeon mob whose loot must always hold at least one item, and the height it spawns at. */
    record DropSpec(String name, Supplier<? extends EntityType<? extends Mob>> type, double y) {}

    static final List<DropSpec> DROP_SPECS = List.of(
        new DropSpec("rune_wisp", FTEntities.RUNE_WISP, 2.0),
        new DropSpec("gloomshell", FTEntities.GLOOMSHELL, 1.0),
        new DropSpec("chained_thrall", FTEntities.CHAINED_THRALL, 1.0),
        new DropSpec("ash_moth", FTAshenMobs.ASH_MOTH, 2.0),
        new DropSpec("ledge_lurker", FTAshenMobs.LEDGE_LURKER, 1.0),
        new DropSpec("crater_toad", FTAshenMobs.CRATER_TOAD, 1.0),
        new DropSpec("ash_heron", FTAshenMobs.ASH_HERON, 1.0),
        new DropSpec("ash_grazer", FTAshenMobs.ASH_GRAZER, 1.0),
        new DropSpec("ember_beetle", FTAshenMobs.EMBER_BEETLE, 1.0)
    );

    /** A player kills the mob one at a time; every kill must drop at least one item. */
    private static void dropsTest(GameTestHelper helper, DropSpec drop) {
        String id = drop.name() + "_drops";
        ServerLevel level = helper.getLevel();
        level.getServer().setDifficulty(Difficulty.NORMAL, true);
        ServerPlayer player = survivalPlayer(helper, new Vec3(15.5, 1.0, 4.5), drop.name() + "_hunter");
        AABB arena = helper.absoluteAABB(new AABB(0, 0, 0, 31, 16, 31));
        int[] kills = {0};
        for (int i = 0; i < DROP_KILLS; i++) {
            int n = i;
            helper.runAfterDelay(5 + i * 10, () -> {
                Mob mob = helper.spawn(drop.type().get(), new Vec3(15.5, drop.y(), 15.5));
                mob.hurtServer(level, level.damageSources().playerAttack(player), 1000.0F);
            });
            helper.runAfterDelay(5 + i * 10 + 6, () -> {
                List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, arena);
                int count = items.stream().mapToInt(e -> e.getItem().getCount()).sum();
                if (count == 0) {
                    LOG.info("FIGHT FAIL {} :: kill {} dropped nothing", id, n + 1);
                    level.getServer().getPlayerList().remove(player);
                    helper.fail(drop.name() + " kill " + (n + 1) + " dropped nothing");
                    return;
                }
                items.forEach(Entity::discard);
                if (++kills[0] == DROP_KILLS) {
                    LOG.info("FIGHT PASS {} :: {} kills, every one dropped an item", id, DROP_KILLS);
                    level.getServer().getPlayerList().remove(player);
                    helper.killAllEntities();
                    helper.succeed();
                }
            });
        }
    }

    private static void onDamage(LivingDamageEvent.Post event) {
        Fight fight = FIGHTS.get(event.getEntity().getUUID());
        if (fight != null) {
            fight.hurt(event.getSource(), event.getInflictedDamage());
        }
        AimTests.onDamage(event.getEntity(), event.getSource(), event.getInflictedDamage());
    }

    /** A survival player that is in the level like a real one, on a connection that goes nowhere. */
    static ServerPlayer survivalPlayer(GameTestHelper helper, Vec3 at) {
        return survivalPlayer(helper, at, "fight_target");
    }

    static ServerPlayer survivalPlayer(GameTestHelper helper, Vec3 at, String name) {
        ServerLevel level = helper.getLevel();
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), name), false);
        // a subclass, like vanilla's test player, so NeoForge's config sync leaves it alone
        ServerPlayer player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation()) {};
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        // act like a NeoForge client that has every mod channel, so mods syncing to players (Curios) don't throw
        NetworkRegistry.configureMockConnection(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        player.connection.markClientLoaded();
        player.setGameMode(GameType.SURVIVAL);
        player.getAbilities().invulnerable = false;
        player.getAbilities().mayfly = false;
        player.getAbilities().flying = false;
        player.onUpdateAbilities();
        player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200.0);
        player.setHealth(200.0F);
        Vec3 abs = helper.absoluteVec(at);
        player.teleportTo(level, abs.x, abs.y, abs.z, Set.of(), 180.0F, 0.0F, true);
        return player;
    }

    /** One running fight. */
    static final class Fight {
        static final int FIGHT = 0, HURT = 1, KILL = 2, LOOT = 3, DONE = 4;
        final GameTestHelper helper;
        final Spec spec;
        final ServerLevel level;
        ServerPlayer player;
        Mob mob;
        int phase = FIGHT, phaseTicks, tick;
        boolean acquired;
        double startDist, minDist = Double.MAX_VALUE, moved;
        Vec3 mobStart, playerLast, deathAt;
        float damage;
        final Set<String> moves = new LinkedHashSet<>();
        final Set<UUID> bolts = new HashSet<>();
        int raised, thralls;
        // Orrery hurt phase
        int ringsBefore = -1;
        float coreHealthBefore;
        // Chain Warden hurt phase
        float partHealthBefore = -1;
        String deathNote = "";

        Fight(GameTestHelper helper, Spec spec) {
            this.helper = helper;
            this.spec = spec;
            this.level = helper.getLevel();
        }

        void start() {
            this.level.getServer().setDifficulty(Difficulty.NORMAL, true);
            this.player = survivalPlayer(this.helper, new Vec3(15.5, 1.0, 4.5));
            this.playerLast = this.player.position();
            this.mob = this.helper.spawn(this.spec.type().get(), new Vec3(15.5, this.spec.flying() ? 4.0 : 1.0, 21.5));
            this.mob.setPersistenceRequired();
            this.mobStart = this.mob.position();
            this.startDist = this.mob.distanceTo(this.player);
            FIGHTS.put(this.player.getUUID(), this);
            LOG.info("FIGHT START {} hp {} at {} blocks", this.spec.name(), this.mob.getMaxHealth(), String.format("%.1f", this.startDist));
            this.helper.onEachTick(this::tick);
            this.helper.runAfterDelay(this.spec.maxTicks() - 5, () -> {
                if (this.phase != DONE) {
                    String why = this.summary();
                    this.phase = DONE;
                    this.cleanup();
                    LOG.info("FIGHT FAIL {} :: {}", this.spec.name(), why);
                    this.helper.fail("fight did not finish: " + why);
                }
            });
        }

        void hurt(DamageSource source, float amount) {
            if (amount <= 0.0F || this.mob == null) {
                return;
            }
            Entity by = source.getEntity();
            Entity direct = source.getDirectEntity();
            if (by == this.mob) {
                this.damage += amount;
                if (this.mob instanceof CitadelMob c && c.kind == CitadelMob.VOIDSLATE_BEAM_SENTINEL && source.is(DamageTypes.INDIRECT_MAGIC)) {
                    this.moves.add("beam_hit");
                } else if (direct == this.mob) {
                    this.moves.add("melee");
                } else if (direct instanceof RuneBolt) {
                    this.moves.add("bolt_hit");
                }
            }
        }

        private void tick() {
            if (this.phase == DONE) {
                return;
            }
            this.tick++;
            this.phaseTicks++;
            if (this.player.getHealth() < 100.0F) {
                this.player.setHealth(this.player.getMaxHealth());
            }
            switch (this.phase) {
                case FIGHT -> this.fight();
                case HURT -> this.hurtPhase();
                case KILL -> this.kill();
                case LOOT -> this.loot();
                default -> {}
            }
        }

        private AABB arena() {
            return this.helper.absoluteAABB(new AABB(0, 0, 0, 31, 16, 31));
        }

        private void watch() {
            if (!this.mob.isAlive()) {
                return;
            }
            if (this.mob.getTarget() == this.player) {
                this.acquired = true;
            }
            this.minDist = Math.min(this.minDist, this.mob.distanceTo(this.player));
            this.moved = Math.max(this.moved, this.mob.position().distanceTo(this.mobStart));
            if (this.mob instanceof CitadelMob c && c.firing()) {
                this.moves.add("beam_charge");
            }
            for (RuneBolt bolt : this.level.getEntitiesOfClass(RuneBolt.class, this.arena().inflate(8.0))) {
                if (bolt.getOwner() == this.mob && this.bolts.add(bolt.getUUID())) {
                    // an Orrery shard leaves from a ring crystal, well off the core; its own bolts leave from the core
                    double off = bolt.position().distanceTo(this.mob.position().add(0.0, this.mob.getBbHeight() * 0.5, 0.0));
                    this.moves.add(this.mob instanceof CitadelMob c && c.kind == CitadelMob.ORRERY && off > 2.0 ? "shard" : "bolt");
                }
            }
            if (this.player.hasEffect(MobEffects.LEVITATION)) {
                this.moves.add("levitation");
            }
            Vec3 now = this.player.position();
            if (now.distanceTo(this.playerLast) > 1.0 && now.distanceTo(this.mob.position()) < this.playerLast.distanceTo(this.mob.position())) {
                this.moves.add(this.mob instanceof CitadelMob c && c.kind == CitadelMob.CHAIN_WARDEN ? "yank" : "tether");
                LOG.info("FIGHT INFO {} pulled the player {} blocks", this.spec.name(), String.format("%.1f", now.distanceTo(this.playerLast)));
            }
            this.playerLast = now;
            int knights = this.count(FTEntities.HUSK_KNIGHT.get());
            if (knights > 0 && this.mob.getType() != FTEntities.HUSK_KNIGHT.get()) {
                this.raised = Math.max(this.raised, knights);
                this.moves.add("raise");
            }
            if (this.mob.getType() != FTEntities.CHAINED_THRALL.get()) {
                this.thralls = Math.max(this.thralls, this.count(FTEntities.CHAINED_THRALL.get()));
            }
        }

        private int count(EntityType<?> type) {
            return this.level.getEntitiesOfClass(Mob.class, this.arena(), e -> e.getType() == type && e.isAlive()).size();
        }

        private boolean closedIn() {
            return this.minDist < this.startDist - 3.0 || this.moves.contains("bolt") || this.moves.contains("beam_charge");
        }

        private void fight() {
            this.watch();
            if (this.mob instanceof CitadelMob c && c.kind == CitadelMob.CHAIN_WARDEN && this.moves.contains("melee")
                && !this.moves.contains("yank") && this.tick > 220 && this.tick % 40 == 0) {
                // a player backing off: the yank should drag them back in
                Vec3 away = this.helper.absoluteVec(new Vec3(this.tick % 80 == 0 ? 4.5 : 26.5, 1.0, 4.5));
                this.player.teleportTo(away.x, away.y, away.z);
                this.playerLast = this.player.position();
                LOG.info("FIGHT INFO chain_warden player stepped back to {} blocks", String.format("%.1f", this.player.distanceTo(this.mob)));
            }
            if (!this.mob.isAlive()) {
                this.fail("died during the fight phase");
                return;
            }
            if (this.acquired && this.damage > 0.0F && this.closedIn() && this.moved >= 1.0 && this.moves.containsAll(this.spec.fightMoves())) {
                LOG.info("FIGHT INFO {} fight done at tick {}: target, {} damage, closest {}, moved {}, moves {}", this.spec.name(), this.tick,
                    this.damage, String.format("%.1f", this.minDist), String.format("%.1f", this.moved), this.moves);
                this.next(this.spec.hurtMoves().isEmpty() ? KILL : HURT);
            }
        }

        private void hit(Entity what, float amount) {
            this.mob.setInvulnerableTime(0);
            what.setInvulnerableTime(0);
            what.hurtServer(this.level, this.level.damageSources().playerAttack(this.player), amount);
        }

        private void hurtPhase() {
            this.watch();
            CitadelMob c = (CitadelMob) this.mob;
            if (c.kind == CitadelMob.ORRERY) {
                if (this.ringsBefore < 0) {
                    this.ringsBefore = c.rings();
                    this.coreHealthBefore = c.getHealth();
                }
                if (c.rings() > 0) {
                    if (this.phaseTicks % 2 == 0) {
                        this.hit(c, 50.0F);
                    }
                    return;
                }
                if (this.ringsBefore > 0) {
                    this.moves.add("rings_break");
                }
                if (c.getHealth() >= this.coreHealthBefore) {
                    this.moves.add("core_shielded");
                }
                LOG.info("FIGHT INFO orrery rings {} -> 0, core health {} -> {}", this.ringsBefore, this.coreHealthBefore, c.getHealth());
            } else if (c.kind == CitadelMob.CHAIN_WARDEN) {
                if (this.partHealthBefore < 0.0F) {
                    this.partHealthBefore = c.getHealth();
                    Entity part = c.getParts()[3];
                    this.hit(part, 10.0F);
                    if (c.getHealth() < this.partHealthBefore) {
                        this.moves.add("part_hit");
                    }
                    c.setHealth(c.getMaxHealth() * 0.45F);
                    return;
                }
                if (this.thralls > 0) {
                    this.moves.add("call");
                } else if (this.phaseTicks < 60) {
                    return;
                }
                LOG.info("FIGHT INFO chain_warden part hit {} -> {}, thralls called {}", this.partHealthBefore, c.getHealth(), this.thralls);
            }
            if (!this.moves.containsAll(this.spec.hurtMoves())) {
                this.fail("hurt phase moves missing");
                return;
            }
            this.next(KILL);
        }

        private void kill() {
            if (this.mob.isAlive()) {
                if (this.phaseTicks > 200) {
                    this.fail("still alive after 200 ticks of player hits, health " + this.mob.getHealth());
                    return;
                }
                this.deathAt = this.mob.position();
                this.hit(this.mob, 40.0F);
                return;
            }
            this.deathAt = this.mob.position();
            this.next(LOOT);
        }

        private void loot() {
            // experience drops when the death animation ends, 20 ticks after death
            if (this.phaseTicks < 30) {
                return;
            }
            AABB around = new AABB(this.deathAt, this.deathAt).inflate(8.0);
            // Boss bags are left at each taker's feet (Fundamentum boss bags), so the player's spot is searched too.
            AABB feet = this.player != null ? this.player.getBoundingBox().inflate(8.0) : around;
            Set<ItemEntity> seen = new LinkedHashSet<>(this.level.getEntitiesOfClass(ItemEntity.class, around));
            seen.addAll(this.level.getEntitiesOfClass(ItemEntity.class, feet));
            List<String> items = new ArrayList<>();
            boolean bag = false;
            for (ItemEntity item : seen) {
                items.add(item.getItem().getCount() + "x " + item.getItem().getItem());
                bag |= this.bag(item);
            }
            int xp = this.level.getEntitiesOfClass(ExperienceOrb.class, around).stream().mapToInt(ExperienceOrb::getValue).sum();
            this.deathNote = "drops " + items + ", xp " + xp + (this.spec.boss() ? ", bag " + bag : "");
            if (this.spec.boss() && !bag) {
                this.fail("no boss bag; " + this.deathNote);
                return;
            }
            if (items.isEmpty() && xp == 0) {
                this.fail("dropped nothing");
                return;
            }
            this.phase = DONE;
            LOG.info("FIGHT PASS {} :: {} ticks, {}, {}", this.spec.name(), this.tick, this.summary(), this.deathNote);
            this.cleanup();
            this.helper.succeed();
        }

        private boolean bag(ItemEntity item) {
            var it = item.getItem().getItem();
            return it == FTDungeon.RELIQUARY_WARDEN_BAG.get() || it == FTDungeon.ORRERY_BAG.get() || it == FTDungeon.CHAIN_WARDEN_BAG.get();
        }

        private void next(int phase) {
            this.phase = phase;
            this.phaseTicks = 0;
        }

        private void fail(String why) {
            this.phase = DONE;
            String all = why + "; " + this.summary();
            LOG.info("FIGHT FAIL {} :: {}", this.spec.name(), all);
            this.cleanup();
            this.helper.fail(all);
        }

        String summary() {
            Set<String> missing = new LinkedHashSet<>(this.spec.fightMoves());
            missing.addAll(this.spec.hurtMoves());
            missing.removeAll(this.moves);
            return "phase " + this.phase + ", target " + this.acquired + ", damage " + this.damage + ", start " + String.format("%.1f", this.startDist)
                + " closest " + String.format("%.1f", this.minDist) + ", moved " + String.format("%.1f", this.moved) + ", moves " + this.moves
                + ", missing " + missing + ", bolts " + this.bolts.size() + ", knights " + this.raised + ", thralls " + this.thralls
                + (this.mob != null ? ", mob at " + this.helper.relativeVec(this.mob.position()) + " alive " + this.mob.isAlive() : "");
        }

        private void cleanup() {
            if (this.player != null) {
                FIGHTS.remove(this.player.getUUID());
                this.level.getServer().getPlayerList().remove(this.player);
            }
            this.helper.killAllEntities();
        }
    }
}
