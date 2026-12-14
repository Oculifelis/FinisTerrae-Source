package dev.finisterrae.ashen.mob;

/** One synced number the client models play: a lunge, a puff, a flight; 0 at rest, up to 1 at full. */
public interface AshenPose {
    float pose(float partialTick);

    /** Which body the mob was born with, for mobs that come in more than one (0 for the rest). */
    default int variant() {
        return 0;
    }

    /** A part the model shows or hides: the grazer's back grass, the beetle's ember ball. */
    default boolean part() {
        return true;
    }
}
