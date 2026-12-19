package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.backend.api.RenderPassBackend;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import org.joml.Vector4fc;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkRect2D;
import org.lwjgl.vulkan.VkRenderingInfo;
import dev.atomvyn.atomplus.client.perf.VulkanDeferral;
import dev.atomvyn.atomplus.vulkan.VulkanCommandEncoder;
import dev.atomvyn.atomplus.vulkan.VulkanDevice;
import dev.atomvyn.atomplus.vulkan.VulkanGpuTextureView;
import dev.atomvyn.atomplus.vulkan.VulkanRenderPass;
import dev.atomvyn.atomplus.vulkan.checkpoints.CheckpointExtension;
import dev.atomvyn.atomplus.vulkan.compat.RenderPassDescriptor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.ByteBuffer;
import java.util.OptionalDouble;

@Mixin(VulkanCommandEncoder.class)
public abstract class MixinVulkanDeferralBackport implements VulkanDeferral.Host {
    //? if >= 26.1 {
    @Unique
    private static final String CREATE_RENDER_PASS = "createRenderPass(Ldev/atomvyn/atomplus/vulkan/compat/RenderPassDescriptor;)Lcom/mojang/renderpearl/backend/api/RenderPassBackend;";
    //?} else {
    /*@Unique
    private static final String CREATE_RENDER_PASS = "createRenderPass(Ldev/atomvyn/atomplus/vulkan/compat/RenderPassDescriptor;)Ldev/atomvyn/atomplus/vulkan/compat/RenderPassBackend;";
    *///?}

    @Shadow
    private VkCommandBuffer currentCommandBuffer;

    @Shadow
    private VulkanRenderPass currentRenderPass;

    @Shadow
    @Final
    private VulkanDevice device;

    @Shadow
    @Final
    private CheckpointExtension.CheckpointStorage checkpointStorage;

    @Unique
    private final VulkanDeferral atomplus$deferral = new VulkanDeferral(this);

    @Shadow
    public abstract void clearDepthTextureUnsynced(MemoryStack stack, GpuTexture depthTexture, double clearDepth);

    @Shadow
    private void clearColorTextureUnsynced(MemoryStack stack, GpuTexture colorTexture, Vector4fc clearColor) {
        throw new AssertionError();
    }

    @Shadow
    private void memoryBarrier(MemoryStack stack) {
        throw new AssertionError();
    }

    @Shadow
    public abstract VkCommandBuffer commandBuffer();

    @Override
    public VkCommandBuffer atomplus$commandBuffer() {
        return this.commandBuffer();
    }

    @Override
    public void atomplus$general(GpuTexture texture) {
        this.atomplus$deferral.toGeneral(texture, false);
    }

    @Shadow
    private void beginLegacyRenderPass(MemoryStack stack, RenderPassDescriptor descriptor, VulkanGpuTextureView[] colorTextures, RenderPassDescriptor.Attachment<OptionalDouble> depthAttachment, VkRect2D renderArea, int width, int height) {
        throw new AssertionError();
    }

    @Override
    public VkCommandBuffer atomplus$currentCommandBuffer() {
        return this.currentCommandBuffer;
    }

    @Override
    public VulkanRenderPass atomplus$currentRenderPass() {
        return this.currentRenderPass;
    }

    @Override
    public void atomplus$setCurrentRenderPass(VulkanRenderPass pass) {
        this.currentRenderPass = pass;
    }

    @Override
    public VulkanDevice atomplus$device() {
        return this.device;
    }

    @Override
    public CheckpointExtension.CheckpointStorage atomplus$checkpointStorage() {
        return this.checkpointStorage;
    }

    @Override
    public void atomplus$clearColorUnsynced(MemoryStack stack, GpuTexture colorTexture, Vector4fc clearColor) {
        this.clearColorTextureUnsynced(stack, colorTexture, clearColor);
    }

    @Override
    public void atomplus$clearDepthUnsynced(MemoryStack stack, GpuTexture depthTexture, double clearDepth) {
        this.clearDepthTextureUnsynced(stack, depthTexture, clearDepth);
    }

    @Override
    public void atomplus$memoryBarrier(MemoryStack stack) {
        this.memoryBarrier(stack);
    }

    @Override
    public void atomplus$sampled(GpuTextureView view) {
        this.atomplus$deferral.sampled(view);
    }

