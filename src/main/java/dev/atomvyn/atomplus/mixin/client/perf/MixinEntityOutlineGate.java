package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 && < 26.3 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
public abstract class MixinEntityOutlineGate {

    @Unique
    private boolean atomplus$anyOutline;

    @ModifyExpressionValue(method = "lambda$addMainPass$0", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/LevelRenderState;shouldShowEntityOutlines:Z", opcode = Opcodes.GETFIELD))
    private boolean atomplus$clearOnlyWithOutlines(boolean show, @Local(argsOnly = true) FeatureRenderDispatcher.PreparedFrame featureFrame) {
        this.atomplus$anyOutline = featureFrame.hasAnyOutline();
        return show && this.atomplus$anyOutline;
    }

    @ModifyExpressionValue(method = "doEntityOutline", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/LevelRenderState;shouldShowEntityOutlines:Z", opcode = Opcodes.GETFIELD))
    private boolean atomplus$blitOnlyWithOutlines(boolean show) {
        return show && this.atomplus$anyOutline;
    }
}
*///?} else if >= 1.21.10 && < 26.2 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state./^? if >= 26.1 {^/level./^?}^/LevelRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
public abstract class MixinEntityOutlineGate {

    @Shadow @Final private LevelRenderState levelRenderState;

    @Unique
    private boolean atomplus$anyOutline;

    @ModifyExpressionValue(
            method = /^? if >= 26.1 {^/"lambda$addMainPass$0"/^?} else {^//^"method_62214"^//^?}^/,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;shouldShowEntityOutlines()Z")
    )
    private boolean atomplus$clearOnlyWithOutlines(boolean show) {
        this.atomplus$anyOutline = this.levelRenderState.haveGlowingEntities;
        return show && this.atomplus$anyOutline;
    }

    @ModifyExpressionValue(method = "doEntityOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;shouldShowEntityOutlines()Z"))
    private boolean atomplus$blitOnlyWithOutlines(boolean show) {
        return show && this.atomplus$anyOutline;
    }
}
*///?} else if < 1.21.4 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class MixinEntityOutlineGate {

    @Unique
    private boolean atomplus$anyOutline;

    @Unique
    private boolean atomplus$outlineDirty = true;

    @ModifyExpressionValue(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;shouldShowEntityOutlines()Z", ordinal = 0))
    private boolean atomplus$clearOnlyWhenDirty(boolean show) {
        this.atomplus$anyOutline = false;
        if (!show) {
            return false;
        }
        if (!this.atomplus$outlineDirty) {
            Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
            return false;
        }
        this.atomplus$outlineDirty = false;
        return true;
    }

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/PostChain;process(F)V", ordinal = 0))
    private void atomplus$markOutlineDrawn(CallbackInfo ci) {
        this.atomplus$anyOutline = true;
        this.atomplus$outlineDirty = true;
    }

    @ModifyExpressionValue(method = "doEntityOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;shouldShowEntityOutlines()Z"))
    private boolean atomplus$blitOnlyWithOutlines(boolean show) {
        if (show && !this.atomplus$anyOutline) {
            // the skipped blit leaves depth and color writes on, which the next frame's clears rely on after Iris's final pass turns depth writes off
            RenderSystem.depthMask(true);
            RenderSystem.colorMask(true, true, true, true);
        }
        return show && this.atomplus$anyOutline;
    }
}
*///?}
