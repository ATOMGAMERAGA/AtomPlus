package dev.atomvyn.atomplus.mixin.client.perf.gpuprofile;

//? if >= 26.2 {
import com.mojang.renderpearl.backend.vulkan.VulkanCommandEncoder;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(VulkanCommandEncoder.class)
public interface VulkanCommandEncoderInvoker {
    @Invoker("endCommandBuffer")
    void atomplus$endCommandBuffer();

    @Accessor("currentCommandBuffer")
    @Nullable VkCommandBuffer atomplus$currentCommandBuffer();
}
//?}
