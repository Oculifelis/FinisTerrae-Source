package dev.finisterrae.phaseh;

import dev.finisterrae.FinisTerrae;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class ShipTemplate {
    public static final String PATH = "/data/finisterrae/ghost_ship/spectral_rotted.txt";
    private static ShipTemplate instance;

    public final List<BlockPos> offsets = new ArrayList<>();
    public final List<BlockState> states = new ArrayList<>();
    /** indices into offsets/states of every soul lantern, bow to stern order of the file */
    public final List<Integer> lanterns = new ArrayList<>();
    public final List<BlockPos> deck = new ArrayList<>();
    public final List<BlockPos> portSide = new ArrayList<>();
    public final List<BlockPos> starboardSide = new ArrayList<>();
    /** Where the hold chest goes once the captain falls: the lowest open cell on the keel floor, under the deck, near midships. */
    public BlockPos hold;
    public int minX, minY, minZ, maxX, maxY, maxZ;

    private ShipTemplate() {}

    public static synchronized ShipTemplate get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    public int size() {
        return this.offsets.size();
    }

    /** The state the ship places at index i, with the first {@code lit} lanterns burning and the rest already out. */
    public BlockState placed(int i, int lit) {
        BlockState s = this.states.get(i);
        int k = this.lanterns.indexOf(i);
        if (k >= 0) {
            return FTPhaseH.SHIP_SOUL_LANTERN.get().defaultBlockState().setValue(LanternBlock.HANGING, s.getValue(LanternBlock.HANGING))
                .setValue(ShipSoulLanternBlock.LIT, k < lit);
        }
        return s;
    }

    private static ShipTemplate load() {
        ShipTemplate t = new ShipTemplate();
        t.minX = t.minY = t.minZ = Integer.MAX_VALUE;
        t.maxX = t.maxY = t.maxZ = Integer.MIN_VALUE;
        try (InputStream in = FinisTerrae.class.getResourceAsStream(PATH)) {
            if (in == null) {
                return t;
            }
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line; (line = r.readLine()) != null; ) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] f = line.split(" ", 4);
                if (f.length < 4) {
                    continue;
                }
                BlockState s;
                try {
                    s = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), f[3], false).blockState();
                } catch (Exception bad) {
                    continue;
                }
                BlockPos p = new BlockPos(Integer.parseInt(f[0]), Integer.parseInt(f[1]), Integer.parseInt(f[2]));
                if (s.is(Blocks.SOUL_LANTERN)) {
                    t.lanterns.add(t.offsets.size());
                }
                t.offsets.add(p);
                t.states.add(s);
                t.minX = Math.min(t.minX, p.getX());
                t.minY = Math.min(t.minY, p.getY());
                t.minZ = Math.min(t.minZ, p.getZ());
                t.maxX = Math.max(t.maxX, p.getX());
                t.maxY = Math.max(t.maxY, p.getY());
                t.maxZ = Math.max(t.maxZ, p.getZ());
            }
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().error("Could not read the ghost ship template", e);
            return t;
        }
        Set<BlockPos> filled = new HashSet<>(t.offsets);
        int sideMin = Integer.MAX_VALUE, sideMax = Integer.MIN_VALUE;
        for (int i = 0; i < t.offsets.size(); i++) {
            BlockPos p = t.offsets.get(i);
            BlockState s = t.states.get(i);
            if (p.getY() >= 0 && p.getY() <= 6 && s.isSolid() && !filled.contains(p.above()) && !filled.contains(p.above(2))) {
                t.deck.add(p.above());
                sideMin = Math.min(sideMin, p.getZ());
                sideMax = Math.max(sideMax, p.getZ());
            }
        }
        for (BlockPos d : t.deck) {
            if (d.getZ() <= sideMin + 1) {
                t.portSide.add(d);
            } else if (d.getZ() >= sideMax - 1) {
                t.starboardSide.add(d);
            }
        }
        t.hold = findHold(t);
        return t;
    }

    private static BlockPos findHold(ShipTemplate t) {
        if (t.offsets.isEmpty()) {
            return null;
        }
        java.util.Map<BlockPos, BlockState> at = new java.util.HashMap<>();
        for (int i = 0; i < t.offsets.size(); i++) {
            at.put(t.offsets.get(i), t.states.get(i));
        }
        int mid = (t.minX + t.maxX) / 2;
        int half = (t.maxX - t.minX) / 2 + 1;
        for (int d = 0; d <= half; d++) {
            for (int x : d == 0 ? new int[] {mid} : new int[] {mid + d, mid - d}) {
                for (int z : new int[] {0, -1, 1}) {
                    for (int y = t.minY + 1; y < 0; y++) {
                        BlockPos p = new BlockPos(x, y, z);
                        BlockState below = at.get(p.below());
                        if (at.containsKey(p) || at.containsKey(p.above()) || below == null || !below.isSolid()) {
                            continue;
                        }
                        for (int up = y + 1; up <= t.maxY; up++) {
                            BlockState s = at.get(new BlockPos(x, up, z));
                            if (s != null && s.isSolid()) {
                                return p;
                            }
                        }
                    }
                }
            }
        }
        return null;
    }
}
