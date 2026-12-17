package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.VertexCopy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
public abstract class MixinLevelRendererVertexCopy {
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;prepareFrame(Lnet/minecraft/client/renderer/SubmitNodeStorage;)Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;"))
    private FeatureRenderDispatcher.PreparedFrame atomplus$copyFeatureVerticesInBackground(FeatureRenderDispatcher dispatcher, SubmitNodeStorage storage, Operation<FeatureRenderDispatcher.PreparedFrame> original) {
        if (!AtomPlusToggles.backgroundVertexCopy)
            return original.call(dispatcher, storage);

        VertexCopy.beginLevelPrepare();

        try {
            return original.call(dispatcher, storage);
        } finally {
            VertexCopy.endLevelPrepare();
        }
    }
}
//?}
