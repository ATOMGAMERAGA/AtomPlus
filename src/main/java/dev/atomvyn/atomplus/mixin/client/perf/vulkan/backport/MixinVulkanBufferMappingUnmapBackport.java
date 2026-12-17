package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.atomvyn.atomplus.client.perf.VulkanBufferMapping;
import dev.atomvyn.atomplus.vulkan.VulkanGpuBuffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "dev.atomvyn.atomplus.vulkan.VulkanGpuBuffer$Direct$1")
public abstract class MixinVulkanBufferMappingUnmapBackport {
    @Shadow
    @Final
    VulkanGpuBuffer.Direct this$0;

    @WrapWithCondition(
            method = "run()V",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/util/vma/Vma;vmaUnmapMemory(JJ)V")
    )
    private boolean atomplus$keepPersistentMapping(long allocator, long allocation) {
        return !((VulkanBufferMapping) this.this$0).atomplus$isPersistentlyMapped();
    }
}
