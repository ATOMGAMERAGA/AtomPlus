package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.feature.FeatureRenderer;
import net.minecraft.client.renderer.feature.FeatureRendererMap;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FeatureRenderDispatcher.class)
public abstract class MixinPreparedFrameRecover {
    @Shadow
    @Final
    private FeatureRenderDispatcher.PreparedFrame preparedFrame;

    @Shadow
    @Final
    private StagedVertexBuffer stagedVertexBuffer;

    @Shadow
    @Final
    private FeatureRendererMap featureRenderers;

    @Inject(method = "prepareFrameWithContext", at = @At("HEAD"))
    private void atomplus$closeAbandonedFrame(FeatureFrameContext context, SubmitNodeStorage storage, CallbackInfoReturnable<FeatureRenderDispatcher.PreparedFrame> cir) {
        PreparedFrameAccessor frame = (PreparedFrameAccessor) (Object) this.preparedFrame;
        if (frame.atomplus$context() != null) {
            LoggerFactory.getLogger("atomplus/perf").warn("Closing a feature frame left open by an earlier render error");
            try {
                this.preparedFrame.close();
            } catch (RuntimeException e) {
                LoggerFactory.getLogger("atomplus/perf").warn("Failed to fully close the abandoned feature frame", e);
            }
        }
        StagedVertexBufferAccessor staged = (StagedVertexBufferAccessor) this.stagedVertexBuffer;
        if (!frame.atomplus$allSubmits().isEmpty() || !staged.atomplus$draws().isEmpty()) {
            for (FeatureRenderer<?> renderer : this.featureRenderers.values()) {
                try {
                    renderer.finishExecute(context);
                } catch (RuntimeException e) {
                    LoggerFactory.getLogger("atomplus/perf").warn("Failed to reset feature renderer {}", renderer, e);
                }
            }
            this.stagedVertexBuffer.endDraw();
            frame.atomplus$allSubmits().clear();
            frame.atomplus$groupsByPhase().clear();
            frame.atomplus$groupsByFeature().clear();
        }

        ByteBufferBuilder staging = staged.atomplus$stagingBuffer();
        if (staged.atomplus$lastVertexBuilder() != null) {
            staged.atomplus$setLastVertexBuilder(null);
            staged.atomplus$setLastBuildingDraw(null);
            ByteBufferBuilder.Result partial = staging.build();
            if (partial != null)
                partial.close();
        }
        staging.discard();
    }
}
//?}
