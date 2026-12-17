package dev.atomvyn.atomplus.mixin.client.perf.punchy;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "punchy.client.render.ToolTuning", remap = false)
public class MixinPunchyAnimationMergeCache {
    @Unique
    private static final int ATOMPLUS$SLOTS = 8;
    @Unique
    private static final long ATOMPLUS$REFRESH_NANOS = 250_000_000L;
    @Unique
    private static final List<?>[] atomplus$primary = new List<?>[ATOMPLUS$SLOTS];
    @Unique
    private static final List<?>[] atomplus$defaults = new List<?>[ATOMPLUS$SLOTS];
    @Unique
    private static final int[] atomplus$primarySize = new int[ATOMPLUS$SLOTS];
    @Unique
    private static final int[] atomplus$defaultsSize = new int[ATOMPLUS$SLOTS];
    @Unique
    private static final List<?>[] atomplus$result = new List<?>[ATOMPLUS$SLOTS];
    @Unique
    private static final long[] atomplus$checkedAt = new long[ATOMPLUS$SLOTS];
    @Unique
    private static int atomplus$next;

    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapMethod(method = "mergeAnimationEntries", remap = false, require = 0)
    private static List atomplus$cachedMerge(List primary, List defaults, Operation<List> original) {
        if (primary == null || primary.isEmpty() || defaults == null || defaults.isEmpty() || !RenderSystem.isOnRenderThread()) {
            return original.call(primary, defaults);
        }
        long now = System.nanoTime();
        int primarySize = primary.size();
        int defaultsSize = defaults.size();
        for (int i = 0; i < ATOMPLUS$SLOTS; i++) {
            if (atomplus$primary[i] == primary && atomplus$defaults[i] == defaults
                && atomplus$primarySize[i] == primarySize && atomplus$defaultsSize[i] == defaultsSize
                && now - atomplus$checkedAt[i] < ATOMPLUS$REFRESH_NANOS) {
                return atomplus$result[i];
            }
        }
        List result = original.call(primary, defaults);
        int slot = atomplus$next;
        atomplus$next = (slot + 1) % ATOMPLUS$SLOTS;
        atomplus$primary[slot] = primary;
        atomplus$defaults[slot] = defaults;
        atomplus$primarySize[slot] = primarySize;
        atomplus$defaultsSize[slot] = defaultsSize;
        atomplus$result[slot] = result;
        atomplus$checkedAt[slot] = now;
        return result;
    }
}
