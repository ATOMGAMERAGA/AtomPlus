package dev.atomvyn.atomplus.mixin.client.perf.punchy;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "punchy.compat.IrisShaderPackCompat", remap = false)
public class MixinPunchyIrisShaderPackCache {
    @Unique
    private static final long ATOMPLUS$REFRESH_NANOS = 50_000_000L;
    @Unique
    private static long atomplus$checkedAt;
    @Unique
    private static boolean atomplus$hasValue;
    @Unique
    private static boolean atomplus$shaderPackInUse;

    @WrapMethod(method = "isShaderPackInUse", remap = false, require = 0)
    private static boolean atomplus$cachedShaderPackInUse(Operation<Boolean> original) {
        long now = System.nanoTime();
        if (!atomplus$hasValue || now - atomplus$checkedAt >= ATOMPLUS$REFRESH_NANOS) {
            atomplus$shaderPackInUse = original.call();
            atomplus$checkedAt = now;
            atomplus$hasValue = true;
        }
        return atomplus$shaderPackInUse;
    }
}
