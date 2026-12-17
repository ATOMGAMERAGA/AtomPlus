package dev.atomvyn.atomplus.api;

import dev.atomvyn.atomplus.client.perf.FontGeneration;

public final class AtomPlusText {
    private AtomPlusText() {
    }

    //update when cache is invalidated
    public static int generation() {
        return FontGeneration.get();
    }
}
