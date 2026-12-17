package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 {
//? if >= 26.3 {
/*import com.mojang.renderpearl.util.TextureViewAndSampler;
*///?} else {
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
//?}
import com.mojang.blaze3d.vulkan.VulkanCommandEncoder;
import com.mojang.blaze3d.vulkan.VulkanRenderPass;
import dev.atomvyn.atomplus.client.perf.VulkanDeferral;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VulkanRenderPass.class)
public abstract class MixinVulkanSampledAttachment {
    @Shadow
    @Final
    private VulkanCommandEncoder encoder;

    //? if >= 26.3 {
    /*@Inject(method = "setUniform(ILjava/lang/Object;)V", at = @At("HEAD"))
    private void atomplus$checkSampledAttachment(int index, Object value, CallbackInfo ci) {
        if (value instanceof TextureViewAndSampler bound && (Object) this.encoder instanceof VulkanDeferral.Host host) {
            host.atomplus$sampled(bound.view());
        }
    }
    *///?} else {
    @Inject(method = "bindTexture", at = @At("HEAD"))
    private void atomplus$checkSampledAttachment(String name, GpuTextureView view, GpuSampler sampler, CallbackInfo ci) {
        if (view != null && (Object) this.encoder instanceof VulkanDeferral.Host host) {
            host.atomplus$sampled(view);
        }
    }
    //?}
}
//?}
