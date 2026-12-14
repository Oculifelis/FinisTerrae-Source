package dev.finisterrae.gametest;

import dev.finisterrae.entity.CitadelMob;
import dev.finisterrae.entity.RuneBolt;
import dev.finisterrae.registry.FTEntities;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * How the three minibosses aim their special moves (tether, yank, shards). Each boss is pinned in place so the geometry
 * stays fixed. Three cases per boss:
 * <ul>
 *   <li>walled: the target stands sealed in a stone cell; nothing reaches it, it is never pulled or shot</li>
 *   <li>bystander: a second player nearer the boss than the target is never pulled or hit, while the target is</li>
 *   <li>close: a second player at 10 blocks stays untargeted; once within 4 blocks the boss switches to them</li>
 * </ul>
 * Every result line starts with AIM.
 */
final class AimTests {
    private AimTests() {}

    enum Case { WALLED, BYSTANDER, CLOSE }

    record Spec(String boss, Supplier<? extends EntityType<? extends CitadelMob>> type) {}

    static final List<Spec> BOSSES = List.of(
        new Spec("reliquary_warden", FTEntities.RELIQUARY_WARDEN),
        new Spec("orrery", FTEntities.ORRERY),
        new Spec("chain_warden", FTEntities.CHAIN_WARDEN)
    );

    static final Identifier PIN = Identifier.fromNamespaceAndPath(FightTests.MODID, "aim_test_pin");
    static final Vec3 BOSS_AT = new Vec3(15.5, 4.0, 21.5);
    static final int MAX_TICKS = 700;

    /** Live aim tests by player id, so the damage listener can credit hits. */
    static final Map<UUID, Aim> LIVE = new ConcurrentHashMap<>();

    static String name(Spec spec, Case c) {
        return "aim_" + c.name().toLowerCase() + "_" + spec.boss();
    }

    static void registerFunctions(DeferredRegister<Consumer<GameTestHelper>> functions) {
        for (Spec spec : BOSSES) {
            for (Case c : Case.values()) {
                functions.register(name(spec, c), () -> helper -> new Aim(helper, spec, c).start());
            }
        }
    }

    static void registerTests(RegisterGameTestsEvent event) {
        for (Spec spec : BOSSES) {
            for (Case c : Case.values()) {
                String name = name(spec, c);
                Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(Identifier.fromNamespaceAndPath(FightTests.MODID, "solo_" + name));
                ResourceKey<Consumer<GameTestHelper>> fn = ResourceKey.create(Registries.TEST_FUNCTION, Identifier.fromNamespaceAndPath(FightTests.MODID, name));
                event.registerTest(Identifier.fromNamespaceAndPath(FightTests.MODID, name), data -> new FunctionGameTestInstance(fn, data),
                    new TestData<>(env, FightTests.ARENA, MAX_TICKS, 0, true));
            }
        }
    }

    static void onDamage(Entity hurt, DamageSource source, float amount) {
        Aim aim = LIVE.get(hurt.getUUID());
        if (aim != null && amount > 0.0F && source.getEntity() == aim.boss) {
            if (hurt == aim.target) {
                aim.targetHit = true;
            } else {
                aim.otherHit = true;
            }
        }
    }

    static final class Aim {
        final GameTestHelper helper;
        final Spec spec;
        final Case c;
        final ServerLevel level;
        CitadelMob boss;
        ServerPlayer target, other;
        Vec3 targetLast, otherLast;
        boolean targetHit, otherHit, targetPulled, otherPulled, done;
        int tick, shardsAtTarget, shardsAtOther, bolts, phaseTick;
        final Set<UUID> seen = new HashSet<>();

        Aim(GameTestHelper helper, Spec spec, Case c) {
            this.helper = helper;
            this.spec = spec;
            this.c = c;
            this.level = helper.getLevel();
        }

