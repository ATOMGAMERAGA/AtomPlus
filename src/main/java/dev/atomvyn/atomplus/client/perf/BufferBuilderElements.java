package dev.atomvyn.atomplus.client.perf;

//? if >= 1.21.11 {
import com.mojang.blaze3d.vertex.VertexFormatElement;

public interface BufferBuilderElements {
    VertexFormatElement[] atomplus$getBufferElements();

    void atomplus$setBufferElements(VertexFormatElement[] elements);
}
//?}
