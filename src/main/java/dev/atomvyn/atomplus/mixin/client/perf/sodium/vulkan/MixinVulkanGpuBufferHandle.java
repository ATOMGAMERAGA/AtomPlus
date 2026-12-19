package dev.atomvyn.atomplus.mixin.client.perf.sodium.vulkan;

//? if >= 26.1 {
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import net.caffeinemc.mods.sodium.mixin.core.GlBufferAccessor;
import dev.atomvyn.atomplus.vulkan.VulkanGpuBuffer;
import dev.atomvyn.atomplus.vulkan.sodium.SodiumVulkan;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = VulkanGpuBuffer.class, remap = false)
public abstract class MixinVulkanGpuBufferHandle implements GlBufferAccessor {

    @Override
    public int sodium$getHandle() {
        SodiumVulkan.sectionTimeInfo = (GpuBuffer) (Object) this;
        return 0;
    }
}
//?}
