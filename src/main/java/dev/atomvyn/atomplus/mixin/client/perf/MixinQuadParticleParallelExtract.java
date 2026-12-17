package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.10 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.QuadParticleGroup;
import net.minecraft.client.renderer.culling.Frustum;
//? if >= 26.1 {
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
//?} else {
/*import net.minecraft.client.renderer.state.ParticleGroupRenderState;
import net.minecraft.client.renderer.state.QuadParticleRenderState;
*///?}
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.ParticleParallelExtract;
import dev.atomvyn.atomplus.client.perf.ParticleTickOverlap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;
import java.util.concurrent.ForkJoinPool;

/**
 * Extracts large particle groups on several threads. Each slice of the queue is extracted by a shadow group running the
 * original method, so every other mod's hooks on the loop still run; the shadows' render states are then appended to
 * this group's in slice order, which keeps vanilla's draw order.
 */
@Mixin(QuadParticleGroup.class)
public abstract class MixinQuadParticleParallelExtract {
    @Shadow
    @Final
    private ParticleRenderType particleType;
    // Package-private before 26.2.
    //? if >= 26.2 {
    @Shadow
    @Final
    private QuadParticleRenderState particleTypeRenderState;
    //?} else {
    /*@Shadow
    @Final
    QuadParticleRenderState particleTypeRenderState;
    *///?}

    @Unique
    private boolean atomplus$isShadow;
    @Unique
    private QuadParticleGroup[] atomplus$shadows;

    @WrapMethod(method = "extractRenderState")
    private ParticleGroupRenderState atomplus$extractParallel(Frustum frustum, Camera camera, float partialTick, Operation<ParticleGroupRenderState> original) {
        Queue<Object> particles = ((ParticleGroupAccessor) this).atomplus$particles();
        int tasks = ParticleParallelExtract.tasks(particles.size());
        if (this.atomplus$isShadow || tasks < 2 || !AtomPlusToggles.particleParallelExtract || !RenderSystem.isOnRenderThread()
                || !((Object) this instanceof ParticleTickOverlap.VanillaOnly flagged ? flagged.atomplus$vanillaOnly() : ParticleParallelExtract.vanillaOnly(particles))) {
            return original.call(frustum, camera, partialTick);
        }

        int chunks = ParticleParallelExtract.chunks(particles.size());
        QuadParticleGroup[] shadows = this.atomplus$shadows(chunks);
        int perChunk = (particles.size() + chunks - 1) / chunks, i = 0;
        for (Object particle : particles) {
            ((ParticleGroupAccessor) shadows[i++ / perChunk]).atomplus$particles().add(particle);
        }

        ParticleParallelExtract.Job job = new ParticleParallelExtract.Job(shadows, chunks, frustum, camera, partialTick);
        ForkJoinPool pool = ParticleParallelExtract.pool();
        for (int t = 1; t < tasks; t++) {
            pool.execute(job);
        }
        job.run();
        job.await();
        Throwable failure = job.failure;

        for (int t = 0; t < chunks; t++) {
            ((ParticleGroupAccessor) shadows[t]).atomplus$particles().clear();
            if (failure == null) {
                ParticleParallelExtract.append(this.atomplus$state(shadows[t]), this.particleTypeRenderState);
            }
        }
        if (failure instanceof RuntimeException e) throw e;
        if (failure instanceof Error e) throw e;
        if (failure != null) throw new RuntimeException(failure);
        return this.particleTypeRenderState;
    }

    @Unique
    private QuadParticleGroup[] atomplus$shadows(int count) {
        QuadParticleGroup[] shadows = this.atomplus$shadows;
        if (shadows == null || shadows.length < count) {
            int had = shadows == null ? 0 : shadows.length;
            shadows = shadows == null ? new QuadParticleGroup[count] : Arrays.copyOf(shadows, count);
            for (int t = had; t < count; t++) {
                QuadParticleGroup shadow = new QuadParticleGroup(((ParticleGroupAccessor) this).atomplus$engine(), this.particleType);
                ((MixinQuadParticleParallelExtract) (Object) shadow).atomplus$isShadow = true;
                ((ParticleGroupAccessor) shadow).atomplus$setParticles(new ArrayDeque<>());
                shadows[t] = shadow;
            }
            this.atomplus$shadows = shadows;
        }
        for (int t = 0; t < count; t++) {
            this.atomplus$state(shadows[t]).clear();
        }
        return shadows;
    }

    @Unique
    private QuadParticleRenderState atomplus$state(QuadParticleGroup group) {
        return ((MixinQuadParticleParallelExtract) (Object) group).particleTypeRenderState;
    }
}
//?}
