package dev.atomvyn.atomplus.client.perf;

//? if >= 1.21.11 {
//? if >= 26.4 {
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.backend.vulkan.VulkanRenderPipeline;
//?}
//? if >= 26.2 {
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.backend.vulkan.VulkanCommandEncoder;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanGpuBuffer;
import com.mojang.renderpearl.backend.vulkan.VulkanUtils;
//?} else {
/*import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import dev.atomvyn.atomplus.vulkan.VulkanCommandEncoder;
import dev.atomvyn.atomplus.vulkan.VulkanDevice;
import dev.atomvyn.atomplus.vulkan.VulkanGpuBuffer;
import dev.atomvyn.atomplus.vulkan.VulkanUtils;
*///?}
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.KHRPushDescriptor;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkBufferViewCreateInfo;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkDescriptorBufferInfo;
import org.lwjgl.vulkan.VkDescriptorImageInfo;
import org.lwjgl.vulkan.VkWriteDescriptorSet;
import org.slf4j.Logger;

import java.util.HashSet;
//? if >= 26.4
import java.util.List;
import java.util.Set;

public final class VulkanDescriptorWrites {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int IMAGE_LAYOUT = 1;
    private static final Set<String> WARNED_CLOSED_TEXTURES = new HashSet<>();

    private VulkanDescriptorWrites() {
    }

    /**
     * Returns whether a draw must be skipped because {@code view} was closed, warning once per texture label.
     * The view's {@code VkImageView} is freed after a few frames, so writing it into a descriptor hands the driver freed memory.
     */
    public static boolean closed(GpuTextureView view) {
        if (!view.isClosed()) {
            return false;
        }
        String label = view.texture().getLabel();
        if (WARNED_CLOSED_TEXTURES.add(label)) {
            LOGGER.warn("Skipping Vulkan draws that sample texture '{}' after it was closed", label);
        }
        return true;
    }

    public static long writes(MemoryStack stack, int count) {
        return stack.ncalloc(VkWriteDescriptorSet.ALIGNOF, count, VkWriteDescriptorSet.SIZEOF);
    }

    public static long write(long writes, int binding) {
        long write = writes + (long) binding * VkWriteDescriptorSet.SIZEOF;
        VkWriteDescriptorSet.nsType(write, VK10.VK_STRUCTURE_TYPE_WRITE_DESCRIPTOR_SET);
        VkWriteDescriptorSet.ndstBinding(write, binding);
        VkWriteDescriptorSet.ndescriptorCount(write, 1);
        return write;
    }

    public static void uniformBuffer(MemoryStack stack, long write, GpuBufferSlice slice) {
        uniformBuffer(stack, write, ((VulkanGpuBuffer) slice.buffer()).vkBuffer(), slice.offset(), slice.length());
    }

    private static void uniformBuffer(MemoryStack stack, long write, long buffer, long offset, long length) {
        long info = stack.ncalloc(VkDescriptorBufferInfo.ALIGNOF, 1, VkDescriptorBufferInfo.SIZEOF);
        VkDescriptorBufferInfo.nbuffer(info, buffer);
        VkDescriptorBufferInfo.noffset(info, offset);
        VkDescriptorBufferInfo.nrange(info, length);
        VkWriteDescriptorSet.ndescriptorType(write, VK10.VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER);
        MemoryUtil.memPutAddress(write + VkWriteDescriptorSet.PBUFFERINFO, info);
    }

    public static void imageSampler(MemoryStack stack, long write, long sampler, long imageView) {
        long info = stack.ncalloc(VkDescriptorImageInfo.ALIGNOF, 1, VkDescriptorImageInfo.SIZEOF);
        VkDescriptorImageInfo.nsampler(info, sampler);
        VkDescriptorImageInfo.nimageView(info, imageView);
        VkDescriptorImageInfo.nimageLayout(info, IMAGE_LAYOUT);
        VkWriteDescriptorSet.ndescriptorType(write, VK10.VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER);
        MemoryUtil.memPutAddress(write + VkWriteDescriptorSet.PIMAGEINFO, info);
    }

    public static void texelBuffer(MemoryStack stack, long write, GpuBufferSlice slice, int format, VulkanDevice device, VulkanCommandEncoder encoder) {
        texelBuffer(stack, write, texelView(stack, slice, format, device, encoder));
    }

    private static void texelBuffer(MemoryStack stack, long write, long bufferView) {
        long view = stack.ncalloc(Long.BYTES, 1, Long.BYTES);
        MemoryUtil.memPutLong(view, bufferView);
        VkWriteDescriptorSet.ndescriptorType(write, VK10.VK_DESCRIPTOR_TYPE_UNIFORM_TEXEL_BUFFER);
        MemoryUtil.memPutAddress(write + VkWriteDescriptorSet.PTEXELBUFFERVIEW, view);
    }

