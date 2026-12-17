package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.atomvyn.atomplus.client.perf.FramePath;
import dev.atomvyn.atomplus.client.perf.PresentThread;
import dev.atomvyn.atomplus.vulkan.VulkanCommandEncoder;
import dev.atomvyn.atomplus.vulkan.VulkanQueue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(VulkanCommandEncoder.class)
public abstract class MixinVulkanCommandEncoderPresentThreadBackport {
    @WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/VulkanCommandEncoder;awaitSubmitCompletion(JJ)Z"))
    private boolean atomplus$measureGpuWait(VulkanCommandEncoder encoder, long submitIndex, long timeout, Operation<Boolean> original) {
        long start = System.nanoTime();
        boolean result = original.call(encoder, submitIndex, timeout);
        FramePath.recordGpuWait(System.nanoTime() - start);
        return result;
    }

    @WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/VulkanQueue$Submission;close()V"))
    private void atomplus$submitOnPresentThread(VulkanQueue.Submission submission, Operation<Void> original) {
        if (!PresentThread.isArmed()) {
            original.call(submission);
            return;
        }
        PresentThread.handOff(submission);
    }
}
