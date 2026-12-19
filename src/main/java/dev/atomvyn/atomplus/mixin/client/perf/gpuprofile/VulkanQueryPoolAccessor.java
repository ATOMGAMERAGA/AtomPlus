package dev.atomvyn.atomplus.mixin.client.perf.gpuprofile;

//? if >= 26.2 {
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanQueryPool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(VulkanQueryPool.class)
public interface VulkanQueryPoolAccessor {
    @Invoker("vkQueryPool")
    long atomplus$vkQueryPool();

    @Accessor("device")
    VulkanDevice atomplus$device();
}
//?}
