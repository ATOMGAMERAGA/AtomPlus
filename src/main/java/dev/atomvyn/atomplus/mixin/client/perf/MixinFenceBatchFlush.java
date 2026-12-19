package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.8 && < 26.2 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import dev.atomvyn.atomplus.client.perf.FenceBatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderSystem.class)
public abstract class MixinFenceBatchFlush {
    @Inject(method = "flipFrame", at = {
        @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwSwapBuffers(J)V", shift = At.Shift.AFTER, remap = false),
        @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/device/GpuDevice;presentFrame()V", shift = At.Shift.AFTER)
    })
    private static void atomplus$swapped(CallbackInfo ci) {
        FenceBatcher.swapped();
    }

    @Inject(method = "flipFrame", at = @At("RETURN"))
    private static void atomplus$flushFences(CallbackInfo ci) {
        FenceBatcher.flush();
    }
}
*///?}
