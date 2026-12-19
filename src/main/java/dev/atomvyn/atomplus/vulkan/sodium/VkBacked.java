package dev.atomvyn.atomplus.vulkan.sodium;

import com.mojang.renderpearl.api.buffers.GpuBuffer;

public interface VkBacked {
    GpuBuffer atomplus$gpu();

    void atomplus$gpu(GpuBuffer buffer);
}
