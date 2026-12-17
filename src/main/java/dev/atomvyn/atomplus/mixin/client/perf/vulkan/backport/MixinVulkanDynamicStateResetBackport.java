package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import org.lwjgl.vulkan.VkCommandBuffer;
import dev.atomvyn.atomplus.client.perf.VulkanDynamicState;
import dev.atomvyn.atomplus.vulkan.VulkanCommandEncoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VulkanCommandEncoder.class)
public abstract class MixinVulkanDynamicStateResetBackport {
    @Inject(method = "allocateAndBeginTransientCommandBuffer", at = @At("HEAD"))
    private void atomplus$forgetDynamicState(CallbackInfoReturnable<VkCommandBuffer> cir) {
        VulkanDynamicState.reset();
    }
}
