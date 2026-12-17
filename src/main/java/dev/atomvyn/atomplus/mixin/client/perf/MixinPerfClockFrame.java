package dev.atomvyn.atomplus.mixin.client.perf;

import net.minecraft.client.renderer.GameRenderer;
import dev.atomvyn.atomplus.client.perf.PerfClock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class MixinPerfClockFrame {
    @Inject(method = "render", at = @At("HEAD"))
    private void atomplus$advancePerfFrame(CallbackInfo ci) {
        PerfClock.frame++;
    }
}
