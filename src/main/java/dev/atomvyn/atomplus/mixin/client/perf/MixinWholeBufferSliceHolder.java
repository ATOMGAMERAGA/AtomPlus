package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.3 {
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.backend.common.BaseGpuBuffer;
import dev.atomvyn.atomplus.client.perf.WholeBufferSlice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BaseGpuBuffer.class)
public abstract class MixinWholeBufferSliceHolder implements WholeBufferSlice {
    @Unique
    private GpuBufferSlice atomplus$wholeSlice;

    @Override
    public GpuBufferSlice atomplus$wholeSlice() {
        return this.atomplus$wholeSlice;
    }

    @Override
    public void atomplus$wholeSlice(GpuBufferSlice slice) {
        this.atomplus$wholeSlice = slice;
    }
}
//?}
