package dev.finisterrae.phasef.wild;

import net.minecraftforge.event.TickEvent;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

/**
 * Keeps every loaded giant clam in step with the day. Each tick it reads the overworld clock once per level; when dusk or
 * dawn passes it queues every loaded clam and starts them a few per tick over about a second, so no single tick moves them
 * all, and it settles each move when its time is up. A clam whose chunk loads
 * later is snapped to the right state once, without moving. Clams register themselves through their core block entity.
 */
public final class ClamWatcher {
    private static final Map<ServerLevel, Watch> WATCHES = new IdentityHashMap<>();
    /** Time spent in the watcher, for the tick-cost test. */
    public static long nanos, ticks;
    /** Most clams started in one tick since the last reset, for the tick-cost test. */
    public static int maxStarts;
    /** Ticks a dusk or dawn flip is spread over. */
    static final int SPREAD_TICKS = 20;

    private ClamWatcher() {}

    private static final class Watch {
        final Set<BlockPos> cores = new HashSet<>();
        final ArrayDeque<BlockPos> sync = new ArrayDeque<>();
        final Map<BlockPos, Long> finish = new HashMap<>();
        final ArrayDeque<BlockPos> flip = new ArrayDeque<>();
        int perTick = 1;
        Boolean night;
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(ClamWatcher::tick);
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> WATCHES.clear());
    }

    static void add(ServerLevel level, BlockPos pos) {
        Watch w = WATCHES.computeIfAbsent(level, l -> new Watch());
        BlockPos p = pos.immutable();
        w.cores.add(p);
        w.sync.add(p);
    }

    static void remove(ServerLevel level, BlockPos pos) {
        Watch w = WATCHES.get(level);
        if (w != null) {
            w.cores.remove(pos);
            w.finish.remove(pos);
        }
    }

    /** How many clams are loaded in this level. */
    public static int loaded(ServerLevel level) {
        Watch w = WATCHES.get(level);
        return w == null ? 0 : w.cores.size();
    }

    private static boolean ready(ServerLevel level, BlockPos core, int size) {
        int r = ClamMotion.reach(size);
        return level.hasChunksAt(core.offset(-r, 0, -r), core.offset(r, 0, r));
    }

    private static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.level instanceof ServerLevel level)) {
            return;
        }
        Watch w = WATCHES.get(level);
        if (w == null || w.cores.isEmpty()) {
            return;
        }
        long t0 = System.nanoTime();
        long now = level.getGameTime();
        boolean night = GiantPearlBlock.isNight(level);
        if (!w.finish.isEmpty()) {
            Iterator<Map.Entry<BlockPos, Long>> it = w.finish.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<BlockPos, Long> e = it.next();
                if (e.getValue() <= now) {
                    it.remove();
                    BlockState s = level.getBlockState(e.getKey());
                    if (s.getBlock() instanceof GiantPearlBlock && s.getValue(GiantPearlBlock.CORE)
                        && level.getBlockEntity(e.getKey()) instanceof ClamCoreBlockEntity be) {
                        ClamMotion.settle(level, e.getKey(), be.opening);
                    }
                }
            }
        }
        if (!w.sync.isEmpty() && now % 10 == 0) {
            int n = w.sync.size();
            for (int i = 0; i < n; i++) {
                BlockPos p = w.sync.poll();
                if (!w.cores.contains(p)) {
                    continue;
                }
                BlockState s = level.getBlockState(p);
                if (!(s.getBlock() instanceof GiantPearlBlock) || !s.getValue(GiantPearlBlock.CORE)) {
                    continue;
                }
                if (!ready(level, p, s.getValue(GiantPearlBlock.SIZE))) {
                    w.sync.add(p);
                } else if (s.getValue(GiantPearlBlock.MOVING) && level.getBlockEntity(p) instanceof ClamCoreBlockEntity be) {
                    w.finish.put(p, Math.max(now, be.start + ClamShape.MOVE_TICKS));
                } else if (s.getValue(GiantPearlBlock.OPEN) != night) {
                    ClamMotion.settle(level, p, night);
                }
            }
        }
        if (w.night == null) {
            w.night = night;
        } else if (w.night != night) {
            w.night = night;
            w.flip.clear();
            w.flip.addAll(w.cores);
            w.perTick = Math.max(1, (w.flip.size() + SPREAD_TICKS - 1) / SPREAD_TICKS);
        }
        if (!w.flip.isEmpty()) {
            int started = 0;
            for (int i = 0; i < w.perTick && !w.flip.isEmpty(); i++) {
                if (flip(level, w, w.flip.poll(), night, now)) {
                    started++;
                }
            }
            maxStarts = Math.max(maxStarts, started);
        }
        nanos += System.nanoTime() - t0;
        ticks++;
    }

    /** Moves one clam toward the given state; true when it started moving. */
    private static boolean flip(ServerLevel level, Watch w, BlockPos p, boolean night, long now) {
        if (!w.cores.contains(p)) {
            return false;
        }
        BlockState s = level.getBlockState(p);
        if (!(s.getBlock() instanceof GiantPearlBlock) || !s.getValue(GiantPearlBlock.CORE)) {
            return false;
        }
        if (!ready(level, p, s.getValue(GiantPearlBlock.SIZE))) {
            w.sync.add(p);
            return false;
        }
        if (s.getValue(GiantPearlBlock.MOVING) && level.getBlockEntity(p) instanceof ClamCoreBlockEntity be) {
            w.finish.remove(p);
            ClamMotion.settle(level, p, be.opening);
            s = level.getBlockState(p);
        }
        if (s.getValue(GiantPearlBlock.OPEN) != night) {
            ClamMotion.begin(level, p, night);
            w.finish.put(p, now + ClamShape.MOVE_TICKS);
            return true;
        }
        return false;
    }
}
