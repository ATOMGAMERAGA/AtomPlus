package dev.atomvyn.atomplus.mixin.client.perf.sodium;

import net.minecraft.client.particle.SingleQuadParticle;
import dev.atomvyn.atomplus.client.perf.ParticleSectionVisibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

// Ported from Argentum (ParticleMixin) with permission from rdh
@Mixin(SingleQuadParticle.class)
public class MixinParticleSectionTick implements ParticleSectionVisibility.Access {
    @Unique
    private long atomplus$sectionVisibleTick = -1L;

    @Override
    public long atomplus$sectionVisibleTick() {
        return this.atomplus$sectionVisibleTick;
    }

    @Override
    public void atomplus$sectionVisibleTick(long tick) {
        this.atomplus$sectionVisibleTick = tick;
    }
}
