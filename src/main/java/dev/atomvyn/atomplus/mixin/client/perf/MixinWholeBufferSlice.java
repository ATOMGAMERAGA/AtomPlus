package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.8 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
//? if >= 26.3
import dev.atomvyn.atomplus.client.perf.WholeBufferSlice;
import org.spongepowered.asm.mixin.Mixin;
//? if < 26.3
//import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

//? if >= 26.3 {
@Mixin(GpuBuffer.class)
public interface MixinWholeBufferSlice {
    @WrapOperation(method = "slice()Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;", at = @At(value = "NEW", target = "com/mojang/renderpearl/api/buffers/GpuBufferSlice"))
    private GpuBufferSlice atomplus$cachedWholeSlice(GpuBuffer buffer, long offset, long length, Operation<GpuBufferSlice> original) {
        if (!(this instanceof WholeBufferSlice cache)) {
            return original.call(buffer, offset, length);
        }
        GpuBufferSlice slice = cache.atomplus$wholeSlice();
        if (slice == null) {
            cache.atomplus$wholeSlice(slice = original.call(buffer, offset, length));
        }
        return slice;
    }
}
//?} else if < 26.2 {
/*@Mixin(GpuBuffer.class)
public abstract class MixinWholeBufferSlice {
    @Unique
    private GpuBufferSlice atomplus$wholeSlice;

    @WrapOperation(method = "slice()Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;", at = @At(value = "NEW", target = "com/mojang/renderpearl/api/buffers/GpuBufferSlice"))
    private GpuBufferSlice atomplus$cachedWholeSlice(GpuBuffer buffer, long offset, long length, Operation<GpuBufferSlice> original) {
        GpuBufferSlice slice = this.atomplus$wholeSlice;
        if (slice == null) {
            this.atomplus$wholeSlice = slice = original.call(buffer, offset, length);
        }
        return slice;
    }
}
*///?}
//?}
