package dev.atomvyn.atomplus.mixin.client.perf.iris;

//? if >= 26.3 {
/*import dev.atomvyn.atomplus.client.perf.VulkanDynamicState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.vulkan.VulkanCommandBridge", remap = false)
public class MixinIrisVulkanRawCommands {
    @Inject(method = "commandBuffer", at = @At("HEAD"), require = 0)
    private static void atomplus$forgetDynamicState(CallbackInfoReturnable<Object> cir) {
        VulkanDynamicState.reset();
    }
}
*///?}
