package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.4 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.renderpearl.api.GpuFormat;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.IrisShaders;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 26.4 clears a full-screen target for the inside of boats every frame. Terrain only reads it in frames that draw such a
 * mask; the rest just need something to bind, so they get a single pixel that is never cleared.
 */
@Mixin(LevelRenderer.class)
public abstract class MixinWaterMaskOnDemand {
    @Unique
    private static final RenderTargetDescriptor atomplus$UNUSED_MASK = new RenderTargetDescriptor(
            1, 1, new RenderTargetDescriptor.TextureProperties(null, GpuFormat.R32_FLOAT), null
    );

    @ModifyExpressionValue(
            method = "render",
            at = @At(value = "NEW", target = "(IILcom/mojang/blaze3d/resource/RenderTargetDescriptor$TextureProperties;Lcom/mojang/blaze3d/resource/RenderTargetDescriptor$TextureProperties;)Lcom/mojang/blaze3d/resource/RenderTargetDescriptor;", ordinal = 0)
    )
    private RenderTargetDescriptor atomplus$skipUnusedMask(RenderTargetDescriptor descriptor, @Local FeatureRenderDispatcher.PreparedFrame featureFrame) {
        boolean mask = descriptor.color() != null && descriptor.color().format() == GpuFormat.R32_FLOAT;
        return mask && AtomPlusToggles.waterMaskOnDemand && !featureFrame.hasAnyWaterMask() && !IrisShaders.packInUse() ? atomplus$UNUSED_MASK : descriptor;
    }
}
//?}
