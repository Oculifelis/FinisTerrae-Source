package dev.finisterrae.port;

import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/** Default-returning CompoundTag reads matching the newer getXOr/getCompoundOrEmpty helpers. */
public final class Nbt {
    private Nbt() {}

    public static int intOr(CompoundTag t, String k, int d) { return t.contains(k, Tag.TAG_ANY_NUMERIC) ? t.getInt(k) : d; }
    public static long longOr(CompoundTag t, String k, long d) { return t.contains(k, Tag.TAG_ANY_NUMERIC) ? t.getLong(k) : d; }
    public static float floatOr(CompoundTag t, String k, float d) { return t.contains(k, Tag.TAG_ANY_NUMERIC) ? t.getFloat(k) : d; }
    public static double doubleOr(CompoundTag t, String k, double d) { return t.contains(k, Tag.TAG_ANY_NUMERIC) ? t.getDouble(k) : d; }
    public static boolean booleanOr(CompoundTag t, String k, boolean d) { return t.contains(k, Tag.TAG_ANY_NUMERIC) ? t.getBoolean(k) : d; }
    public static String stringOr(CompoundTag t, String k, String d) { return t.contains(k, Tag.TAG_STRING) ? t.getString(k) : d; }
    public static CompoundTag compoundOrEmpty(CompoundTag t, String k) { return t.getCompound(k); }
    public static ListTag listOrEmpty(CompoundTag t, String k) { return t.contains(k, Tag.TAG_LIST) ? (ListTag) t.get(k) : new ListTag(); }
    public static Optional<CompoundTag> compound(CompoundTag t, String k) { return t.contains(k, Tag.TAG_COMPOUND) ? Optional.of(t.getCompound(k)) : Optional.empty(); }
    public static Optional<Integer> intOpt(CompoundTag t, String k) { return t.contains(k, Tag.TAG_ANY_NUMERIC) ? Optional.of(t.getInt(k)) : Optional.empty(); }
    public static Optional<Long> longOpt(CompoundTag t, String k) { return t.contains(k, Tag.TAG_ANY_NUMERIC) ? Optional.of(t.getLong(k)) : Optional.empty(); }
    public static Optional<String> stringOpt(CompoundTag t, String k) { return t.contains(k, Tag.TAG_STRING) ? Optional.of(t.getString(k)) : Optional.empty(); }
    public static Optional<long[]> longArray(CompoundTag t, String k) { return t.contains(k, Tag.TAG_LONG_ARRAY) ? Optional.of(t.getLongArray(k)) : Optional.empty(); }
    public static Optional<int[]> intArray(CompoundTag t, String k) { return t.contains(k, Tag.TAG_INT_ARRAY) ? Optional.of(t.getIntArray(k)) : Optional.empty(); }
}
