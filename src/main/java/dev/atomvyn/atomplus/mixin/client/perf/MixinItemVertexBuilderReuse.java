package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.1 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
//? if < 26.2 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.item.ItemStackRenderState;
*///?}
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemFeatureRenderer.class)
public abstract class MixinItemVertexBuilderReuse {
    @Unique
    private /*? if >= 26.2 {*/ItemFeatureRenderer.Submit/*?} else {*//*SubmitNodeStorage.ItemSubmit*//*?}*/ atomplus$lastSubmit;
    @Unique
    private RenderType atomplus$lastRenderType;
    @Unique
    private VertexConsumer atomplus$lastVertexBuilder;

    //? if >= 26.2 {
    @WrapOperation(
            method = "prepareMainSubmit",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer;getVertexBuilder(Lnet/minecraft/client/renderer/rendertype/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;")
    )
    private VertexConsumer atomplus$inline$reuseVertexBuilder(ItemFeatureRenderer renderer, RenderType renderType, Operation<VertexConsumer> original,
                                                       ItemFeatureRenderer.Submit submit) {
        if (submit == this.atomplus$lastSubmit && renderType == this.atomplus$lastRenderType && renderType.canConsolidateConsecutiveGeometry()) {
            return this.atomplus$lastVertexBuilder;
        }
        VertexConsumer builder = original.call(renderer, renderType);
        this.atomplus$lastSubmit = submit;
        this.atomplus$lastRenderType = renderType;
        this.atomplus$lastVertexBuilder = builder;
        return builder;
    }
    //?} else {
    /*@WrapOperation(
            method = "renderItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;getBuffer(Lnet/minecraft/client/renderer/rendertype/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;")
    )
    private VertexConsumer atomplus$inline$reuseVertexBuilder(MultiBufferSource.BufferSource bufferSource, RenderType renderType, Operation<VertexConsumer> original,
                                                       MultiBufferSource.BufferSource itemBufferSource, OutlineBufferSource outlineBufferSource, SubmitNodeStorage.ItemSubmit submit) {
        if (submit.foilType() != ItemStackRenderState.FoilType.NONE) {
            return original.call(bufferSource, renderType);
        }
        if (submit == this.atomplus$lastSubmit && renderType == this.atomplus$lastRenderType && renderType.canConsolidateConsecutiveGeometry()) {
            return this.atomplus$lastVertexBuilder;
        }
        VertexConsumer builder = original.call(bufferSource, renderType);
        this.atomplus$lastSubmit = submit;
        this.atomplus$lastRenderType = renderType;
        this.atomplus$lastVertexBuilder = builder;
        return builder;
    }
    *///?}

    @Inject(method = /*? if >= 26.2 {*/"buildGroup"/*?} else {*//*"renderItem"*//*?}*/, at = {@At("HEAD"), @At("RETURN")})
    private void atomplus$forgetVertexBuilder(CallbackInfo ci) {
        this.atomplus$lastSubmit = null;
        this.atomplus$lastRenderType = null;
        this.atomplus$lastVertexBuilder = null;
    }
}
//?}
