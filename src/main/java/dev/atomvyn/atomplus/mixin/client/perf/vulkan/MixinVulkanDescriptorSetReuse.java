package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.4 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.backend.vulkan.VulkanCommandEncoder;
import com.mojang.renderpearl.backend.vulkan.VulkanConst;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanGpuBuffer;
import com.mojang.renderpearl.backend.vulkan.VulkanGpuSampler;
import com.mojang.renderpearl.backend.vulkan.VulkanGpuTextureView;
import com.mojang.renderpearl.backend.vulkan.VulkanRenderPass;
import com.mojang.renderpearl.backend.vulkan.VulkanRenderPipeline;
import com.mojang.renderpearl.util.TextureViewAndSampler;
import it.unimi.dsi.fastutil.objects.ReferenceList;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.objectweb.asm.Opcodes;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.DescriptorSetCache;
import dev.atomvyn.atomplus.client.perf.VulkanDescriptorWrites;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

// 26.4 replaced push descriptors with a newly allocated and written descriptor set for every binding change
@Mixin(VulkanRenderPass.class)
public abstract class MixinVulkanDescriptorSetReuse {
    @Shadow
    @Final
    private VulkanDevice device;

    @Shadow
    @Final
    private VulkanCommandEncoder encoder;

    @Shadow
    @Final
    private VkCommandBuffer commandBuffer;

    @Shadow
    protected VulkanRenderPipeline pipeline;

    @Shadow
    private boolean anyDescriptorDirty;

    @Shadow
    @Final
    protected ReferenceList<Object> uniforms;

    @ModifyExpressionValue(method = "pushDescriptors", at = @At(value = "FIELD", target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanRenderPass;anyDescriptorDirty:Z", opcode = Opcodes.GETFIELD, ordinal = 0))
    private boolean atomplus$bindDescriptors(boolean dirty) {
        return dirty && !(AtomPlusToggles.descriptorSetReuse && this.pipeline != null && this.atomplus$bind());
    }

    // false leaves the draw to vanilla, which reports the missing binding
    @Unique
    private boolean atomplus$bind() {
        VulkanDescriptorWrites.SetCacheHolder holder = (VulkanDescriptorWrites.SetCacheHolder) this.encoder;
        DescriptorSetCache cache = holder.atomplus$descriptorSets();
        List<CompiledRenderPipeline.CreateInfo.Uniform> entries = this.pipeline.uniforms();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            cache.begin(this.pipeline.descriptorSetLayout());
            for (int index = 0; index < entries.size(); index++) {
                CompiledRenderPipeline.CreateInfo.Uniform entry = entries.get(index);
                Object value = this.uniforms.get(entry.binding());
                if (value == null) {
                    return false;
                }
                switch (entry.type()) {
                    case UNIFORM_BUFFER -> {
                        GpuBufferSlice slice = (GpuBufferSlice) value;
                        cache.add(((VulkanGpuBuffer) slice.buffer()).vkBuffer(), slice.offset(), slice.length());
                    }
                    case COMBINED_IMAGE_SAMPLER -> {
                        TextureViewAndSampler texture = (TextureViewAndSampler) value;
                        cache.add(((VulkanGpuSampler) texture.sampler()).vkSampler(), ((VulkanGpuTextureView) texture.view()).vkImageView(), 0L);
                    }
                    case TEXEL_BUFFER ->
                        cache.add(VulkanDescriptorWrites.texelView(stack, (GpuBufferSlice) value, VulkanConst.toVk(entry.gpuFormat()), this.device, this.encoder), 0L, 0L);
                    case INPUT_ATTACHMENT -> cache.add(0L, ((VulkanGpuTextureView) value).vkImageView(), 0L);
                }
            }
            VulkanDescriptorWrites.bind(stack, holder, cache, this.device, this.commandBuffer, this.pipeline, entries);
        }
        this.anyDescriptorDirty = false;
        return true;
    }
}
//?}
