package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import org.lwjgl.vulkan.VkCommandBuffer;
import dev.atomvyn.atomplus.client.perf.VulkanFrontSubmission;
import dev.atomvyn.atomplus.vulkan.VulkanQueue;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(VulkanQueue.Submission.class)
public abstract class MixinVulkanLazyTransientSubmissionBackport implements VulkanFrontSubmission {
    @Shadow
    private boolean closed;

    @Shadow
    @Final
    private ReferenceArrayList<Object> stages;

    @Override
    public void atomplus$executeFirst(VkCommandBuffer commandBuffer, VulkanQueue queue) {
        if (this.closed) {
            throw new IllegalStateException("Attempt to use closed Submission");
        }

        MixinVulkanLazyTransientStageAccessorBackport first = (MixinVulkanLazyTransientStageAccessorBackport) this.stages.get(0);
        if (first.atomplus$waits().isEmpty()) {
            first.atomplus$commandBuffers().add(0, commandBuffer);
            return;
        }

        Object stage = ((VulkanFrontSubmission) queue.beginSubmit()).atomplus$firstStage();
        ((MixinVulkanLazyTransientStageAccessorBackport) stage).atomplus$commandBuffers().add(commandBuffer);
        this.stages.add(0, stage);
    }

    @Override
    public Object atomplus$firstStage() {
        return this.stages.get(0);
    }
}
