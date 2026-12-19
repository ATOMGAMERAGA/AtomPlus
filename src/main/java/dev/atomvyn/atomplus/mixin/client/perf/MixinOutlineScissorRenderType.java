package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.joml.Matrix4f;
import dev.atomvyn.atomplus.client.perf.OutlineScissor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.OutlineScissor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}
//? if >= 1.21.11 && < 26.2 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
*///?} else if < 1.21.4 {
/*import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
*///?}

//? if >= 26.2 {
@Mixin(RenderType.class)
public abstract class MixinOutlineScissorRenderType {
    @Unique
    private static Matrix4f atomplus$outlineModelView;

    @Shadow
    public abstract boolean isOutline();

    //? if >= 26.3 {
    @ModifyArg(method = "writeDynamicTransforms", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/DynamicGpuData;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;"), index = 0)
    //?} else {
    /*@ModifyArg(method = "writeDynamicTransforms", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;"), index = 0)
    *///?}
    private Matrix4f atomplus$keepOutlineModelView(Matrix4f modelView) {
        if (this.isOutline())
            atomplus$outlineModelView = modelView;
        return modelView;
    }

    @ModifyReturnValue(method = "prepare", at = @At("RETURN"))
    private PreparedRenderType atomplus$attachOutlineModelView(PreparedRenderType prepared) {
        if (this.isOutline()) {
            ((OutlineScissor.ModelView) (Object) prepared).atomplus$setModelView(atomplus$outlineModelView);
            atomplus$outlineModelView = null;
        }
        return prepared;
    }
}
//?} else if >= 1.21.11 {
/*@Mixin(RenderType.class)
public abstract class MixinOutlineScissorRenderType {
    @Shadow
    public abstract boolean isOutline();

    @Shadow
    public abstract RenderPipeline pipeline();

    @Inject(method = "draw", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/vertex/VertexFormat;uploadImmediateVertexBuffer(Ljava/nio/ByteBuffer;)Lcom/mojang/renderpearl/api/buffers/GpuBuffer;"))
    private void atomplus$measureOutline(MeshData mesh, CallbackInfo ci) {
        if (AtomPlusToggles.outlineScissor && this.isOutline()) {
            RenderPipeline pipeline = this.pipeline();
            OutlineScissor.measureDraw(pipeline == RenderPipelines.OUTLINE_CULL || pipeline == RenderPipelines.OUTLINE_NO_CULL, mesh, OutlineScissor.levelProjection(), RenderSystem.getModelViewMatrix());
        }
    }
}
*///?} else {
/*@Mixin(RenderType.class)
public abstract class MixinOutlineScissorRenderType {
    @Shadow
    public abstract boolean isOutline();

    @Inject(method = "draw", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V"))
    private void atomplus$measureOutline(MeshData mesh, CallbackInfo ci) {
        if (AtomPlusToggles.outlineScissor && this.isOutline()) {
            boolean vanillaShader = RenderSystem.getShader() == GameRenderer.getRendertypeOutlineShader();
            OutlineScissor.measureDraw(vanillaShader, mesh, RenderSystem.getProjectionMatrix(), RenderSystem.getModelViewMatrix());
        }
    }
}
*///?}
