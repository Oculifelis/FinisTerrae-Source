package dev.finisterrae.world;

import java.util.List;

/** Added to the End's biome source by a mixin: holds the slices placed at server start. */
public interface EndSliced {
    void finisterrae$setSlices(List<EndSlices.Slice> slices);

    List<EndSlices.Slice> finisterrae$slices();
}
