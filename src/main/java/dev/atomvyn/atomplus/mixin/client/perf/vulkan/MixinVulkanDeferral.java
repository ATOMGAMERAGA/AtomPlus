package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.api.RenderPassBackend;
import com.mojang.renderpearl.backend.vulkan.VulkanCommandEncoder;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanRenderPass;
import com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension;
import org.joml.Vector4fc;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkCommandBuffer;
//? if < 26.4 {
/*import org.lwjgl.vulkan.VkRect2D;
import org.lwjgl.vulkan.VkRenderingInfo;
import dev.atomvyn.atomplus.client.perf.VulkanLegacyRendering;
*///?}
import dev.atomvyn.atomplus.client.perf.VulkanDeferral;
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

@Mixin(VulkanCommandEncoder.class)
public abstract class MixinVulkanDeferral implements VulkanDeferral.Host {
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
    private VkCommandBuffer commandBuffer() {
        throw new AssertionError();
    }

    @Override
    public VkCommandBuffer atomplus$commandBuffer() {
        return this.commandBuffer();
    }

    @Override
    public void atomplus$general(GpuTexture texture) {
        this.atomplus$deferral.toGeneral(texture, false);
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

    //? if < 26.4 {
    /*@Override
    public boolean atomplus$dynamicRendering() {
        return ((VulkanLegacyRendering.Device) this.device).atomplus$dynamicRendering();
    }

    @Override
    public void atomplus$beginLegacyRenderPass(MemoryStack stack, RenderPassDescriptor descriptor, VkRect2D renderArea) {
        VulkanLegacyRendering.beginRenderPass(this.device, (VulkanCommandEncoder) (Object) this, this.currentCommandBuffer, descriptor, renderArea);
    }
    *///?}

    @Inject(method = "commandBuffer", at = @At("HEAD"))
    private void atomplus$flushBeforeCommand(CallbackInfoReturnable<VkCommandBuffer> cir) {
        this.atomplus$deferral.flushBeforeCommand();
    }

    @Inject(method = "endCommandBuffer", at = @At("HEAD"))
    private void atomplus$flushBeforeEnd(CallbackInfo ci) {
        this.atomplus$deferral.flushBeforeEnd();
    }

    @WrapOperation(method = "clearDepthTexture", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanCommandEncoder;clearDepthTextureUnsynced(Lorg/lwjgl/system/MemoryStack;Lcom/mojang/renderpearl/api/textures/GpuTexture;D)V"))
    private void atomplus$deferDepthClear(VulkanCommandEncoder encoder, MemoryStack stack, GpuTexture depthTexture, double clearDepth, Operation<Void> original) {
        this.atomplus$deferral.deferDepthClear(depthTexture, clearDepth);
    }

    @WrapOperation(method = {"clearColorTexture", "clearColorAndDepthTextures(Lcom/mojang/renderpearl/api/textures/GpuTexture;Lorg/joml/Vector4fc;Lcom/mojang/renderpearl/api/textures/GpuTexture;D)V"}, at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanCommandEncoder;clearColorTextureUnsynced(Lorg/lwjgl/system/MemoryStack;Lcom/mojang/renderpearl/api/textures/GpuTexture;Lorg/joml/Vector4fc;)V"))
    private void atomplus$deferColorClear(VulkanCommandEncoder encoder, MemoryStack stack, GpuTexture colorTexture, Vector4fc clearColor, Operation<Void> original) {
        this.atomplus$deferral.deferColorClear(colorTexture, clearColor);
    }

    @WrapOperation(method = "clearColorAndDepthTextures(Lcom/mojang/renderpearl/api/textures/GpuTexture;Lorg/joml/Vector4fc;Lcom/mojang/renderpearl/api/textures/GpuTexture;D)V", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanCommandEncoder;clearDepthTextureUnsynced(Lorg/lwjgl/system/MemoryStack;Lcom/mojang/renderpearl/api/textures/GpuTexture;D)V"))
    private void atomplus$deferPairedDepthClear(VulkanCommandEncoder encoder, MemoryStack stack, GpuTexture depthTexture, double clearDepth, Operation<Void> original) {
        this.atomplus$deferral.deferPairedDepthClear(depthTexture, clearDepth);
    }

    @WrapWithCondition(method = {"clearColorTexture", "clearDepthTexture", "clearColorAndDepthTextures(Lcom/mojang/renderpearl/api/textures/GpuTexture;Lorg/joml/Vector4fc;Lcom/mojang/renderpearl/api/textures/GpuTexture;D)V"}, at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanCommandEncoder;memoryBarrier(Lorg/lwjgl/system/MemoryStack;)V"))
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

    @ModifyVariable(method = "createRenderPass", at = @At("HEAD"), argsOnly = true)
    private RenderPassDescriptor atomplus$clearOnLoad(RenderPassDescriptor descriptor) {
        return this.atomplus$deferral.clearOnLoad(descriptor);
    }

    @WrapMethod(method = "createRenderPass")
    private RenderPassBackend atomplus$continueSuspendedPass(RenderPassDescriptor descriptor, Operation<RenderPassBackend> original) {
        VulkanRenderPass pass = this.atomplus$deferral.continueSuspendedPass(descriptor);
        return pass != null ? pass : original.call(descriptor);
    }

    //? if < 26.4 {
    /*@WrapOperation(method = "createRenderPass", at = @At(value = "INVOKE", target = "Lorg/lwjgl/vulkan/KHRDynamicRendering;vkCmdBeginRenderingKHR(Lorg/lwjgl/vulkan/VkCommandBuffer;Lorg/lwjgl/vulkan/VkRenderingInfo;)V"))
    private void atomplus$attachmentLayouts(VkCommandBuffer commandBuffer, VkRenderingInfo renderingInfo, Operation<Void> original, RenderPassDescriptor descriptor) {
        if (this.atomplus$dynamicRendering()) {
            this.atomplus$deferral.beginRendering(commandBuffer, renderingInfo, descriptor);
        }
        original.call(commandBuffer, renderingInfo);
    }
    *///?}

    @Inject(method = "createRenderPass", at = @At("RETURN"))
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

    @WrapOperation(method = {"writeToBuffer", "copyToBuffer"}, at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanCommandEncoder;memoryBarrier(Lorg/lwjgl/system/MemoryStack;)V"))
    private void atomplus$deferUploadBarrier(VulkanCommandEncoder encoder, MemoryStack stack, Operation<Void> original) {
        this.atomplus$deferral.deferUploadBarrier();
    }
}
//?}
