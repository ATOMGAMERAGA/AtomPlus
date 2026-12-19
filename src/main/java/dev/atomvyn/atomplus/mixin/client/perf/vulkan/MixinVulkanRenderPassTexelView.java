package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.backend.vulkan.Destroyable;
import com.mojang.renderpearl.backend.vulkan.VulkanCommandEncoder;
import com.mojang.renderpearl.backend.vulkan.VulkanGpuBuffer;
import com.mojang.renderpearl.backend.vulkan.VulkanRenderPass;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkBufferViewCreateInfo;
import org.lwjgl.vulkan.VkDevice;
import dev.atomvyn.atomplus.client.perf.TexelViewCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.nio.LongBuffer;

@Mixin(VulkanRenderPass.class)
public abstract class MixinVulkanRenderPassTexelView {
    @Unique
    private boolean atomplus$texelViewCached;

    @WrapOperation(
            method = "pushDescriptors()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/vulkan/VK12;vkCreateBufferView(Lorg/lwjgl/vulkan/VkDevice;Lorg/lwjgl/vulkan/VkBufferViewCreateInfo;Lorg/lwjgl/vulkan/VkAllocationCallbacks;Ljava/nio/LongBuffer;)I"
            )
    )
    private int atomplus$reuseTexelView(VkDevice device, VkBufferViewCreateInfo info, VkAllocationCallbacks allocator, LongBuffer view, Operation<Integer> original, @Local GpuBufferSlice slice) {
        this.atomplus$texelViewCached = false;
        if (!(slice.buffer() instanceof VulkanGpuBuffer.Direct direct) || direct.isClosed()) {
            return original.call(device, info, allocator, view);
        }
        TexelViewCache.Views views = ((TexelViewCache) direct).atomplus$texelViews();
        if (views.reuse(info, view)) {
            this.atomplus$texelViewCached = true;
            return VK10.VK_SUCCESS;
        }

        int result = original.call(device, info, allocator, view);
        if (result == VK10.VK_SUCCESS) {
            this.atomplus$texelViewCached = views.store(info, view.get(0));
        }
        return result;
    }

    @WrapWithCondition(
            method = "pushDescriptors()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanCommandEncoder;queueForDestroy(Lcom/mojang/renderpearl/backend/vulkan/Destroyable;)V"
            )
    )
    private boolean atomplus$keepCachedTexelView(VulkanCommandEncoder encoder, Destroyable destroyable) {
        return !this.atomplus$texelViewCached;
    }
}
//?}
