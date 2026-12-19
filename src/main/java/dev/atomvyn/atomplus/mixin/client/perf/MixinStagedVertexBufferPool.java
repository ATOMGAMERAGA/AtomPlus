package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.device.GpuDevice;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(targets = "net.minecraft.client.renderer.StagedVertexBuffer$GpuBufferPool")
public class MixinStagedVertexBufferPool {
    @Unique
    private static final int ATOMPLUS_MAX_IDLE_FRAMES = 60;

    @Shadow
    @Final
    private List<GpuBuffer> available;

    @Unique
    private final Reference2IntOpenHashMap<GpuBuffer> atomplus$idleFrames = new Reference2IntOpenHashMap<>();
    @Unique
    private final List<GpuBuffer> atomplus$kept = new ArrayList<>();

    @Inject(method = "acquire", at = @At("RETURN"))
    private void atomplus$resetIdle(GpuDevice device, int minSize, CallbackInfoReturnable<GpuBuffer> cir) {
        atomplus$idleFrames.removeInt(cir.getReturnValue());
    }

    @Inject(method = "endFrame", at = @At("HEAD"))
    private void atomplus$holdIdleBuffers(GpuDevice device, CallbackInfo ci) {
        for (GpuBuffer buffer : available) {
            int idle = atomplus$idleFrames.getInt(buffer) + 1;
            if (idle > ATOMPLUS_MAX_IDLE_FRAMES) {
                atomplus$idleFrames.removeInt(buffer);
                buffer.close();
            } else {
                atomplus$idleFrames.put(buffer, idle);
                atomplus$kept.add(buffer);
            }
        }
        available.clear();
    }

    @Inject(method = "endFrame", at = @At("RETURN"))
    private void atomplus$restoreIdleBuffers(GpuDevice device, CallbackInfo ci) {
        available.addAll(atomplus$kept);
        atomplus$kept.clear();
    }
}
//?}
