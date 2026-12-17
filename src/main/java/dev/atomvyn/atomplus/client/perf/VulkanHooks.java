package dev.atomvyn.atomplus.client.perf;

//? if >= 1.21.11 {
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkDeviceCreateInfo;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPresentInfoKHR;
import org.lwjgl.vulkan.VkQueue;
import org.lwjgl.vulkan.VkSubmitInfo2;
import org.lwjgl.vulkan.VkSwapchainCreateInfoKHR;
import dev.atomvyn.atomplus.api.AtomPlusVulkanHooks;

public final class VulkanHooks {
    private static final AtomPlusVulkanHooks[] HOOKS = FabricLoader.getInstance()
        .getEntrypoints(AtomPlusVulkanHooks.ENTRYPOINT, AtomPlusVulkanHooks.class)
        .toArray(AtomPlusVulkanHooks[]::new);

    private VulkanHooks() {
    }

    public static void beforeCreateDevice(VkPhysicalDevice physicalDevice, VkDeviceCreateInfo info, MemoryStack stack) {
        for (AtomPlusVulkanHooks hooks : HOOKS)
            hooks.beforeCreateDevice(physicalDevice, info, stack);
    }

    public static void beforeCreateSwapchain(VkDevice device, VkSwapchainCreateInfoKHR info, MemoryStack stack) {
        for (AtomPlusVulkanHooks hooks : HOOKS)
            hooks.beforeCreateSwapchain(device, info, stack);
    }

    public static void afterCreateSwapchain(VkDevice device, long swapchain, MemoryStack stack) {
        for (AtomPlusVulkanHooks hooks : HOOKS)
            hooks.afterCreateSwapchain(device, swapchain, stack);
    }

    public static void beforeDestroySwapchain(VkDevice device, long swapchain) {
        for (AtomPlusVulkanHooks hooks : HOOKS)
            hooks.beforeDestroySwapchain(device, swapchain);
    }

    public static void beforeQueueSubmit(VkQueue queue, VkSubmitInfo2.Buffer submits, MemoryStack stack) {
        for (AtomPlusVulkanHooks hooks : HOOKS)
            hooks.beforeQueueSubmit(queue, submits, stack);
    }

    public static void beforePresent(VkQueue queue, VkPresentInfoKHR info, MemoryStack stack) {
        for (AtomPlusVulkanHooks hooks : HOOKS)
            hooks.beforePresent(queue, info, stack);
    }

    public static void afterPresent(VkQueue queue, VkPresentInfoKHR info, int result, MemoryStack stack) {
        for (AtomPlusVulkanHooks hooks : HOOKS)
            hooks.afterPresent(queue, info, result, stack);
    }

    public static boolean allowPresentThread() {
        for (AtomPlusVulkanHooks hooks : HOOKS)
            if (!hooks.allowPresentThread())
                return false;

        return true;
    }

    public static void frameHandedOff() {
        for (AtomPlusVulkanHooks hooks : HOOKS)
            hooks.frameHandedOff();
    }

    public static void presentingHandedOffFrame() {
        for (AtomPlusVulkanHooks hooks : HOOKS)
            hooks.presentingHandedOffFrame();
    }
}
//?}
