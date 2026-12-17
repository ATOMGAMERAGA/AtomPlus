package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.systems.RenderPassBackend;
//? if >= 26.3 {
/*import com.mojang.renderpearl.backend.api.BackendRenderPipeline;
import com.mojang.renderpearl.frontend.FrontendRenderPass;
*///?} else {
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
//?}
import dev.atomvyn.atomplus.client.perf.VulkanPassPool;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

//? if >= 26.3 {
/*@Mixin(FrontendRenderPass.class)
*///?} else
@Mixin(RenderPass.class)
public abstract class MixinRenderPassPoolRelease {
    @Shadow
    @Final
    private RenderPassBackend backend;

    @Shadow
    private boolean isClosed;

    @WrapWithCondition(method = "close", at = @At(value = "INVOKE", target = "Ljava/lang/Runnable;run()V"))
    private boolean atomplus$releaseBackend(Runnable onFinish) {
        if (this.backend instanceof VulkanPassPool.Releasable releasable) {
            releasable.atomplus$release();
        }
        VulkanPassPool.sweep();
        return true;
    }

    //? if >= 26.3 {
    /*@WrapWithCondition(
        method = "setPipeline",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPassBackend;setPipeline(Lcom/mojang/renderpearl/backend/api/BackendRenderPipeline;)V")
    )
    private boolean atomplus$skipClosedPipeline(RenderPassBackend backend, BackendRenderPipeline pipeline) {
        return !this.isClosed;
    }

    @WrapWithCondition(
        method = "setUniform(Ljava/lang/String;Ljava/lang/Object;)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPassBackend;setUniform(ILjava/lang/Object;)V")
    )
    private boolean atomplus$skipClosedUniform(RenderPassBackend backend, int index, Object value) {
        return !this.isClosed;
    }
    *///?} else {
    @WrapWithCondition(
        method = "bindTexture",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPassBackend;bindTexture(Ljava/lang/String;Lcom/mojang/blaze3d/textures/GpuTextureView;Lcom/mojang/blaze3d/textures/GpuSampler;)V")
    )
    private boolean atomplus$skipClosedTexture(RenderPassBackend backend, String name, GpuTextureView textureView, GpuSampler sampler) {
        return !this.isClosed;
    }

    @WrapWithCondition(
        method = "setUniform(Ljava/lang/String;Lcom/mojang/blaze3d/buffers/GpuBuffer;)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPassBackend;setUniform(Ljava/lang/String;Lcom/mojang/blaze3d/buffers/GpuBuffer;)V")
    )
    private boolean atomplus$skipClosedBuffer(RenderPassBackend backend, String name, GpuBuffer value) {
        return !this.isClosed;
    }

    @WrapWithCondition(
        method = "setUniform(Ljava/lang/String;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPassBackend;setUniform(Ljava/lang/String;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V")
    )
    private boolean atomplus$skipClosedSlice(RenderPassBackend backend, String name, GpuBufferSlice value) {
        return !this.isClosed;
    }
    //?}
}
//?}
