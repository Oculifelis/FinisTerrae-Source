package dev.finisterrae.port;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.List;
import java.util.function.Function;

/** Codec helpers missing from this version's DataFixerUpper. */
public final class Codecs {
    private Codecs() {}

    /** A list codec that refuses lists shorter than min or longer than max. */
    public static <A> Codec<List<A>> sizedList(Codec<A> element, int min, int max) {
        Function<List<A>, DataResult<List<A>>> check = l -> l.size() < min || l.size() > max
            ? DataResult.error(() -> "list of " + l.size() + " entries, expected " + min + " to " + max)
            : DataResult.success(l);
        return element.listOf().flatXmap(check, check);
    }

    /** A codec that refuses values the check turns into an error. */
    public static <A> Codec<A> validate(Codec<A> codec, Function<A, DataResult<A>> check) {
        return codec.flatXmap(check, check);
    }
}
