package dev.atomvyn.atomplus.client.perf;

//? if >= 1.21.11 {
//? if >= 26.2 {
import com.mojang.renderpearl.backend.vulkan.VulkanQueue;
//?} else
/*import dev.atomvyn.atomplus.vulkan.VulkanQueue;*/
import org.lwjgl.vulkan.VkCommandBuffer;

public interface VulkanFrontSubmission {
    void atomplus$executeFirst(VkCommandBuffer commandBuffer, VulkanQueue queue);

    Object atomplus$firstStage();
}
//?}
