package dev.atomvyn.atomplus.vulkan.compat;

import dev.atomvyn.atomplus.vulkan.compat.BlendFactor;
import dev.atomvyn.atomplus.vulkan.compat.BlendOp;

public record BlendEquation(BlendFactor sourceFactor, BlendFactor destFactor, BlendOp op) {
}
