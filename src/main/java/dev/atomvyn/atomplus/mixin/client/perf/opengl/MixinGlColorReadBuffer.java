package dev.atomvyn.atomplus.mixin.client.perf.opengl;

//? if >= 26.3 && < 26.4 {
/*import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.opengl.GlStateManager;
import org.lwjgl.opengl.GL30C;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.mojang.blaze3d.opengl.GlCommandEncoder")
public abstract class MixinGlColorReadBuffer {
    @Inject(
        method = "copyTextureToBuffer(Lcom/mojang/blaze3d/textures/GpuTexture;Lcom/mojang/blaze3d/buffers/GpuBuffer;JLjava/lang/Runnable;IIIII)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/opengl/GlStateManager;_readPixels(IIIIIIJ)V", shift = At.Shift.AFTER)
    )
    private void atomplus$restoreColorReadBuffer(GpuTexture source, GpuBuffer destination, long offset, Runnable callback, int mipLevel, int x, int y, int width, int height, CallbackInfo ci) {
        if (source.getFormat().hasDepthAspect()) {
            GlStateManager._glReadBuffer(GL30C.GL_COLOR_ATTACHMENT0);
        }
    }
}
*///?}
