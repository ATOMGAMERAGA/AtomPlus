package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

//? if < 26.1 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Window;
import com.mojang.logging.LogUtils;
import org.objectweb.asm.Opcodes;
import dev.atomvyn.atomplus.client.VulkanAvailability;
import dev.atomvyn.atomplus.vulkan.EssentialVulkan;
import dev.atomvyn.atomplus.vulkan.SodiumExtraMac;
import dev.atomvyn.atomplus.vulkan.VulkanActive;
import dev.atomvyn.atomplus.vulkan.VulkanBackend;
import dev.atomvyn.atomplus.vulkan.VulkanDevice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
public class MixinVulkanBackendListWindow {
    @Shadow private int width;
    @Shadow private int height;
    @Shadow private int framebufferWidth;
    @Shadow private int framebufferHeight;

    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwCreateWindow(IILjava/lang/CharSequence;JJ)J", remap = false))
    private void atomplus$pickVulkan(CallbackInfo ci) {
        String unavailable = VulkanAvailability.probe();
        if (unavailable != null) {
            LogUtils.getLogger().info("Vulkan backend unavailable, using OpenGL: {}", unavailable);
            return;
        }

        EssentialVulkan.registerMixins();
        VulkanActive.backend = new VulkanBackend();
        VulkanActive.backend.setWindowHints();
    }

    @Inject(method = "refreshFramebufferSize", at = @At("RETURN"))
    private void atomplus$macReduceRefresh(CallbackInfo ci) {
        this.atomplus$macReduce();
    }

    @Inject(method = "onFramebufferResize", at = @At(value = "FIELD", target = "Lcom/mojang/blaze3d/platform/Window;framebufferHeight:I", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
    private void atomplus$macReduceResize(long handle, int newWidth, int newHeight, CallbackInfo ci) {
        this.atomplus$macReduce();
    }

    @Unique
    private void atomplus$macReduce() {
        if (VulkanDevice.active != null) {
            VulkanDevice.active.markSurfaceResized();
        }
        if (VulkanActive.backend != null && SodiumExtraMac.isHighDpi(this.framebufferWidth, this.framebufferHeight, this.width, this.height) && SodiumExtraMac.enabled()) {
            this.framebufferWidth = Math.max(1, this.framebufferWidth / 2);
            this.framebufferHeight = Math.max(1, this.framebufferHeight / 2);
        }
    }

    @WrapOperation(method = "updateVsync", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwSwapInterval(I)V", remap = false))
    private void atomplus$vsync(int interval, Operation<Void> original) {
        if (VulkanDevice.active != null) {
            VulkanDevice.active.setVsync(interval != 0);
        } else {
            original.call(interval);
        }
    }
}
*///?}
