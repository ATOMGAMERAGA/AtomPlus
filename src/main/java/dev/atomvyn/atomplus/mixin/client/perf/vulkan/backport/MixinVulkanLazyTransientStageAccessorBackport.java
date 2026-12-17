package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import org.lwjgl.vulkan.VkCommandBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(targets = "dev.atomvyn.atomplus.vulkan.VulkanQueue$Submission$SubmitStage")
public interface MixinVulkanLazyTransientStageAccessorBackport {
    @Accessor("waits")
    List<?> atomplus$waits();

    @Accessor("commandBuffers")
    List<VkCommandBuffer> atomplus$commandBuffers();
}
