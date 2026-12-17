package dev.atomvyn.atomplus.mixin.client.perf;

import dev.atomvyn.atomplus.client.AtomPlusToggles;

//? if < 26.1 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.atomvyn.atomplus.client.perf.PreciseFrameLimiter;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RenderSystem.class)
public abstract class MixinPreciseFrameLimiter {
    @WrapMethod(method = "limitDisplayFPS")
    private static void atomplus$preciseLimit(int fps, Operation<Void> original) {
        if (AtomPlusToggles.preciseFrameLimiter && fps > 0) {
            PreciseFrameLimiter.limit(fps);
        } else {
            original.call(fps);
        }
    }
}
*///?}
