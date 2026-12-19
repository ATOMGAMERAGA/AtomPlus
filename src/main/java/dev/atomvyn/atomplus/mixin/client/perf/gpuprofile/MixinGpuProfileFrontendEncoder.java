package dev.atomvyn.atomplus.mixin.client.perf.gpuprofile;

//? if >= 26.2 {
import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
//? if >= 26.3 {
import com.mojang.renderpearl.backend.api.CommandEncoderBackend;
//?} else
//import com.mojang.blaze3d.systems.CommandEncoderBackend;
import org.lwjgl.vulkan.VkCommandBuffer;
import dev.atomvyn.atomplus.client.perf.gpuprofile.GpuProfiler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = /*? if >= 26.3 {*/"com.mojang.renderpearl.frontend.FrontendCommandEncoder"/*?} else {*//*"com.mojang.renderpearl.api.commands.CommandEncoder"*//*?}*/)
public abstract class MixinGpuProfileFrontendEncoder {
    @Shadow
    @Final
    private CommandEncoderBackend backend;

    @Unique
    private Object atomplus$clearContext() {
        if (this.backend instanceof VulkanCommandEncoderInvoker vulkan) {
            VkCommandBuffer buffer = vulkan.atomplus$currentCommandBuffer();

            if (buffer != null)
                return buffer;
        }

        return this;
    }

    @Inject(method = "createRenderPass(Lcom/mojang/renderpearl/api/commands/RenderPassDescriptor;)Lcom/mojang/renderpearl/api/commands/RenderPass;", at = @At("HEAD"))
    private void atomplus$profilePass(RenderPassDescriptor descriptor, CallbackInfoReturnable<?> cir) {
        if (GpuProfiler.recording)
            GpuProfiler.pass(descriptor.label());
    }

    @Inject(method = {"clearColorTexture", "clearColorAndDepthTextures", "clearDepthTexture"}, at = @At("HEAD"), require = 0)
    private void atomplus$profileClear(CallbackInfo ci) {
        if (GpuProfiler.recording)
            GpuProfiler.beginOp(this.atomplus$clearContext(), GpuProfiler.OP_CLEAR);
    }

    @Inject(method = {"writeToBuffer", "copyToBuffer", "writeToTexture", "copyBufferToTexture"}, at = @At("HEAD"), require = 0)
    private void atomplus$profileUpload(CallbackInfo ci) {
        if (GpuProfiler.recording)
            GpuProfiler.beginOp(this, GpuProfiler.OP_UPLOAD);
    }

    @Inject(method = {"copyTextureToBuffer", "copyTextureToTexture"}, at = @At("HEAD"), require = 0)
    private void atomplus$profileCopy(CallbackInfo ci) {
        if (GpuProfiler.recording)
            GpuProfiler.beginOp(this, GpuProfiler.OP_COPY);
    }

    @Inject(method = {"clearColorTexture", "clearColorAndDepthTextures", "clearDepthTexture"}, at = @At("RETURN"), require = 0)
    private void atomplus$profileClearEnd(CallbackInfo ci) {
        if (GpuProfiler.recording)
            GpuProfiler.end(this.atomplus$clearContext());
    }

    @Inject(method = {"writeToBuffer", "copyToBuffer", "writeToTexture", "copyBufferToTexture", "copyTextureToBuffer", "copyTextureToTexture"},
        at = @At("RETURN"), require = 0)
    private void atomplus$profileOpEnd(CallbackInfo ci) {
        if (GpuProfiler.recording)
            GpuProfiler.end(this);
    }
}
//?}
