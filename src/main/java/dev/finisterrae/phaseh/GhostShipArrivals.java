package dev.finisterrae.phaseh;

import net.minecraftforge.event.TickEvent;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.entity.Tuning;
import dev.finisterrae.phasef.wild.GiantPearlBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Rotation;

/**
 * When and where the ghost ship comes: on new moon nights to a player standing on a Drift Isle (server config toggle), and
 * whenever the Spectral Bell is rung at a lit lighthouse. The dock is a spot near the player where the whole ship fits in
 * open air over the void, side-on to the isle with its near hull close to the isle's edge, the bow turned toward the most
 * open void. The deck sits level with the player's feet.
 */
public final class GhostShipArrivals {
    public static final ResourceKey<Biome> DRIFT_ISLES = ResourceKey.create(Registries.BIOME, FinisTerrae.id("drift_isles"));

    /** A template origin and the quarter turns (clockwise from +x) the ship's bow is turned. */
    public record Dock(BlockPos origin, int heading) {}

    private GhostShipArrivals() {}

    public static boolean newMoon(ServerLevel level) {
        long day = Math.floorDiv(dev.finisterrae.port.Port.overworldTime(level), 24000L);
        return Math.floorMod(day, 8L) == 4L;
    }

    static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.level instanceof ServerLevel level) || level.dimension() != Level.END || level.getGameTime() % 200L != 0L) {
            return;
        }
        if (!GhostShipConfig.newMoon() || !newMoon(level) || !GiantPearlBlock.isNight(level)) {
            return;
        }
        long day = Math.floorDiv(dev.finisterrae.port.Port.overworldTime(level), 24000L);
        GhostShipNights nights = GhostShipNights.get(level);
        if (nights.lastNight() == day) {
            return;
        }
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || !level.getBiome(p.blockPosition()).is(DRIFT_ISLES)) {
                continue;
            }
            nights.mark(day);
            if (level.getRandom().nextInt(100) >= GhostShipConfig.newMoonChance() || active(level, p.blockPosition())) {
                return;
            }
            Dock dock = findDock(level, p.blockPosition());
            if (dock != null) {
                GhostShip.sailTo(level, dock);
            }
            return;
        }
    }

    /** A ship is already out within 160 blocks. */
    public static boolean active(ServerLevel level, BlockPos near) {
        return !level.getEntitiesOfClass(GhostShip.class, new net.minecraft.world.phys.AABB(near).inflate(160.0), GhostShip::isAlive).isEmpty();
    }

    /**
     * The best dock near {@code near}, or null. Candidates sit on rings around the player; each is tried with the bow along
     * the isle edge (side-on to the player). A good dock floats over the void with the isle's edge within {@code dock_edge_gap}
     * blocks of its near hull; among those the closest edge wins, then the bow with the most open void ahead. When no spot
     * passes the edge checks, the first spot where the ship fits in open air is used.
     */
    public static Dock findDock(ServerLevel level, BlockPos near) {
        ShipTemplate t = ShipTemplate.get();
        if (t.size() == 0) {
            return null;
        }
        int midX = (t.minX + t.maxX) / 2;
        int halfBeam = Math.max(Math.abs(t.minZ), Math.abs(t.maxZ)) + 1;
        int maxGap = (int) Tuning.get("ghost_ship", "dock_edge_gap", 8.0);
        int[] radii = {(int) Tuning.get("ghost_ship", "dock_min_distance", 14.0), 22, 30, 40};
        Dock fallback = null;
        for (int r : radii) {
            Dock best = null;
            double bestScore = Double.MAX_VALUE;
            for (int a = 0; a < 16; a++) {
                double ang = a * Math.PI / 8.0;
                double ux = -Math.cos(ang), uz = -Math.sin(ang);     // from the candidate toward the player
                BlockPos centre = new BlockPos(near.getX() + (int) Math.round(-ux * r), near.getY() - 1,
                    near.getZ() + (int) Math.round(-uz * r));
                for (int k = 0; k < 4; k++) {
                    Direction bow = rotation(k).rotate(Direction.EAST);
                    if (Math.abs(bow.getStepX() * ux + bow.getStepZ() * uz) > 0.75) {
                        continue;                                // bow pointing at the isle or away from it
                    }
                    BlockPos origin = centre.subtract(new BlockPos(midX, 0, 0).rotate(rotation(k)));
                    boolean edgeOk = overVoid(level, t, origin, k) && edgeGap(level, centre, ux, uz, halfBeam, r) <= maxGap;
                    if (!edgeOk && fallback != null) {
                        continue;
                    }
                    if (!fits(level, t, origin, k)) {
                        continue;
                    }
                    Dock d = new Dock(origin, k);
                    if (!edgeOk) {
                        fallback = d;
                        continue;
                    }
                    double score = edgeGap(level, centre, ux, uz, halfBeam, r) * 100.0 - openAhead(level, centre, bow, midX);
                    if (score < bestScore) {
                        best = d;
                        bestScore = score;
                    }
                }
            }
            if (best != null) {
                return best;
            }
        }
        return fallback;
    }

    public static Rotation rotation(int heading) {
        return switch (Math.floorMod(heading, 4)) {
            case 1 -> Rotation.CLOCKWISE_90;
            case 2 -> Rotation.CLOCKWISE_180;
            case 3 -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    private static boolean fits(ServerLevel level, ShipTemplate t, BlockPos origin, int heading) {
        Rotation rot = rotation(heading);
        for (BlockPos off : t.offsets) {
            BlockPos w = origin.offset(off.rotate(rot));
            if (!level.isLoaded(w) || !level.getBlockState(w).isAir()) {
                return false;
            }
        }
        return true;
    }

    /** At most a quarter of the ship's footprint (sampled every third column) has ground within 24 blocks under the keel. */
    static boolean overVoid(ServerLevel level, ShipTemplate t, BlockPos origin, int heading) {
        Rotation rot = rotation(heading);
        int cols = 0, solid = 0;
        for (int x = t.minX; x <= t.maxX; x += 3) {
            for (int z = t.minZ; z <= t.maxZ; z += 3) {
                BlockPos top = origin.offset(new BlockPos(x, t.minY - 1, z).rotate(rot));
                if (!level.isLoaded(top)) {
                    return false;
                }
                cols++;
                for (int dy = 0; dy < 24; dy++) {
                    if (!level.getBlockState(top.below(dy)).isAir()) {
                        solid++;
                        break;
                    }
                }
            }
        }
        return cols > 0 && solid * 4 <= cols;
    }

    /** Blocks of open air between the near hull and the first isle ground walking toward the player, or a large number. */
    static int edgeGap(ServerLevel level, BlockPos centre, double ux, double uz, int halfBeam, int r) {
        for (int d = halfBeam; d <= r; d++) {
            int x = centre.getX() + (int) Math.round(ux * d), z = centre.getZ() + (int) Math.round(uz * d);
            for (int dy = -4; dy <= 2; dy++) {
                BlockPos p = new BlockPos(x, centre.getY() + dy, z);
                if (level.isLoaded(p) && !level.getBlockState(p).isAir()) {
                    return d - halfBeam;
                }
            }
        }
        return Integer.MAX_VALUE / 4;
    }

    /** Open air columns over 32 blocks past the bow, so the ship turns its bow to the open void. */
    private static int openAhead(ServerLevel level, BlockPos centre, Direction bow, int midX) {
        int open = 0;
        for (int d = midX + 2; d < midX + 34; d += 2) {
            BlockPos p = centre.relative(bow, d);
            boolean clear = true;
            for (int dy = -8; dy <= 8 && clear; dy += 2) {
                clear = level.getBlockState(p.above(dy)).isAir();
            }
            if (clear) {
                open++;
            }
        }
        return open;
    }
}
