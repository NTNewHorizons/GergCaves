package com.ntnewhorizons.gergcaves.world;

import com.ntnewhorizons.gergcaves.Config;

final class CaveLava {

    // Vanilla's digBlock places lava below this y. It's only used for that check.
    private static final int VANILLA_LAVA_LEVEL = 10;

    private CaveLava() {}

    /** Whether a carved block should become lava. */
    static boolean isLava(int index) {
        return (index & 255) < Config.caveLavaLevel;
    }

    /**
     * The y to pass to vanilla's digBlock to get lava at the configured level. Uses the block index because the y that
     * vanilla passes is off by one.
     */
    static int digHeight(int index) {
        return isLava(index) ? VANILLA_LAVA_LEVEL - 1 : VANILLA_LAVA_LEVEL;
    }
}
