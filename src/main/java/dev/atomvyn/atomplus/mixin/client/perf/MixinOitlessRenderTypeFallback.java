package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.3 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
//? if >= 26.4 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.oit.OitStage;
import java.util.function.Function;
*///?}
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SubmitNodeCollection.class)
public class MixinOitlessRenderTypeFallback {
    @Shadow
    @Final
    public SimpleFeatureRenderPhase solid;

    @Shadow
    @Final
    public SimpleFeatureRenderPhase oitTranslucent;

    @ModifyExpressionValue(method = "submitCustomGeometry", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/SubmitNodeCollection;translucentCustomGeometry:Lnet/minecraft/client/renderer/feature/phase/SimpleFeatureRenderPhase;"))
    private SimpleFeatureRenderPhase atomplus$customGeometryWithoutOit(SimpleFeatureRenderPhase phase, @Local(argsOnly = true) RenderType renderType) {
        return this.atomplus$needsFallback(phase, renderType) ? this.solid : phase;
    }

    @ModifyExpressionValue(method = "submitModel", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/SubmitNodeCollection;translucentModels:Lnet/minecraft/client/renderer/feature/phase/FeatureRenderPhase;"))
    private FeatureRenderPhase<?> atomplus$modelWithoutOit(FeatureRenderPhase<?> phase, @Local(argsOnly = true) RenderType renderType) {
        return this.atomplus$needsFallback(phase, renderType) ? this.solid : phase;
    }

    @ModifyExpressionValue(method = "submitBlockModel", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/SubmitNodeCollection;translucentBlocksAndItems:Lnet/minecraft/client/renderer/feature/phase/FeatureRenderPhase;"))
    private FeatureRenderPhase<?> atomplus$blockModelWithoutOit(FeatureRenderPhase<?> phase, @Local(argsOnly = true) RenderType renderType) {
        return this.atomplus$needsFallback(phase, renderType) ? this.solid : phase;
    }

    @ModifyExpressionValue(method = "submitShapeOutline", at = {
            @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/SubmitNodeCollection;shapeOutlines:Lnet/minecraft/client/renderer/feature/phase/SimpleFeatureRenderPhase;"),
            @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/SubmitNodeCollection;afterTerrain:Lnet/minecraft/client/renderer/feature/phase/SimpleFeatureRenderPhase;")
    })
    private SimpleFeatureRenderPhase atomplus$shapeOutlineWithoutOit(SimpleFeatureRenderPhase phase, @Local(argsOnly = true) RenderType renderType) {
        return this.atomplus$needsFallback(phase, renderType) ? this.solid : phase;
    }

    @ModifyExpressionValue(method = "submitItem", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/SubmitNodeCollection;translucentBlocksAndItems:Lnet/minecraft/client/renderer/feature/phase/FeatureRenderPhase;"))
    private FeatureRenderPhase<?> atomplus$itemWithoutOit(FeatureRenderPhase<?> phase, @Local(argsOnly = true) ItemQuads quads, @Local(argsOnly = true) FoilType foilType) {
        if (phase != this.oitTranslucent)
            return phase;

        for (BakedQuad quad : quads.translucent()) {
            BakedQuad.MaterialInfo info = quad.materialInfo();
            RenderType renderType = switch (foilType) {
                case NONE -> info.itemRenderType();
                case STANDARD -> info.itemGlintRenderType();
                case SPECIAL -> info.itemGlintSpecialRenderType();
            };
            if (atomplus$lacksOitPipeline(renderType))
                return this.solid;
        }

        return phase;
    }

    @Unique
    private boolean atomplus$needsFallback(FeatureRenderPhase<?> phase, RenderType renderType) {
        return phase == this.oitTranslucent && atomplus$lacksOitPipeline(renderType);
    }

    @Unique
    private static boolean atomplus$lacksOitPipeline(RenderType renderType) {
        //? if >= 26.4 {
        /*// Modded providers often ignore the stage and return their plain pipeline, which cannot run in an OIT subpass.
        Function<OitStage, RenderPipeline> provider = ((RenderSetupOitAccessor) (Object) ((RenderTypeSetupAccessor) renderType).atomplus$state()).atomplus$pipelineProvider();
        RenderPipeline oit = provider.apply(OitStage.ACCUMULATE);
        return oit == null || oit == provider.apply(null);
        *///?} else {
        return ((RenderSetupOitAccessor) (Object) ((RenderTypeSetupAccessor) renderType).atomplus$state()).atomplus$oitPipelineSet() == null;
        //?}
    }
}
//?}
