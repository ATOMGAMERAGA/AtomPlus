package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 && < 26.3 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPassBackend;
import com.mojang.blaze3d.vulkan.VulkanRenderPass;
import dev.atomvyn.atomplus.client.perf.IrisShaders;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(RenderPass.class)
public abstract class MixinRenderPassPipelineSkip {
    @Shadow
    @Final
    private RenderPassBackend backend;

    @Unique
    private RenderPipeline atomplus$requestedPipeline;

    @Unique
    private byte atomplus$backendKind;

    @Unique
    private boolean atomplus$tracksBackend() {
        byte kind = this.atomplus$backendKind;
        if (kind == 0) {
            boolean tracked = this.backend instanceof VulkanRenderPass
                || "com.mojang.blaze3d.opengl.GlRenderPass".equals(this.backend.getClass().getName()) && !IrisShaders.packInUse();
            kind = this.atomplus$backendKind = (byte) (tracked ? 1 : 2);
        }
        return kind == 1;
    }

    @WrapMethod(method = "setPipeline")
    private void atomplus$skipRebind(RenderPipeline pipeline, Operation<Void> original) {
        if (pipeline != null && pipeline == this.atomplus$requestedPipeline) {
            return;
        }
        this.atomplus$requestedPipeline = null;
        original.call(pipeline);
        if (this.atomplus$tracksBackend()) {
            this.atomplus$requestedPipeline = pipeline;
        }
    }
}
//?}
