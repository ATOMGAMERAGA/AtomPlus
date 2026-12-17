package dev.atomvyn.atomplus.mixin.client.perf.sodium;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.quad.RegularTQuad", remap = false)
public interface RegularTQuadAccessor {
    @Accessor(value = "vertexPositions", remap = false)
    float[] atomplus$vertexPositions();

    @Accessor(value = "vertexPositions", remap = false)
    void atomplus$setVertexPositions(float[] positions);
}
