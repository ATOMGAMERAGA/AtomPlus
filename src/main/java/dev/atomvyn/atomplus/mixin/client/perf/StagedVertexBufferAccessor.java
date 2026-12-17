package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import net.minecraft.client.renderer.StagedVertexBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(StagedVertexBuffer.class)
public interface StagedVertexBufferAccessor {
    @Accessor("stagingBuffer")
    ByteBufferBuilder atomplus$stagingBuffer();

    @Accessor("draws")
    List<?> atomplus$draws();

    @Accessor("lastVertexBuilder")
    BufferBuilder atomplus$lastVertexBuilder();

    @Accessor("lastVertexBuilder")
    void atomplus$setLastVertexBuilder(BufferBuilder builder);

    @Accessor("lastBuildingDraw")
    void atomplus$setLastBuildingDraw(StagedVertexBuffer.Draw draw);
}
//?}
