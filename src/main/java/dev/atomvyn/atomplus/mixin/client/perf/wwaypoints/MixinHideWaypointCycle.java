package dev.atomvyn.atomplus.mixin.client.perf.wwaypoints;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Arrays;

@Pseudo
@Mixin(targets = "com.wwaypoints.client.HideWaypointCycle", remap = false)
public class MixinHideWaypointCycle {
    @Unique
    private static int[] atomplus$lastRaw;
    @Unique
    private static int atomplus$lastLegacy;
    @Unique
    private static int[] atomplus$lastCycle;

    @WrapOperation(method = "activeThreshold", at = @At(value = "INVOKE", target = "Lcom/wwaypoints/client/HideWaypointCycle;normalize([II)[I"), remap = false)
    private static int[] atomplus$reuseCycle(int[] raw, int legacy, Operation<int[]> original) {
        if (atomplus$lastCycle != null && legacy == atomplus$lastLegacy && Arrays.equals(raw, atomplus$lastRaw)) return atomplus$lastCycle;
        atomplus$lastRaw = raw == null ? null : raw.clone();
        atomplus$lastLegacy = legacy;
        return atomplus$lastCycle = original.call(raw, legacy);
    }
}
