package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.FramePath;
import dev.atomvyn.atomplus.client.perf.PresentThread;
import dev.atomvyn.atomplus.client.perf.VulkanHooks;
import dev.atomvyn.atomplus.vulkan.VulkanCommandEncoder;
import dev.atomvyn.atomplus.vulkan.VulkanDevice;
import dev.atomvyn.atomplus.vulkan.compat.GpuSurface;
import dev.atomvyn.atomplus.vulkan.compat.SurfaceException;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VulkanDevice.class)
public abstract class MixinMinecraftPresentThreadBackport {
    @Shadow
    private GpuSurface surface;

    @Shadow
    private boolean surfaceNeedsReconfiguring;

    @Unique
    private boolean atomplus$imageAcquiredEarly;

    @Unique
    private SurfaceException atomplus$earlyAcquireFailure;

    @WrapOperation(method = "presentTexture", at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/compat/GpuSurface;configure(Ldev/atomvyn/atomplus/vulkan/compat/GpuSurface$Configuration;)V"))
    private void atomplus$dropEarlyBeforeConfigure(GpuSurface surface, GpuSurface.Configuration config, Operation<Void> original) {
        this.atomplus$dropEarlyAcquire(surface);
        original.call(surface, config);
    }

    @WrapOperation(method = "presentFrame", at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/compat/GpuSurface;releaseSwapchain()V"))
    private void atomplus$dropEarlyBeforeRelease(GpuSurface surface, Operation<Void> original) {
        this.atomplus$dropEarlyAcquire(surface);
        original.call(surface);
    }

    @WrapOperation(method = "close", at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/compat/GpuSurface;close()V"))
    private void atomplus$dropEarlyBeforeClose(GpuSurface surface, Operation<Void> original) {
        this.atomplus$dropEarlyAcquire(surface);
        original.call(surface);
    }

    @Inject(method = "presentFrame", at = @At("TAIL"))
    private void atomplus$acquireNextEarly(CallbackInfo ci) {
        if (!AtomPlusToggles.earlyAcquire || this.atomplus$imageAcquiredEarly || this.atomplus$earlyAcquireFailure != null)
            return;

        if (!FramePath.nextFrameAcquiresEarly(PresentThread.canDeferAcquire(this.surface)))
            return;

        if (this.surface.isAcquired() || this.surfaceNeedsReconfiguring || this.surface.isSuboptimal() || Minecraft.getInstance().getWindow().isIconified())
            return;

        try {
            this.surface.acquireNextTexture();
            this.atomplus$imageAcquiredEarly = true;
        } catch (SurfaceException exception) {
            this.atomplus$earlyAcquireFailure = exception;
        }
    }

    @Unique
    private void atomplus$dropEarlyAcquire(GpuSurface surface) {
        if (this.atomplus$imageAcquiredEarly)
            ((PresentThread.Discard) surface).atomplus$discardAcquired();

        this.atomplus$imageAcquiredEarly = false;
        this.atomplus$earlyAcquireFailure = null;
    }

    @WrapOperation(method = "presentTexture", at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/compat/GpuSurface;acquireNextTexture()V"))
    private void atomplus$measureAcquire(GpuSurface surface, Operation<Void> original) throws SurfaceException {
        if (this.atomplus$imageAcquiredEarly || this.atomplus$earlyAcquireFailure != null) {
            SurfaceException failure = this.atomplus$earlyAcquireFailure;

            this.atomplus$imageAcquiredEarly = false;
            this.atomplus$earlyAcquireFailure = null;

            if (failure != null)
                throw failure;

            return;
        }

        long acquireStart = System.nanoTime();
        try {
            original.call(surface);
        } finally {
            if (FramePath.frameUsesWorker())
                FramePath.recordAcquire(System.nanoTime() - acquireStart);
        }
    }

    @WrapOperation(method = "presentFrame", at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/VulkanCommandEncoder;submit()V"))
    private void atomplus$presentOnPresentThread(VulkanCommandEncoder encoder, Operation<Void> original) {
        FramePath.beginFrame(PresentThread.canDeferAcquire(this.surface) && VulkanHooks.allowPresentThread());
        if (this.surface.isAcquired() && !this.atomplus$imageAcquiredEarly)
            PresentThread.arm(this.surface);
        try {
            original.call(encoder);
        } finally {
            PresentThread.disarm();
        }
        FramePath.frameSubmitted();
    }

    @WrapOperation(method = "presentFrame", at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/compat/GpuSurface;isAcquired()Z"))
    private boolean atomplus$keepPresentCallSite(GpuSurface surface, Operation<Boolean> original) {
        return PresentThread.isHandedOff() || !this.atomplus$imageAcquiredEarly && original.call(surface);
    }

    @WrapOperation(method = "presentFrame", at = @At(value = "INVOKE", target = "Ldev/atomvyn/atomplus/vulkan/compat/GpuSurface;present()V"))
    private void atomplus$skipHandedOffPresent(GpuSurface surface, Operation<Void> original) {
        if (!PresentThread.takeHandedOff())
            original.call(surface);
    }
}
