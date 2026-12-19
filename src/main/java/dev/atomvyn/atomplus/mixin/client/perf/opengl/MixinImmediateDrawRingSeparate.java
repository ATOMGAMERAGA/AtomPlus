package dev.atomvyn.atomplus.mixin.client.perf.opengl;

//? if >= 1.21.8 && < 26.2 {
/*import com.mojang.renderpearl.backend.opengl.GlBuffer;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import org.lwjgl.opengl.ARBVertexAttribBinding;
import dev.atomvyn.atomplus.client.perf.ImmediateDrawRing;
import dev.atomvyn.atomplus.mixin.client.perf.GlBufferAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.mojang.blaze3d.opengl.VertexArrayCache$Separate")
public abstract class MixinImmediateDrawRingSeparate {
    @Inject(method = "bindVertexArray", at = @At("RETURN"))
    private void atomplus$bindRingOffset(VertexFormat format, GlBuffer buffer, CallbackInfo ci) {
        if (ImmediateDrawRing.holds(buffer)) {
            ARBVertexAttribBinding.glBindVertexBuffer(0, ((GlBufferAccessor) buffer).atomplus$handle(), ImmediateDrawRing.vertexOffset(), format.getVertexSize());
        }
    }
}
*///?}
