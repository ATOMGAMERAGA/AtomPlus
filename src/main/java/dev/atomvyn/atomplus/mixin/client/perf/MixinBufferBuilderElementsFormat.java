package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.11 {
import com.mojang.renderpearl.api.vertex.VertexFormat;
import com.mojang.renderpearl.api.vertex.VertexFormatElement;
import dev.atomvyn.atomplus.client.perf.BufferBuilderElements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(VertexFormat.class)
public class MixinBufferBuilderElementsFormat implements BufferBuilderElements {
    @Unique
    private volatile VertexFormatElement[] atomplus$bufferElements;

    @Override
    public VertexFormatElement[] atomplus$getBufferElements() {
        return this.atomplus$bufferElements;
    }

    @Override
    public void atomplus$setBufferElements(VertexFormatElement[] elements) {
        this.atomplus$bufferElements = elements;
    }
}
//?}
