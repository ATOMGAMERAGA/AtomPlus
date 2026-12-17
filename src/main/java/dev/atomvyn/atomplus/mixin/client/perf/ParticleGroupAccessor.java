package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.10 {
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Queue;

@Mixin(ParticleGroup.class)
public interface ParticleGroupAccessor {
    @Accessor("particles")
    Queue<Object> atomplus$particles();

    @Mutable
    @Accessor("particles")
    void atomplus$setParticles(Queue<Object> particles);

    @Accessor("engine")
    ParticleEngine atomplus$engine();
}
//?}
