package dev.atomvyn.atomplus.mixin.client.perf.sodium.vulkan;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.caffeinemc.mods.sodium.client.gl.device.CommandList;
import net.caffeinemc.mods.sodium.client.gl.device.GLRenderDevice;
import dev.atomvyn.atomplus.vulkan.VulkanActive;
import dev.atomvyn.atomplus.vulkan.sodium.VkCommandList;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = GLRenderDevice.class, remap = false)
public class MixinVulkanRenderDevice {

    @WrapMethod(method = "createCommandList")
    private CommandList atomplus$vulkanCommandList(Operation<CommandList> original) {
        return VulkanActive.active ? VkCommandList.INSTANCE : original.call();
    }
}
