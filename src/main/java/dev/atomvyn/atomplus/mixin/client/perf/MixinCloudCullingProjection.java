package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.4 {
import com.llamalad7.mixinextras.sugar.Local;
import dev.atomvyn.atomplus.client.perf.CloudCulling;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class MixinCloudCullingProjection {
    @Inject(method = "renderLevel", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;setProjectionMatrix(Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/ProjectionType;)V"))
    private void atomplus$keepProjection(CallbackInfo ci, @Local Matrix4f projection) {
        CloudCulling.projection.set(projection);
    }
}
//?}
