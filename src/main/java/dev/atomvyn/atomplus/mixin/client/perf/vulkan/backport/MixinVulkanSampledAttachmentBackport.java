package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import dev.atomvyn.atomplus.client.perf.VulkanDeferral;
import dev.atomvyn.atomplus.vulkan.VulkanCommandEncoder;
import dev.atomvyn.atomplus.vulkan.VulkanRenderPass;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VulkanRenderPass.class)
public abstract class MixinVulkanSampledAttachmentBackport {
    @Shadow
    @Final
    private VulkanCommandEncoder encoder;

    @Inject(method = "bindTexture", at = @At("HEAD"))
    private void atomplus$checkSampledAttachment(String name, GpuTextureView view, GpuSampler sampler, CallbackInfo ci) {
        if (view != null && (Object) this.encoder instanceof VulkanDeferral.Host host) {
            host.atomplus$sampled(view);
        }
    }
}
