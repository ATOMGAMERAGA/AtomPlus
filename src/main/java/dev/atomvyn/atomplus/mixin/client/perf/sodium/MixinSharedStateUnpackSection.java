package dev.atomvyn.atomplus.mixin.client.perf.sodium;

import dev.atomvyn.atomplus.client.perf.SectionStates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.cloned.ClonedChunkSection", remap = false)
public abstract class MixinSharedStateUnpackSection implements SectionStates.Access {
    @Unique
    private volatile SectionStates.Shared atomplus$states;

    @Override
    public SectionStates.Shared atomplus$states() {
        return this.atomplus$states;
    }

    @Override
    public void atomplus$states(SectionStates.Shared states) {
        this.atomplus$states = states;
    }
}
