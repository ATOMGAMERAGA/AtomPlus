package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkGraphicsPipelineCreateInfo;
import dev.atomvyn.atomplus.client.perf.VulkanPipelineCache;
import dev.atomvyn.atomplus.vulkan.VulkanDevice;
import dev.atomvyn.atomplus.vulkan.VulkanRenderPipeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.nio.LongBuffer;

@Mixin(VulkanRenderPipeline.class)
public abstract class MixinVulkanPipelineCacheUseBackport {
    @WrapOperation(
        method = "compile",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/vulkan/VK12;vkCreateGraphicsPipelines(Lorg/lwjgl/vulkan/VkDevice;JLorg/lwjgl/vulkan/VkGraphicsPipelineCreateInfo$Buffer;Lorg/lwjgl/vulkan/VkAllocationCallbacks;Ljava/nio/LongBuffer;)I"),
        require = 2,
        allow = 2
    )
    private static int atomplus$usePipelineCache(VkDevice vkDevice, long pipelineCache, VkGraphicsPipelineCreateInfo.Buffer createInfos, VkAllocationCallbacks allocator, LongBuffer pipelines, Operation<Integer> original, @Local(argsOnly = true) VulkanDevice device) {
        return ((VulkanPipelineCache.Holder) device).atomplus$pipelineCache().createPipelines(vkDevice, createInfos, allocator, pipelines, original);
    }
}