    public static void push(VkCommandBuffer commandBuffer, long pipelineLayout, int count, long writes) {
        KHRPushDescriptor.nvkCmdPushDescriptorSetKHR(commandBuffer, VK10.VK_PIPELINE_BIND_POINT_GRAPHICS, pipelineLayout, 0, count, writes);
    }

    //? if >= 26.4 {
    public interface SetCacheHolder {
        DescriptorSetCache atomplus$descriptorSets();

        long atomplus$allocateDescriptorSet(long setLayout);
    }

    /** Binds a set holding what {@code cache}'s current key describes, writing a new one unless this submit already has it. */
    public static void bind(MemoryStack stack, SetCacheHolder holder, DescriptorSetCache cache, VulkanDevice device, VkCommandBuffer commandBuffer,
                            VulkanRenderPipeline pipeline, List<CompiledRenderPipeline.CreateInfo.Uniform> uniforms) {
        long set = cache.find();
        if (set == 0L) {
            set = holder.atomplus$allocateDescriptorSet(pipeline.descriptorSetLayout());
            int count = uniforms.size();
            long writes = writes(stack, count);
            for (int index = 0; index < count; index++) {
                CompiledRenderPipeline.CreateInfo.Uniform uniform = uniforms.get(index);
                long write = write(writes, index);
                VkWriteDescriptorSet.ndstBinding(write, uniform.binding());
                VkWriteDescriptorSet.ndstSet(write, set);
                long first = cache.value(index, 0);
                long second = cache.value(index, 1);
                switch (uniform.type()) {
                    case UNIFORM_BUFFER -> uniformBuffer(stack, write, first, second, cache.value(index, 2));
                    case COMBINED_IMAGE_SAMPLER -> imageSampler(stack, write, first, second);
                    case TEXEL_BUFFER -> texelBuffer(stack, write, first);
                    case INPUT_ATTACHMENT -> {
                        imageSampler(stack, write, 0L, second);
                        VkWriteDescriptorSet.ndescriptorType(write, VK10.VK_DESCRIPTOR_TYPE_INPUT_ATTACHMENT);
                    }
                }
            }
            VK10.nvkUpdateDescriptorSets(device.vkDevice(), count, writes, 0, MemoryUtil.NULL);
            cache.store(set);
        }
        long sets = stack.nmalloc(Long.BYTES, Long.BYTES);
        MemoryUtil.memPutLong(sets, set);
        VK10.nvkCmdBindDescriptorSets(commandBuffer, VK10.VK_PIPELINE_BIND_POINT_GRAPHICS, pipeline.pipelineLayout(), 0, 1, sets, 0, MemoryUtil.NULL);
    }
    //?}

    public static long texelView(MemoryStack stack, GpuBufferSlice slice, int format, VulkanDevice device, VulkanCommandEncoder encoder) {
        VulkanGpuBuffer buffer = (VulkanGpuBuffer) slice.buffer();
        TexelViewCache.Views views = buffer instanceof VulkanGpuBuffer.Direct && !buffer.isClosed() && buffer instanceof TexelViewCache cache
            ? cache.atomplus$texelViews() : null;
        if (views != null) {
            long cached = views.find(slice.offset(), slice.length(), format);
            if (cached != 0L) {
                return cached;
            }
        }

        long view;
        try (MemoryStack frame = stack.push()) {
            long info = frame.ncalloc(VkBufferViewCreateInfo.ALIGNOF, 1, VkBufferViewCreateInfo.SIZEOF);
            long handle = frame.ncalloc(Long.BYTES, 1, Long.BYTES);
            VkBufferViewCreateInfo.nsType(info, VK10.VK_STRUCTURE_TYPE_BUFFER_VIEW_CREATE_INFO);
            VkBufferViewCreateInfo.nbuffer(info, buffer.vkBuffer());
            VkBufferViewCreateInfo.noffset(info, slice.offset());
            VkBufferViewCreateInfo.nrange(info, slice.length());
            VkBufferViewCreateInfo.nformat(info, format);
            VulkanUtils.crashIfFailure(device, VK10.nvkCreateBufferView(device.vkDevice(), info, MemoryUtil.NULL, handle), "Couldn't create buffer view for texel buffer");
            view = MemoryUtil.memGetLong(handle);
        }

        if (views != null && views.store(slice.offset(), slice.length(), format, view)) {
            return view;
        }
        long destroyed = view;
        encoder.queueForDestroy(() -> VK10.vkDestroyBufferView(device.vkDevice(), destroyed, null));
        return view;
    }
}
//?}
