package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import dev.atomvyn.atomplus.client.perf.BackgroundDestroyer;
import dev.atomvyn.atomplus.vulkan.VulkanDevice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VulkanDevice.class)
public abstract class MixinVulkanBackgroundDestroyDrainBackport {
    @Inject(method = "close", at = @At(value = "INVOKE", target = "Lorg/lwjgl/util/vma/Vma;vmaDestroyAllocator(J)V"))
    private void atomplus$finishBackgroundDestroys(CallbackInfo ci) {
        BackgroundDestroyer.drain();
    }
}