    @Override
    public void atomplus$submitRenderPass() {
        ((VulkanCommandEncoder) (Object) this).submitRenderPass();
    }

    @Override
    public boolean atomplus$dynamicRendering() {
        return this.device.dynamicRendering();
    }

    @Override
    public void atomplus$beginLegacyRenderPass(MemoryStack stack, RenderPassDescriptor descriptor, VkRect2D renderArea) {
        VulkanGpuTextureView[] colorTextures = new VulkanGpuTextureView[descriptor.colorAttachments().size()];
        for (int index = 0; index < colorTextures.length; index++) {
            RenderPassDescriptor.Attachment<?> color = descriptor.colorAttachments().get(index);
            colorTextures[index] = color != null ? (VulkanGpuTextureView) color.textureView() : null;
        }
        this.beginLegacyRenderPass(stack, descriptor, colorTextures, descriptor.depthAttachment(), renderArea, VulkanDeferral.outputWidth(descriptor), VulkanDeferral.outputHeight(descriptor));
    }

    @Inject(method = "commandBuffer", at = @At("HEAD"))
    private void atomplus$flushBeforeCommand(CallbackInfoReturnable<VkCommandBuffer> cir) {
        this.atomplus$deferral.flushBeforeCommand();
    }

    @Inject(method = "endCommandBuffer", at = @At("HEAD"))
    private void atomplus$flushBeforeEnd(CallbackInfo ci) {
        this.atomplus$deferral.flushBeforeEnd();
    }

