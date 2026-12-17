package dev.atomvyn.atomplus.client.perf;

import net.minecraft.client.gui.screens.Overlay;
import org.jetbrains.annotations.Nullable;

public interface HiddenReloadOverlay {
    boolean atomplus$passesInput();

    static @Nullable Overlay forInput(@Nullable Overlay overlay) {
        return overlay instanceof HiddenReloadOverlay hidden && hidden.atomplus$passesInput() ? null : overlay;
    }
}
