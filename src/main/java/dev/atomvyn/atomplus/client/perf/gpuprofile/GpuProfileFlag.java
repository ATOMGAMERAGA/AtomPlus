package dev.atomvyn.atomplus.client.perf.gpuprofile;

public final class GpuProfileFlag {
    public static final boolean ENABLED = Boolean.getBoolean("atomplus.gpuProfiler");

    private GpuProfileFlag() {
    }
}
