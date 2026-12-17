package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import dev.atomvyn.atomplus.client.perf.gpuprofile.GpuProfiler;
import dev.atomvyn.atomplus.vulkan.VulkanCommandEncoder;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VulkanCommandEncoder.class, remap = false)
public abstract class MixinGpuProfileVulkanEncoderBackport {
    @Shadow
    private VkCommandBuffer currentCommandBuffer;

    @Unique
    private VkCommandBuffer atomplus$profiledBuffer;

    @Inject(method = {"clearColorTexture", "clearColorAndDepthTextures", "clearDepthTexture"}, at = @At("HEAD"), require = 0)
    private void atomplus$profileClear(CallbackInfo ci) {
        if (GpuProfiler.recording)
            GpuProfiler.beginOp(atomplus$profiledBuffer = currentCommandBuffer != null ? currentCommandBuffer : ((VulkanCommandEncoder) (Object) this).commandBuffer(), GpuProfiler.OP_CLEAR);
    }

    @Inject(method = {"writeToBuffer", "copyToBuffer", "writeToTexture", "copyBufferToTexture"}, at = @At("HEAD"), require = 0, order = 1100)
    private void atomplus$profileUpload(CallbackInfo ci) {
        if (GpuProfiler.recording)
            GpuProfiler.beginOp(atomplus$profiledBuffer = ((VulkanCommandEncoder) (Object) this).commandBuffer(), GpuProfiler.OP_UPLOAD);
    }

    @Inject(method = {"copyTextureToBuffer", "copyTextureToTexture"}, at = @At("HEAD"), require = 0)
    private void atomplus$profileCopy(CallbackInfo ci) {
        if (GpuProfiler.recording)
            GpuProfiler.beginOp(atomplus$profiledBuffer = ((VulkanCommandEncoder) (Object) this).commandBuffer(), GpuProfiler.OP_COPY);
    }

    @Inject(method = {"clearColorTexture", "clearColorAndDepthTextures", "clearDepthTexture", "writeToBuffer", "copyToBuffer", "writeToTexture",
        "copyBufferToTexture", "copyTextureToBuffer", "copyTextureToTexture"}, at = @At("RETURN"), require = 0)
    private void atomplus$profileOpEnd(CallbackInfo ci) {
        if (GpuProfiler.recording)
            GpuProfiler.end(atomplus$profiledBuffer);
    }
}
