package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.8 && < 26.2 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.systems.CommandEncoder;
import net.minecraft.client.renderer.MappableRingBuffer;
import dev.atomvyn.atomplus.client.perf.FenceBatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MappableRingBuffer.class)
public abstract class MixinFenceBatchRingBuffer {
    // Skips original on purpose: FenceBatcher creates one shared fence for the whole frame later
    @WrapOperation(method = "rotate", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/CommandEncoder;createFence()Lcom/mojang/blaze3d/buffers/GpuFence;"))
    private GpuFence atomplus$deferFence(CommandEncoder encoder, Operation<GpuFence> original) {
        return FenceBatcher.defer(this);
    }
}
*///?}
