package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import dev.atomvyn.atomplus.client.perf.TexelViewCache;
import dev.atomvyn.atomplus.vulkan.VulkanDevice;
import dev.atomvyn.atomplus.vulkan.VulkanGpuBuffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VulkanGpuBuffer.Direct.class)
public abstract class MixinVulkanTexelViewCacheBackport implements TexelViewCache {
    @Shadow
    @Final
    protected VulkanDevice device;

    @Unique
    private TexelViewCache.Views atomplus$texelViews;

    @Override
    public TexelViewCache.Views atomplus$texelViews() {
        if (this.atomplus$texelViews == null) {
            this.atomplus$texelViews = new TexelViewCache.Views();
        }
        return this.atomplus$texelViews;
    }

    @Inject(method = "destroy()V", at = @At("HEAD"))
    private void atomplus$destroyTexelViews(CallbackInfo ci) {
        if (this.atomplus$texelViews != null) {
            this.atomplus$texelViews.destroy(this.device.vkDevice());
            this.atomplus$texelViews = null;
        }
    }
}
