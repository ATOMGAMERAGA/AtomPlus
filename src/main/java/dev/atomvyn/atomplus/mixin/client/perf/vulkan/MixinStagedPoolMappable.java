package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.GpuDevice;
import dev.atomvyn.atomplus.client.perf.VmaPolicy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Supplier;

@Mixin(targets = "net.minecraft.client.renderer.StagedVertexBuffer$GpuBufferPool")
public abstract class MixinStagedPoolMappable {
    @WrapOperation(
        method = "acquire",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/GpuDevice;createBuffer(Ljava/util/function/Supplier;IJ)Lcom/mojang/blaze3d/buffers/GpuBuffer;")
    )
    private GpuBuffer atomplus$createMappable(GpuDevice device, Supplier<String> label, int usage, long size, Operation<GpuBuffer> original) {
        boolean frameGeometry = usage == (GpuBuffer.USAGE_COPY_DST | GpuBuffer.USAGE_VERTEX) || usage == (GpuBuffer.USAGE_COPY_DST | GpuBuffer.USAGE_INDEX);
        if (frameGeometry) {
            usage |= GpuBuffer.USAGE_MAP_WRITE;
        }
        int finalUsage = usage;
        return VmaPolicy.pooled(() -> original.call(device, label, finalUsage, size));
    }
}
//?}