        void start() {
            this.level.getServer().setDifficulty(Difficulty.NORMAL, true);
            this.boss = this.helper.spawn(this.spec.type().get(), BOSS_AT);
            this.boss.setPersistenceRequired();
            // pin the boss so distances and sight lines stay as placed
            this.boss.getAttribute(Attributes.MOVEMENT_SPEED).addTransientModifier(new AttributeModifier(PIN, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            this.boss.getAttribute(Attributes.FLYING_SPEED).addTransientModifier(new AttributeModifier(PIN, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            switch (this.c) {
                case WALLED -> {
                    // a sealed stone cell around the target's two-block column
                    for (int x = 14; x <= 16; x++) {
                        for (int y = 1; y <= 3; y++) {
                            for (int z = 3; z <= 5; z++) {
                                if (!(x == 15 && z == 4 && y < 3)) {
                                    this.helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
                                }
                            }
                        }
                    }
                    this.target = this.player(new Vec3(15.5, 1.0, 4.5), "aim_target");
                }
                case BYSTANDER -> {
                    // the bystander stands nearer the boss than the target, off the line between them
                    this.target = this.player(new Vec3(15.5, 1.0, 4.5), "aim_target");
                    this.other = this.player(new Vec3(5.5, 1.0, 23.5), "aim_bystander");
                }
                case CLOSE -> {
                    // the target is nearest at first, so the boss's own targeting takes it; the other waits at 10 blocks
                    this.target = this.player(new Vec3(15.5, 1.0, 15.0), "aim_target");
                    this.other = this.player(new Vec3(6.0, 1.0, 21.5), "aim_close");
                }
            }
            this.targetLast = this.target.position();
            this.otherLast = this.other == null ? null : this.other.position();
            if (this.c != Case.CLOSE) {
                this.boss.setTarget(this.target);
            }
            FightTests.LOG.info("AIM START {} target at {} blocks{}", this.name(), String.format("%.1f", this.boss.distanceTo(this.target)),
                this.other == null ? "" : ", other at " + String.format("%.1f", this.boss.distanceTo(this.other)) + " blocks");
            this.helper.onEachTick(this::tick);
            this.helper.runAfterDelay(MAX_TICKS - 5, () -> {
                if (!this.done) {
                    this.fail("timed out");
                }
            });
        }

        String name() {
            return AimTests.name(this.spec, this.c);
        }

        ServerPlayer player(Vec3 at, String name) {
            ServerPlayer p = FightTests.survivalPlayer(this.helper, at, name);
            LIVE.put(p.getUUID(), this);
            return p;
        }

        private void tick() {
            if (this.done) {
                return;
            }
            this.tick++;
            this.phaseTick++;
            for (ServerPlayer p : new ServerPlayer[] {this.target, this.other}) {
                if (p != null && p.getHealth() < 100.0F) {
                    p.setHealth(p.getMaxHealth());
                }
            }
            if (this.c != Case.CLOSE) {
                // the premise of these cases: the boss has this player as its target the whole time
                this.boss.setTarget(this.target);
            }
            this.watch();
            switch (this.c) {
                case WALLED -> this.walled();
                case BYSTANDER -> this.bystander();
                case CLOSE -> this.close();
            }
        }

        private void watch() {
            if (moved(this.target, this.targetLast)) {
                this.targetPulled = true;
            }
            this.targetLast = this.target.position();
            if (this.other != null) {
                if (moved(this.other, this.otherLast)) {
                    this.otherPulled = true;
                }
                this.otherLast = this.other.position();
            }
            for (RuneBolt bolt : this.level.getEntitiesOfClass(RuneBolt.class, this.boss.getBoundingBox().inflate(40.0))) {
                if (bolt.getOwner() == this.boss && this.seen.add(bolt.getUUID())) {
                    this.bolts++;
                    double off = bolt.position().distanceTo(this.boss.position().add(0.0, this.boss.getBbHeight() * 0.5, 0.0));
                    if (this.boss.kind == CitadelMob.ORRERY && off > 2.0) {
                        // a ring shard: credit whoever it flies toward
                        Vec3 toward = bolt.getDeltaMovement();
                        if (this.other != null && toward.lengthSqr() > 1.0E-6
                            && toward.normalize().dot(this.other.position().subtract(bolt.position()).normalize())
                            > toward.normalize().dot(this.target.position().subtract(bolt.position()).normalize())) {
                            this.shardsAtOther++;
                        } else {
                            this.shardsAtTarget++;
                        }
                    }
                }
            }
        }

        private static boolean moved(ServerPlayer p, Vec3 last) {
            return p.position().distanceTo(last) > 1.0;
        }

        /** Longer than every move's interval: nothing may reach the sealed-in target. */
        private void walled() {
            if (this.targetPulled || this.targetHit || this.bolts > 0) {
                this.fail("the walled-in target was reached");
                return;
            }
            if (this.tick >= 320) {
                this.pass();
            }
        }

        /** Runs until the target has felt the special move; the bystander must never be pulled or hit. */
        private void bystander() {
            if (this.otherPulled || this.otherHit || this.shardsAtOther > 0) {
                this.fail("the bystander was pulled or hit");
                return;
            }
            boolean special = this.boss.kind == CitadelMob.ORRERY ? this.shardsAtTarget > 0 && this.targetHit : this.targetPulled;
            if (special && this.tick >= 100) {
                this.pass();
            }
        }

        private int closePhase;

        /** Waits for the boss to take its target, holds the other player at 10 blocks, then walks them within 4. */
        private void close() {
            if (this.closePhase == 0) {
                if (this.boss.getTarget() == this.target) {
                    this.closePhase = 1;
                    this.phaseTick = 0;
                } else if (this.tick > 200) {
                    this.fail("the boss never took its first target");
                }
                return;
            }
            if (this.closePhase == 1) {
                if (this.boss.getTarget() != this.target) {
                    this.fail("the boss left its target for the player at 10 blocks");
                    return;
                }
                if (this.otherPulled || this.otherHit || this.shardsAtOther > 0) {
                    this.fail("the player at 10 blocks was pulled or hit");
                    return;
                }
                if (this.phaseTick >= 120) {
                    Vec3 near = this.helper.absoluteVec(new Vec3(13.5, 1.0, 21.5));
                    this.other.teleportTo(near.x, near.y, near.z);
                    this.otherLast = this.other.position();
                    FightTests.LOG.info("AIM INFO {} other player stepped in to {} blocks", this.name(), String.format("%.1f", this.boss.distanceTo(this.other)));
                    this.closePhase = 2;
                    this.phaseTick = 0;
                }
                return;
            }
            if (this.boss.getTarget() == this.other) {
                this.pass();
            } else if (this.phaseTick > 10) {
                this.fail("the boss did not turn on the player within 4 blocks");
            }
        }

        private String summary() {
            return "tick " + this.tick + ", target pulled " + this.targetPulled + " hit " + this.targetHit
                + (this.other == null ? "" : ", other pulled " + this.otherPulled + " hit " + this.otherHit
                    + " at " + String.format("%.1f", this.boss.distanceTo(this.other)))
                + ", bolts " + this.bolts + ", shards at target " + this.shardsAtTarget + " at other " + this.shardsAtOther
                + ", boss target " + (this.boss.getTarget() == null ? "none" : this.boss.getTarget() == this.target ? "target" : "other")
                + ", boss moved " + String.format("%.1f", this.boss.position().distanceTo(this.helper.absoluteVec(BOSS_AT)));
        }

        private void pass() {
            this.done = true;
            FightTests.LOG.info("AIM PASS {} :: {}", this.name(), this.summary());
            this.cleanup();
            this.helper.succeed();
        }

        private void fail(String why) {
            this.done = true;
            String all = why + "; " + this.summary();
            FightTests.LOG.info("AIM FAIL {} :: {}", this.name(), all);
            this.cleanup();
            this.helper.fail(all);
        }

        private void cleanup() {
            for (ServerPlayer p : new ServerPlayer[] {this.target, this.other}) {
                if (p != null) {
                    LIVE.remove(p.getUUID());
                    this.level.getServer().getPlayerList().remove(p);
                }
            }
            this.helper.killAllEntities();
        }
    }
}
