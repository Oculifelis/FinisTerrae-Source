package dev.finisterrae.phasef.client;

final class CliffLichenTables {
    static final int VARIANTS = 16;
    static final int LAYOUTS = 4;
    static final int PALETTES = 4;
    static final int SHAPES = 5;
    /** Bridge shape for [stacked, side by side], indexed first * VARIANTS + second (first = upper or left). */
    private static final String[] SHAPE = {
        "3111311331113133313131133313333330303313333333333031311333133333"
            + "2222222222222222222222222222222222222222222222222222222222222222"
            + "1141144111411114111111111111111111311341113111331111101111111111"
            + "1131133213311133313133331331313311414431411111444141443141114144",
        "2222222223022222433232244324342223323222330333222222222223142422"
            + "2322222333033322000000030000000000000000010000002332322333033322"
            + "2112122221221222211111121121111122222222222222222222222222222222"
            + "1111111112111111422222242314244242202224220424421111111112111111",
    };

    private CliffLichenTables() {}

    static int shape(int horizontal, int first, int second) {
        return SHAPE[horizontal].charAt(first * VARIANTS + second) - '0';
    }
}
