package dev.atomvyn.atomplus.api;

import dev.atomvyn.atomplus.client.AtomPlusConstants;

public final class AtomPlusFramerate {
    private AtomPlusFramerate() {
    }

    /** The framerate limit at and above which AtomPlus treats the limit as unlimited, in place of vanilla's 260. */
    public static int unlimitedCutoff() {
        return AtomPlusConstants.UNLIMITED_FRAMERATE_CUTOFF;
    }
}
