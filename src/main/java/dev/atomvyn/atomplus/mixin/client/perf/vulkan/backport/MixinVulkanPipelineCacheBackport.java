package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import org.lwjgl.vulkan.VkDevice;
import dev.atomvyn.atomplus.client.perf.VulkanPipelineCache;
import dev.atomvyn.atomplus.vulkan.VulkanDevice;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VulkanDevice.class)
public abstract class MixinVulkanPipelineCacheBackport implements VulkanPipelineCache.Holder {
    @Shadow
    @Final
    private VkDevice vkDevice;

    @Unique
    private final VulkanPipelineCache atomplus$pipelineCache = new VulkanPipelineCache();

    @Override
    public VulkanPipelineCache atomplus$pipelineCache() {
        return this.atomplus$pipelineCache;
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void atomplus$createPipelineCache(CallbackInfo ci) {
        this.atomplus$pipelineCache.create(this.vkDevice);
    }

    @Inject(method = "close", at = @At(value = "INVOKE", target = "Lorg/lwjgl/vulkan/VK12;vkDestroyDevice(Lorg/lwjgl/vulkan/VkDevice;Lorg/lwjgl/vulkan/VkAllocationCallbacks;)V"))
    private void atomplus$destroyPipelineCache(CallbackInfo ci) {
        this.atomplus$pipelineCache.destroy(this.vkDevice);
    }
}
