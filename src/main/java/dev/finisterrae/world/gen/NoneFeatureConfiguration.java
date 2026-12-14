package dev.finisterrae.world.gen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

/** Settings for a feature that takes none. */
public final class NoneFeatureConfiguration implements FeatureConfiguration {
    public static final NoneFeatureConfiguration INSTANCE = new NoneFeatureConfiguration();
    public static final Codec<NoneFeatureConfiguration> CODEC = MapCodec.unit(INSTANCE).codec();

    private NoneFeatureConfiguration() {
    }
}
