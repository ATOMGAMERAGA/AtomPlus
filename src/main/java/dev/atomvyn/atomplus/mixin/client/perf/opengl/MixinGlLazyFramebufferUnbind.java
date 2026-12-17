package dev.atomvyn.atomplus.mixin.client.perf.opengl;

//? if >= 1.21.11 {
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
//? if >= 26.4
//import com.mojang.blaze3d.opengl.GlStateManager;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * GlCommandEncoder's clears and texture read-back bind framebuffer 0 when they finish, and the next render pass binds
 * its own framebuffer again. Since 1.21.11, nothing draws to framebuffer 0 without binding it first (presenting blits to it
 * by name, and every render pass binds its own), so the extra switch only costs driver validation, which is expensive
 * on NVIDIA. Leaves the clear's framebuffer bound instead. GlStateManager resets its cached binding when a cached
 * framebuffer is deleted, so a reused id is still bound again.
 */
@Mixin(targets = "com.mojang.blaze3d.opengl.GlCommandEncoder")
public abstract class MixinGlLazyFramebufferUnbind {
    @WrapWithCondition(
        method = {
            //? if >= 26.2 {
            "clearColorTexture(Lcom/mojang/blaze3d/textures/GpuTexture;Lorg/joml/Vector4fc;)V",
            "clearColorAndDepthTextures(Lcom/mojang/blaze3d/textures/GpuTexture;Lorg/joml/Vector4fc;Lcom/mojang/blaze3d/textures/GpuTexture;D)V",
            //?} else {
            /*"clearColorTexture(Lcom/mojang/blaze3d/textures/GpuTexture;I)V",
            "clearColorAndDepthTextures(Lcom/mojang/blaze3d/textures/GpuTexture;ILcom/mojang/blaze3d/textures/GpuTexture;D)V",
            "clearColorAndDepthTextures(Lcom/mojang/blaze3d/textures/GpuTexture;ILcom/mojang/blaze3d/textures/GpuTexture;DIIII)V",
            *///?}
            "clearDepthTexture(Lcom/mojang/blaze3d/textures/GpuTexture;D)V",
            //? if >= 26.4 {
            /*"copyTextureToBuffer(Lcom/mojang/blaze3d/textures/GpuTexture;Lcom/mojang/blaze3d/buffers/GpuBuffer;JIIIII)V",
            *///?} else if >= 26.3 {
            /*"clearColorAndDepthTextures(Lcom/mojang/blaze3d/textures/GpuTexture;Lorg/joml/Vector4fc;Lcom/mojang/blaze3d/textures/GpuTexture;DIIIII)V",
            "copyTextureToBuffer(Lcom/mojang/blaze3d/textures/GpuTexture;Lcom/mojang/blaze3d/buffers/GpuBuffer;JLjava/lang/Runnable;IIIII)V",
            *///?} else if >= 26.2 {
            "clearColorAndDepthTextures(Lcom/mojang/blaze3d/textures/GpuTexture;Lorg/joml/Vector4fc;Lcom/mojang/blaze3d/textures/GpuTexture;DIIII)V",
            "copyTextureToBuffer(Lcom/mojang/blaze3d/textures/GpuTexture;Lcom/mojang/blaze3d/buffers/GpuBuffer;JLjava/lang/Runnable;IIIII)V",
            //?} else {
            /*"copyTextureToBuffer(Lcom/mojang/blaze3d/textures/GpuTexture;Lcom/mojang/blaze3d/buffers/GpuBuffer;JLjava/lang/Runnable;IIIII)V",
            *///?}
        },
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/opengl/GlStateManager;_glBindFramebuffer(II)V"),
        require = 0
    )
    private boolean atomplus$skipUnbind(/*? if >= 26.4 {*//*GlStateManager stateManager, *//*?}*/int target, int framebuffer) {
        return framebuffer != 0 || !AtomPlusToggles.glLazyFramebufferUnbind;
    }
}
//?}
