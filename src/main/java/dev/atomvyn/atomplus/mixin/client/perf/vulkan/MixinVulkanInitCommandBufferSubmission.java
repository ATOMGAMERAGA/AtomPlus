package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 && < 26.3 {
/*import com.mojang.renderpearl.backend.vulkan.VulkanQueue;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(VulkanQueue.Submission.class)
public interface MixinVulkanInitCommandBufferSubmission {
    @Accessor("stages")
    ReferenceArrayList<?> atomplus$stages();
}
*///?}