    @WrapOperation(method = "clearDepthTexture", at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/VulkanCommandEncoder;clearDepthTextureUnsynced(Lorg/lwjgl/system/MemoryStack;Lcom/mojang/renderpearl/api/textures/GpuTexture;D)V"))
    private void atomplus$deferDepthClear(VulkanCommandEncoder encoder, MemoryStack stack, GpuTexture depthTexture, double clearDepth, Operation<Void> original) {
        this.atomplus$deferral.deferDepthClear(depthTexture, clearDepth);
    }

    @WrapOperation(method = {"clearColorTexture", "clearColorAndDepthTextures(Lcom/mojang/renderpearl/api/textures/GpuTexture;Lorg/joml/Vector4fc;Lcom/mojang/renderpearl/api/textures/GpuTexture;D)V"}, at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/VulkanCommandEncoder;clearColorTextureUnsynced(Lorg/lwjgl/system/MemoryStack;Lcom/mojang/renderpearl/api/textures/GpuTexture;Lorg/joml/Vector4fc;)V"))
    private void atomplus$deferColorClear(VulkanCommandEncoder encoder, MemoryStack stack, GpuTexture colorTexture, Vector4fc clearColor, Operation<Void> original) {
        this.atomplus$deferral.deferColorClear(colorTexture, clearColor);
    }

    @WrapOperation(method = "clearColorAndDepthTextures(Lcom/mojang/renderpearl/api/textures/GpuTexture;Lorg/joml/Vector4fc;Lcom/mojang/renderpearl/api/textures/GpuTexture;D)V", at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/VulkanCommandEncoder;clearDepthTextureUnsynced(Lorg/lwjgl/system/MemoryStack;Lcom/mojang/renderpearl/api/textures/GpuTexture;D)V"))
    private void atomplus$deferPairedDepthClear(VulkanCommandEncoder encoder, MemoryStack stack, GpuTexture depthTexture, double clearDepth, Operation<Void> original) {
        this.atomplus$deferral.deferPairedDepthClear(depthTexture, clearDepth);
    }

    @WrapWithCondition(method = {"clearColorTexture", "clearDepthTexture", "clearColorAndDepthTextures(Lcom/mojang/renderpearl/api/textures/GpuTexture;Lorg/joml/Vector4fc;Lcom/mojang/renderpearl/api/textures/GpuTexture;D)V"}, at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/VulkanCommandEncoder;memoryBarrier(Lorg/lwjgl/system/MemoryStack;)V"))
    private boolean atomplus$deferClearBarrier(VulkanCommandEncoder encoder, MemoryStack stack) {
        return false;
    }

    @Inject(method = {"writeToTexture", "copyBufferToTexture", "copyTextureToBuffer"}, at = @At("HEAD"))
    private void atomplus$flushClearOfTexture(CallbackInfo ci, @Local(argsOnly = true) GpuTexture texture) {
        this.atomplus$deferral.touched(texture);
        this.atomplus$deferral.toGeneral(texture, false);
    }

    @Inject(method = "copyTextureToTexture", at = @At("HEAD"))
    private void atomplus$flushClearsOfCopy(CallbackInfo ci, @Local(argsOnly = true, ordinal = 0) GpuTexture source, @Local(argsOnly = true, ordinal = 1) GpuTexture destination) {
        this.atomplus$deferral.touched(source);
        this.atomplus$deferral.touched(destination);
        this.atomplus$deferral.toGeneral(source, false);
        this.atomplus$deferral.toGeneral(destination, false);
    }

    @Inject(method = {"clearColorTextureUnsynced", "clearDepthTextureUnsynced"}, at = @At("HEAD"))
    private void atomplus$generalForClear(CallbackInfo ci, @Local(argsOnly = true) GpuTexture texture) {
        this.atomplus$deferral.toGeneral(texture, texture.getDepthOrLayers() == 1);
    }

    @ModifyVariable(method = CREATE_RENDER_PASS, at = @At("HEAD"), argsOnly = true)
    private RenderPassDescriptor atomplus$clearOnLoad(RenderPassDescriptor descriptor) {
        return this.atomplus$deferral.clearOnLoad(descriptor);
    }

    @WrapMethod(method = CREATE_RENDER_PASS)
    private RenderPassBackend atomplus$continueSuspendedPass(RenderPassDescriptor descriptor, Operation<RenderPassBackend> original) {
        VulkanRenderPass pass = this.atomplus$deferral.continueSuspendedPass(descriptor);
        return pass != null ? pass : original.call(descriptor);
    }

    @WrapOperation(method = CREATE_RENDER_PASS, at = @At(value = "INVOKE", target = "Lorg/lwjgl/vulkan/KHRDynamicRendering;vkCmdBeginRenderingKHR(Lorg/lwjgl/vulkan/VkCommandBuffer;Lorg/lwjgl/vulkan/VkRenderingInfo;)V"))
    private void atomplus$attachmentLayouts(VkCommandBuffer commandBuffer, VkRenderingInfo renderingInfo, Operation<Void> original, RenderPassDescriptor descriptor) {
        if (this.atomplus$dynamicRendering()) {
            this.atomplus$deferral.beginRendering(commandBuffer, renderingInfo, descriptor);
        }
        original.call(commandBuffer, renderingInfo);
    }

    @Inject(method = CREATE_RENDER_PASS, at = @At("RETURN"))
    private void atomplus$rememberDescriptor(RenderPassDescriptor descriptor, CallbackInfoReturnable<RenderPassBackend> cir) {
        this.atomplus$deferral.rememberDescriptor(descriptor);
    }

    @Inject(method = "submit", at = @At("RETURN"))
    private void atomplus$reportPassStats(CallbackInfo ci) {
        this.atomplus$deferral.submitted();
    }

    @WrapMethod(method = "submitRenderPass")
    private void atomplus$suspendPass(Operation<Void> original) {
        if (!this.atomplus$deferral.suspendPass()) {
            original.call();
        }
    }

    @Inject(method = "writeToBuffer", at = @At("HEAD"))
    private void atomplus$beginUpload(GpuBufferSlice destination, ByteBuffer data, CallbackInfo ci) {
        this.atomplus$deferral.beginUpload(destination, data);
    }

    @Inject(method = "copyToBuffer", at = @At("HEAD"))
    private void atomplus$beginCopy(GpuBufferSlice source, GpuBufferSlice target, CallbackInfo ci) {
        this.atomplus$deferral.beginCopy(source, target);
    }

    @Inject(method = "writeTimestamp", at = @At("HEAD"))
    private void atomplus$beginTimestamp(CallbackInfo ci) {
        this.atomplus$deferral.beginTimestamp();
    }

    @Inject(method = {"writeTimestamp", "writeToBuffer", "copyToBuffer"}, at = @At("RETURN"))
    private void atomplus$endDeferred(CallbackInfo ci) {
        this.atomplus$deferral.endDeferred();
    }

    @WrapOperation(method = {"writeToBuffer", "copyToBuffer"}, at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/VulkanCommandEncoder;memoryBarrier(Lorg/lwjgl/system/MemoryStack;)V"))
    private void atomplus$deferUploadBarrier(VulkanCommandEncoder encoder, MemoryStack stack, Operation<Void> original) {
        this.atomplus$deferral.deferUploadBarrier();
    }
}
