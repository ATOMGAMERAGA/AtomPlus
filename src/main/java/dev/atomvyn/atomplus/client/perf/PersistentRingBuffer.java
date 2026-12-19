package dev.atomvyn.atomplus.client.perf;

//? if >= 1.21.8 {
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.renderer.MappableRingBuffer;

import java.nio.ByteBuffer;

public interface PersistentRingBuffer {
@Nullable ByteBuffer atomplus$persistentData(GpuBuffer buffer);

    static @Nullable ByteBuffer persistentData(MappableRingBuffer ring, GpuBuffer buffer) {
        return ring instanceof PersistentRingBuffer persistent ? persistent.atomplus$persistentData(buffer) : null;
    }
}
//?}
