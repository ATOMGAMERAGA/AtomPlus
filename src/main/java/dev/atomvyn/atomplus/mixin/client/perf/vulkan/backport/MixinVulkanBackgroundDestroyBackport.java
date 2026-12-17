package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import dev.atomvyn.atomplus.client.perf.BackgroundDestroyer;
import dev.atomvyn.atomplus.vulkan.Destroyable;
import dev.atomvyn.atomplus.vulkan.DestructionQueue;
import dev.atomvyn.atomplus.vulkan.VulkanCommandEncoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(VulkanCommandEncoder.class)
public abstract class MixinVulkanBackgroundDestroyBackport {
    @SuppressWarnings("unchecked")
    @ModifyArg(
        method = "<init>",
        at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/DestructionQueue;<init>(ILdev/atomvyn/atomplus/vulkan/DestructionQueue$Destroyer;)V"),
        index = 1
    )
    private DestructionQueue.Destroyer<?> atomplus$destroyInBackground(DestructionQueue.Destroyer<?> destroyer) {
        return new BackgroundDestroyer((DestructionQueue.Destroyer<Destroyable>) destroyer);
    }
}
