package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.8 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import net.minecraft.client.renderer.GlobalSettingsUniform;
import net.minecraft.client.renderer.MappableRingBuffer;
import dev.atomvyn.atomplus.client.perf.UniformRing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.ByteBuffer;

@Mixin(GlobalSettingsUniform.class)
public abstract class MixinGlobalSettingsUniformRing {
    @Unique
    private MappableRingBuffer atomplus$ring;

    @Unique
    private GpuBuffer atomplus$written;

    @WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;writeToBuffer(Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Ljava/nio/ByteBuffer;)V"))
    private void atomplus$writeRing(CommandEncoder encoder, GpuBufferSlice slice, ByteBuffer data, Operation<Void> original) {
        if (this.atomplus$ring == null) {
            this.atomplus$ring = new MappableRingBuffer(() -> "Global Settings UBO", GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE, GlobalSettingsUniform.UBO_SIZE);
        }
        this.atomplus$written = UniformRing.write(this.atomplus$ring, data);
        if (this.atomplus$written == null) {
            original.call(encoder, slice, data);
        }
    }

    @ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setGlobalSettingsUniform(Lcom/mojang/renderpearl/api/buffers/GpuBuffer;)V"))
    private GpuBuffer atomplus$bindRing(GpuBuffer buffer) {
        GpuBuffer written = this.atomplus$written;
        this.atomplus$written = null;
        return written != null ? written : buffer;
    }

    @Inject(method = "close", at = @At("RETURN"))
    private void atomplus$closeRing(CallbackInfo ci) {
        if (this.atomplus$ring != null) {
            this.atomplus$ring.close();
            this.atomplus$ring = null;
        }
    }
}
//?}
