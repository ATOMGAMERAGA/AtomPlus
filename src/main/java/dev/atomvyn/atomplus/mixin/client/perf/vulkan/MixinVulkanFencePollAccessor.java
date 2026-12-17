package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 {
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = {"com.mojang.blaze3d.vulkan.VulkanCommandEncoder$1", "com.mojang.blaze3d.opengl.GlFence"})
public interface MixinVulkanFencePollAccessor {
    @Accessor("submitIndex")
    long atomplus$submitIndex();
}
//?}
