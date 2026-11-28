package com.skyc10.gtnhbiotech.util;

/** Stable phase offset derived from dimension + coordinates, never from load timestamp. */
public final class TickPhase {

    private TickPhase() {}

    public static int phase20(int dimensionId, int x, int y, int z) {
        int hash = dimensionId * 31 + x * 17 + y * 7 + z * 13;
        return Math.floorMod(hash, 20);
    }

    public static int phase100(int dimensionId, int x, int y, int z) {
        int hash = dimensionId * 31 + x * 17 + y * 7 + z * 13;
        return Math.floorMod(hash, 100);
    }
}
