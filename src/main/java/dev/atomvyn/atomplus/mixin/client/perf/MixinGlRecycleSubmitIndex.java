package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import dev.atomvyn.atomplus.client.perf.RecyclePolling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlCommandEncoder")
public class MixinGlRecycleSubmitIndex {
    @Shadow
    private long currentSubmitIndex;

    @Inject(method = "submit", at = @At("TAIL"))
    private void atomplus$recordSubmitIndex(CallbackInfo ci) {
        RecyclePolling.glSubmitIndex = this.currentSubmitIndex;
    }
}
//?}
