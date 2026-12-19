package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Window;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.device.GpuSurface;
import com.mojang.renderpearl.api.device.SurfaceException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
//? if < 26.3
//import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.Platform;
import org.objectweb.asm.Opcodes;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.FramePath;
import dev.atomvyn.atomplus.client.perf.PresentThread;
import dev.atomvyn.atomplus.client.perf.VulkanHooks;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinMinecraftPresentThread {

    @Shadow
    @Final
    private static Logger LOGGER;

    @Shadow
    @Final
    private Window window;

    @Shadow
    @Final
    private GpuSurface windowSurface;

    @Shadow
    @Final
    public Options options;

    @Shadow
    private boolean windowSurfaceNeedsReconfiguring;

    @Shadow
    private boolean surfaceIsInvalid;

    @Unique
    private boolean atomplus$presentThread;

    @Unique
    private boolean atomplus$acquireDeferred;

    @Unique
    private boolean atomplus$imageAcquiredEarly;

    @Unique
    private SurfaceException atomplus$earlyAcquireFailure;

    @Unique
    private boolean atomplus$frameAcquiredEarly;

    @WrapOperation(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/device/GpuSurface;isAcquired()Z", ordinal = 0))
    private boolean atomplus$startWithEarlyImage(GpuSurface surface, Operation<Boolean> original) {
        if (this.atomplus$imageAcquiredEarly)
            return false;

        return original.call(surface);
    }

    @ModifyExpressionValue(method = "renderFrame", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;windowSurfaceNeedsReconfiguring:Z", opcode = Opcodes.GETFIELD))
    private boolean atomplus$deferAcquire(boolean needsReconfiguring) {
        if (!this.atomplus$presentThread) {
            this.atomplus$presentThread = true;
            this.windowSurfaceNeedsReconfiguring = true;
            needsReconfiguring = true;
            FramePath.reset();
        }

        boolean worker = FramePath.beginFrame(PresentThread.canDeferAcquire(this.windowSurface) && VulkanHooks.allowPresentThread());

        this.atomplus$frameAcquiredEarly = this.atomplus$imageAcquiredEarly || this.atomplus$earlyAcquireFailure != null;
        this.atomplus$acquireDeferred = !needsReconfiguring && worker && !this.atomplus$frameAcquiredEarly;

        return needsReconfiguring;
    }

    @WrapOperation(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/device/GpuSurface;isSuboptimal()Z"))
    private boolean atomplus$skipDeferredSuboptimal(GpuSurface surface, Operation<Boolean> original) {
        if (this.atomplus$acquireDeferred || this.atomplus$frameAcquiredEarly)
            return false;

        return original.call(surface);
    }

    @WrapOperation(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/device/GpuSurface;configure(Lcom/mojang/renderpearl/api/device/GpuSurface$Configuration;)V"))
    private void atomplus$dropEarlyBeforeConfigure(GpuSurface surface, GpuSurface.Configuration config, Operation<Void> original) {
        this.atomplus$dropEarlyAcquire(surface);
        original.call(surface, config);
    }

    @WrapOperation(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/device/GpuSurface;acquireNextTexture()V"))
    private void atomplus$useEarlyAcquire(GpuSurface surface, Operation<Void> original) throws SurfaceException {
        if (!this.atomplus$frameAcquiredEarly) {
            original.call(surface);

            return;
        }

        SurfaceException failure = this.atomplus$earlyAcquireFailure;

        this.atomplus$frameAcquiredEarly = false;
        this.atomplus$imageAcquiredEarly = false;
        this.atomplus$earlyAcquireFailure = null;

        if (failure != null)
            throw failure;
    }

    //? if < 26.3 {
    /*@ModifyExpressionValue(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;isMinimized()Z"))
    private boolean atomplus$consumeEarlyWhenMinimized(boolean minimized) {
        // Minimizing after the early acquire would otherwise skip the acquire call that consumes its image
        return minimized && !this.atomplus$frameAcquiredEarly;
    }
    *///?}

    @ModifyExpressionValue(method = "renderFrame", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;surfaceIsInvalid:Z", opcode = Opcodes.GETFIELD))
    private boolean atomplus$skipDeferredAcquire(boolean invalid) {
        //? if >= 26.3 {
        boolean hidden = this.window.isIconified() && !this.atomplus$frameAcquiredEarly;
        if (hidden && Platform.get() == Platform.WINDOWS && this.window.isExclusiveFullscreen())
        //?} else {
        /*boolean hidden = this.window.isMinimized() && !this.atomplus$frameAcquiredEarly;
        if (hidden && Platform.get() == Platform.WINDOWS && GLFW.glfwGetWindowMonitor(this.window.handle()) != 0L)
        *///?}
            ((PresentThread.SwapchainRelease) this.windowSurface).atomplus$releaseSwapchain();
        //? if >= 26.3 {
        if (hidden)
            return true;
        //?}
        return invalid || this.atomplus$acquireDeferred;
    }

    @WrapOperation(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/device/GpuSurface;isAcquired()Z", ordinal = 1))
    private boolean atomplus$acquireBeforeBlit(GpuSurface surface, Operation<Boolean> original) {
        if (this.atomplus$acquireDeferred) {
            this.atomplus$acquireDeferred = false;
            this.atomplus$configureAndAcquire();
        }

        return original.call(surface);
    }

    @WrapOperation(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;submit()V"))
    private void atomplus$presentOnPresentThread(CommandEncoder encoder, Operation<Void> original) {
        if (!this.atomplus$presentThread) {
            original.call(encoder);

            return;
        }

        //? if >= 26.4 {
        /*// The DXGI surface has no present hand-off, so only the Vulkan swapchain may arm it
        if (PresentThread.vulkanSurface && this.windowSurface.isAcquired())
        *///?} else
        if (this.windowSurface.isAcquired())
            PresentThread.arm(this.windowSurface);

        try {
            original.call(encoder);
        } finally {
            PresentThread.disarm();
        }

        FramePath.frameSubmitted();
    }

    @WrapOperation(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/device/GpuSurface;isAcquired()Z", ordinal = 2))
    private boolean atomplus$keepPresentCallSite(GpuSurface surface, Operation<Boolean> original) {
        return PresentThread.isHandedOff() || original.call(surface);
    }

    @WrapOperation(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/device/GpuSurface;present()V"))
    private void atomplus$skipHandedOffPresent(GpuSurface surface, Operation<Void> original) {
        if (!PresentThread.takeHandedOff())
            original.call(surface);
    }

    @Inject(method = "renderFrame", at = @At("TAIL"))
    private void atomplus$acquireNextEarly(boolean advanceGameTime, CallbackInfo ci) {
        if (this.atomplus$frameAcquiredEarly)
            throw new IllegalStateException("The screen image acquired early was not used by its frame");

        if (!AtomPlusToggles.earlyAcquire || !this.atomplus$presentThread || !FramePath.nextFrameAcquiresEarly(PresentThread.canDeferAcquire(this.windowSurface)))
            return;

        if (this.windowSurface.isAcquired() || this.surfaceIsInvalid || this.windowSurfaceNeedsReconfiguring || this.windowSurface.isSuboptimal())
            return;
        //? if >= 26.3 {
        if (this.window.isIconified())
            return;
        //?} else {
        /*if (this.window.isMinimized())
            return;
        *///?}

        try {
            this.windowSurface.acquireNextTexture();
            this.atomplus$imageAcquiredEarly = true;
        } catch (SurfaceException exception) {
            this.atomplus$earlyAcquireFailure = exception;
        }
    }

    @WrapOperation(method = "close", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/device/GpuSurface;close()V"))
    private void atomplus$dropEarlyBeforeClose(GpuSurface surface, Operation<Void> original) {
        this.atomplus$dropEarlyAcquire(surface);
        original.call(surface);
    }

    @Unique
    private void atomplus$dropEarlyAcquire(GpuSurface surface) {
        if (this.atomplus$imageAcquiredEarly)
            ((PresentThread.Discard) surface).atomplus$discardAcquired();

        this.atomplus$imageAcquiredEarly = false;
        this.atomplus$earlyAcquireFailure = null;
        this.atomplus$frameAcquiredEarly = false;
    }

    @Unique
    private void atomplus$configureAndAcquire() {
        //? if >= 26.3 {
        if ((this.windowSurfaceNeedsReconfiguring || this.windowSurface.isSuboptimal() && !this.surfaceIsInvalid) && !this.window.isIconified()) {
            Window.FramebufferSize framebufferSize = this.window.queryFramebufferSize();
            GpuSurface.PresentMode presentMode = GpuSurface.PresentMode.getSupportedVsyncMode(this.windowSurface.supportedPresentModes(), this.options.enableVsync().get());
            GpuSurface.Configuration config = new GpuSurface.Configuration(framebufferSize.width(), framebufferSize.height(), presentMode);

            try {
                this.windowSurface.configure(config);
                this.surfaceIsInvalid = false;
                this.windowSurfaceNeedsReconfiguring = false;
            } catch (SurfaceException exception) {
                LOGGER.warn("Couldn't configure surface to {}", config, exception);
                this.surfaceIsInvalid = true;
            }
        }

        if (this.surfaceIsInvalid || this.window.isIconified())
            return;
        //?} else {
        /*if (this.windowSurfaceNeedsReconfiguring || this.windowSurface.isSuboptimal() && !this.surfaceIsInvalid) {
            int[] width = new int[1];
            int[] height = new int[1];

            GLFW.glfwGetFramebufferSize(this.window.handle(), width, height);

            if (width[0] != 0 || height[0] != 0) {
                GpuSurface.PresentMode presentMode = GpuSurface.PresentMode.getSupportedVsyncMode(this.windowSurface.supportedPresentModes(), this.options.enableVsync().get());
                GpuSurface.Configuration config = new GpuSurface.Configuration(width[0], height[0], presentMode);

                try {
                    this.windowSurface.configure(config);
                    this.surfaceIsInvalid = false;
                } catch (SurfaceException exception) {
                    LOGGER.warn("Couldn't configure surface to {}: {}", config, exception);
                    this.surfaceIsInvalid = true;
                }
            }

            this.windowSurfaceNeedsReconfiguring = false;
        }

        if (this.surfaceIsInvalid || this.window.isMinimized())
            return;
        *///?}

        long acquireStart = System.nanoTime();

        try {
            this.windowSurface.acquireNextTexture();
        } catch (SurfaceException ex) {
            //? if >= 26.3 {
            LOGGER.warn("Couldn't acquire next surface texture with config {}", this.windowSurface.currentConfiguration(), ex);
            //?} else {
            /*LOGGER.warn("Couldn't acquire next surface texture with config {}: {}", this.windowSurface.currentConfiguration(), ex);
            *///?}
            this.surfaceIsInvalid = true;
            this.windowSurfaceNeedsReconfiguring = true;
        }

        FramePath.recordAcquire(System.nanoTime() - acquireStart);
    }
}
//?}
