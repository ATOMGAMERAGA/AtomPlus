package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import dev.atomvyn.atomplus.vulkan.VulkanCommandEncoder;
import dev.atomvyn.atomplus.vulkan.VulkanQueue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(VulkanCommandEncoder.class)
public interface MixinVulkanLazyTransientEncoderAccessorBackport {
    @Accessor("submissionBuilder")
    VulkanQueue.Submission atomplus$submissionBuilder();
}
