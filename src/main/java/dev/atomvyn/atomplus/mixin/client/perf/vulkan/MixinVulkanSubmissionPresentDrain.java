package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 {
import com.mojang.renderpearl.backend.vulkan.VulkanQueue;
import dev.atomvyn.atomplus.client.perf.PresentThread;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VulkanQueue.Submission.class)
public abstract class MixinVulkanSubmissionPresentDrain {

    @Inject(method = "close", at = @At("HEAD"))
    private void atomplus$drainPresentThread(CallbackInfo ci) {
        PresentThread.drain();
    }
}
//?}
