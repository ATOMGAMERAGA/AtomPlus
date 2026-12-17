package dev.atomvyn.atomplus.mixin.client.perf.lambdynlights;

import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "dev.lambdaurora.lambdynlights.engine.source.ParticleLightSourceBehavior", remap = false)
public interface ParticleLightSourceInvoker {
    @Invoker(value = "doTickParticle", remap = false)
    static void atomplus$doTickParticle(Particle particle) {
        throw new AssertionError();
    }
}
