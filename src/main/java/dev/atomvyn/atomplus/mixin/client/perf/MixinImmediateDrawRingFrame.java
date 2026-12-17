package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.8 && < 26.2 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import dev.atomvyn.atomplus.client.perf.ImmediateDrawRing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderSystem.class)
public abstract class MixinImmediateDrawRingFrame {
    @Inject(method = "flipFrame", at = @At("HEAD"), order = 900)
    private static void atomplus$endImmediateFrame(CallbackInfo ci) {
        ImmediateDrawRing.endFrame();
    }
}
*///?}
