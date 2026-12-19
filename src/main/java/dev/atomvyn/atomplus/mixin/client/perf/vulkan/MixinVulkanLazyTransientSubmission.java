package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 {
import com.mojang.renderpearl.backend.vulkan.VulkanQueue;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import org.lwjgl.vulkan.VkCommandBuffer;
import dev.atomvyn.atomplus.client.perf.VulkanFrontSubmission;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(VulkanQueue.Submission.class)
public abstract class MixinVulkanLazyTransientSubmission implements VulkanFrontSubmission {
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

        MixinVulkanLazyTransientStageAccessor first = (MixinVulkanLazyTransientStageAccessor) this.stages.get(0);

        if (first.atomplus$waits().isEmpty()) {
            first.atomplus$commandBuffers().add(0, commandBuffer);
            return;
        }

        Object stage = ((VulkanFrontSubmission) queue.beginSubmit()).atomplus$firstStage();

        ((MixinVulkanLazyTransientStageAccessor) stage).atomplus$commandBuffers().add(commandBuffer);
        this.stages.add(0, stage);
    }

    @Override
    public Object atomplus$firstStage() {
        return this.stages.get(0);
    }
}
//?}
