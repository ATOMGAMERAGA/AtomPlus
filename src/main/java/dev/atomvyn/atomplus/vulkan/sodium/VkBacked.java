package dev.atomvyn.atomplus.vulkan.sodium;

import com.mojang.blaze3d.buffers.GpuBuffer;

public interface VkBacked {
    GpuBuffer atomplus$gpu();

    void atomplus$gpu(GpuBuffer buffer);
}
