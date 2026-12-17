package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import dev.atomvyn.atomplus.client.perf.PresentThread;
import dev.atomvyn.atomplus.vulkan.VulkanQueue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VulkanQueue.class)
public abstract class MixinVulkanQueuePresentDrainBackport {
    @Inject(method = "waitIdle", at = @At("HEAD"))
    private void atomplus$drainPresentThread(CallbackInfo ci) {
        PresentThread.drain();
    }
}
