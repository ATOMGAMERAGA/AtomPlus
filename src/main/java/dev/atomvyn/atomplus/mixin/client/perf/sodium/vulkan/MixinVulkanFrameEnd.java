package dev.atomvyn.atomplus.mixin.client.perf.sodium.vulkan;

import net.minecraft.client.renderer.LevelRenderer;
import dev.atomvyn.atomplus.vulkan.VulkanActive;
import dev.atomvyn.atomplus.vulkan.sodium.SodiumVulkan;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class MixinVulkanFrameEnd {

    @Inject(method = "endFrame", at = @At("RETURN"))
    private void atomplus$rotateDrawContext(CallbackInfo ci) {
        if (VulkanActive.active)
            SodiumVulkan.endFrame();
    }
}
