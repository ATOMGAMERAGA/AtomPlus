package dev.atomvyn.atomplus.mixin.client.perf;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BufferBuilder.class)
public interface ParticleBufferBuilderAccessor {
    @Accessor("format")
    VertexFormat atomplus$format();

    @Accessor("buffer")
    ByteBufferBuilder atomplus$buffer();

    @Accessor("vertexSize")
    int atomplus$vertexSize();

    @Accessor("vertices")
    int atomplus$vertices();

    @Accessor("vertices")
    void atomplus$setVertices(int vertices);

    @Accessor("vertexPointer")
    void atomplus$setVertexPointer(long pointer);

    @Accessor("elementsToFill")
    void atomplus$setElementsToFill(int elements);
}
