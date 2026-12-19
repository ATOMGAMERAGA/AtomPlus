package dev.atomvyn.atomplus.client.perf;

//? if >= 26.3 {
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;

public interface WholeBufferSlice {
    GpuBufferSlice atomplus$wholeSlice();

    void atomplus$wholeSlice(GpuBufferSlice slice);
}
//?}
