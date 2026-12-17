package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.5 {
//? if < 26.4
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
//? if >= 26.3 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
*///?}
//? if >= 26.4 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?}
//? if >= 26.3 && < 26.4 {
/*import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.textures.GpuTextureView;
import org.joml.Vector4fc;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;
*///?}
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.SkyRenderer;
import dev.atomvyn.atomplus.client.perf.SkyFarPlane;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public abstract class MixinSkyFarPlane {
    //? if >= 26.4 {
    /*@WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderPipelines;sky(Lnet/minecraft/client/renderer/RenderPipelines$SkyParameters;)Lcom/mojang/blaze3d/pipeline/RenderPipeline;"))
    private RenderPipeline atomplus$farSky(RenderPipelines.SkyParameters parameters, Operation<RenderPipeline> original) {
        RenderPipeline pipeline = original.call(parameters);
        return SkyFarPlane.isDrawing() ? SkyFarPlane.far(parameters.element(), pipeline) : pipeline;
    }
    *///?} else {
    @ModifyExpressionValue(method = "*", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderPipelines;SKY:Lcom/mojang/blaze3d/pipeline/RenderPipeline;"))
    private RenderPipeline atomplus$farSky(RenderPipeline pipeline) {
        return SkyFarPlane.isDrawing() ? SkyFarPlane.Pipelines.SKY : pipeline;
    }

    @ModifyExpressionValue(method = "*", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderPipelines;STARS:Lcom/mojang/blaze3d/pipeline/RenderPipeline;"))
    private RenderPipeline atomplus$farStars(RenderPipeline pipeline) {
        return SkyFarPlane.isDrawing() ? SkyFarPlane.Pipelines.STARS : pipeline;
    }

    @ModifyExpressionValue(method = "*", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderPipelines;SUNRISE_SUNSET:Lcom/mojang/blaze3d/pipeline/RenderPipeline;"))
    private RenderPipeline atomplus$farSunrise(RenderPipeline pipeline) {
        return SkyFarPlane.isDrawing() ? SkyFarPlane.Pipelines.SUNRISE_SUNSET : pipeline;
    }

    @ModifyExpressionValue(method = "*", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderPipelines;CELESTIAL:Lcom/mojang/blaze3d/pipeline/RenderPipeline;"))
    private RenderPipeline atomplus$farCelestial(RenderPipeline pipeline) {
        return SkyFarPlane.isDrawing() ? SkyFarPlane.celestial() : pipeline;
    }
    //?}

    @Inject(method = "renderSun", at = @At("HEAD"))
    private void atomplus$sunStart(CallbackInfo ci) {
        SkyFarPlane.drawingSun(true);
    }

    @Inject(method = "renderSun", at = @At("RETURN"))
    private void atomplus$sunEnd(CallbackInfo ci) {
        SkyFarPlane.drawingSun(false);
    }

    //? if >= 26.3 && < 26.4 {
    /*@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/CommandEncoder;createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/blaze3d/textures/GpuTextureView;Ljava/util/Optional;Lcom/mojang/blaze3d/textures/GpuTextureView;Ljava/util/OptionalDouble;)Lcom/mojang/blaze3d/systems/RenderPass;"))
    private RenderPass atomplus$drawInMainPass(CommandEncoder encoder, Supplier<String> label, GpuTextureView color, Optional<Vector4fc> clearColor, GpuTextureView depth, OptionalDouble clearDepth, Operation<RenderPass> original) {
        RenderPass host = SkyFarPlane.hostPass(color, depth);
        return host != null ? host : original.call(encoder, label, color, clearColor, depth, clearDepth);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPass;close()V"))
    private void atomplus$keepMainPassOpen(RenderPass pass, Operation<Void> original) {
        if (!SkyFarPlane.isHosting()) {
            original.call(pass);
        }
    }
    *///?}
}
//?}
