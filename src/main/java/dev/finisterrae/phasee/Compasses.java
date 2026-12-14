package dev.finisterrae.phasee;

import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import java.util.Comparator;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import dev.finisterrae.port.Attachments;
import dev.finisterrae.port.ValueIOSerializable;
import org.jetbrains.annotations.Nullable;

/**
 * Shard Compass rules and targets, read from data/&lt;ns&gt;/finisterrae/compass_rules/compass.json: "witness_range" (players
 * this close to a rift when it closes remember it) and "refresh_ticks" (how often a compass looks again). A compass points
 * at the nearest open rift in its holder's dimension, else at the last rift that player saw closed there. The target is
 * written as an untracked lodestone_tracker component, so the item model turns like a lodestone compass.
 */
public final class Compasses {
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("compass_rules"), "finisterrae/compass_rules");
    public static final ResourceLocation RULES = FinisTerrae.id("compass");
    public static final Attachments.Type<Last> LAST = Attachments.register("last_closed_rift", Last::new);

    private Compasses() {}

    /** Loads the class at mod setup so the data table and attachment register in time. */
    static void init() {
    }

    public static double witnessRange() {
        return Math.max(0.0, TABLE.number(RULES, "witness_range", 32));
    }

    public static int refreshTicks() {
        return Math.max(1, (int) TABLE.number(RULES, "refresh_ticks", 10));
    }

    /** The last rift this player saw closed, in any dimension, or null. */
    public static @Nullable GlobalPos lastClosed(Player p) {
        return Attachments.get(p, LAST).pos;
    }

    public static void setLastClosed(Player p, @Nullable GlobalPos pos) {
        Attachments.get(p, LAST).pos = pos;
    }

    /** Called as a rift closes: every player within witness_range remembers it. */
    static void witness(ServerLevel level, Rift rift) {
        double r = witnessRange();
        GlobalPos pos = GlobalPos.of(level.dimension(), rift.blockPosition());
        for (Player p : level.players()) {
            if (!p.isSpectator() && p.distanceToSqr(rift) <= r * r) {
                setLastClosed(p, pos);
            }
        }
    }

    /** The nearest open rift in the player's dimension, else the last one closed there, else null. */
    public static @Nullable GlobalPos target(ServerLevel level, Player p) {
        Optional<? extends Rift> open = level.getEntities(FTPhaseE.RIFT.get(), r -> r.isAlive() && r.ended() == null).stream()
            .min(Comparator.comparingDouble(r -> r.distanceToSqr(p)));
        if (open.isPresent()) {
            return GlobalPos.of(level.dimension(), open.get().blockPosition());
        }
        GlobalPos last = lastClosed(p);
        return last != null && last.dimension() == level.dimension() ? last : null;
    }

    /** Points the stack at {@code pos} (or clears it), changing the component only when the target moved. */
    public static void point(ItemStack stack, @Nullable GlobalPos pos) {
        Optional<GlobalPos> old = Optional.ofNullable(dev.finisterrae.port.Stacks.lodestone(stack));
        if (old.equals(Optional.ofNullable(pos))) {
            return;
        }
        if (pos == null) {
            dev.finisterrae.port.Stacks.setLodestone(stack, null);
        } else {
            dev.finisterrae.port.Stacks.setLodestone(stack, pos);
        }
    }

    /** Where a player last saw a rift close. */
    public static final class Last implements ValueIOSerializable {
        @Nullable GlobalPos pos;

        @Override
        public void serialize(ValueOutput output) {
            output.storeNullable("pos", GlobalPos.CODEC, this.pos);
        }

        @Override
        public void deserialize(ValueInput input) {
            this.pos = input.read("pos", GlobalPos.CODEC).orElse(null);
        }
    }
}
