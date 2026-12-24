package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 1.21.8 {
import net.minecraft.client.Minecraft;
import dev.atomvyn.atomplus.client.perf.OcclusionCuller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Leaving a world has to reset it too, or the culler keeps its chunk regions until the next one
@Mixin(Minecraft.class)
public abstract class MixinOcclusionReset {
    @Inject(method = /*? if >= 26.2 {*/"updateLevelInEngines(Lnet/minecraft/client/multiplayer/ClientLevel;Z)V"/*?} else {*//*"setLevel"*//*?}*/, at = @At("TAIL"))
    private void atomplus$resetOcclusion(CallbackInfo ci) {
        OcclusionCuller.reset();
    }
}
//?}
