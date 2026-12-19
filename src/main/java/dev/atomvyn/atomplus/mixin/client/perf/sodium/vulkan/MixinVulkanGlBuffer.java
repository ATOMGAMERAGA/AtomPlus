package dev.atomvyn.atomplus.mixin.client.perf.sodium.vulkan;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import net.caffeinemc.mods.sodium.client.gl.buffer.GlBuffer;
import dev.atomvyn.atomplus.vulkan.VulkanActive;
import dev.atomvyn.atomplus.vulkan.sodium.VkBacked;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GlBuffer.class, remap = false)
public class MixinVulkanGlBuffer implements VkBacked {

    @Unique
    private GpuBuffer atomplus$gpu;

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL20C;glGenBuffers()I"))
    private static int atomplus$noGlHandle(Operation<Integer> original) {
        return VulkanActive.active ? 0 : original.call();
    }

    @Override
    public GpuBuffer atomplus$gpu() {
        return this.atomplus$gpu;
    }

    @Override
    public void atomplus$gpu(GpuBuffer buffer) {
        this.atomplus$gpu = buffer;
    }
}
