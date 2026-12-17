package dev.atomvyn.atomplus.mixin.client.perf.lambdynlights;

import net.minecraft.client.particle.ParticleEngine;
import dev.atomvyn.atomplus.client.perf.ParticleLightBatch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public abstract class MixinParticleLightDrain {
    @Inject(method = "tick", at = @At("RETURN"))
    private void atomplus$drainParticleLights(CallbackInfo ci) {
        if (ParticleLightBatch.ticksSettled())
            ParticleLightBatch.drain();
    }

    @Inject(method = "setLevel", at = @At("HEAD"))
    private void atomplus$dropStaleParticleLights(CallbackInfo ci) {
        ParticleLightBatch.drainOverflow();
    }
}
