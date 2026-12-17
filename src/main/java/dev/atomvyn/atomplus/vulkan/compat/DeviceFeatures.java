package dev.atomvyn.atomplus.vulkan.compat;

public record DeviceFeatures(
  boolean shaderDrawParameters,
  boolean multiDrawDirectInterleaved,
  boolean multiDrawDirectSeparate,
  boolean multiDrawIndirect,
  boolean drawIndirect,
  boolean nonZeroFirstInstance,
  boolean persistentMapping
) {
}
