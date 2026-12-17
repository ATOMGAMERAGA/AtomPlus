package dev.atomvyn.atomplus.mixin.client.perf;

//? if < 1.21.4 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.SinglePassTextShadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Font.class)
public abstract class MixinSinglePassTextShadow {
    @WrapOperation(
            method = "drawInternal(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;IIZ)I",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;renderText(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)F")
    )
    private float atomplus$singlePassString(Font font, String text, float x, float y, int color, boolean dropShadow, Matrix4f pose, MultiBufferSource buffers, Font.DisplayMode mode, int background, int light, Operation<Float> original) {
        if (dropShadow && atomplus$singlePass(pose, mode, background)) {
            return 0.0F;
        }
        try {
            return original.call(font, text, x, y, color, dropShadow, pose, buffers, mode, background, light);
        } finally {
            SinglePassTextShadow.take();
        }
    }

    @WrapOperation(
            method = "drawInternal(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;renderText(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)F")
    )
    private float atomplus$singlePassSequence(Font font, FormattedCharSequence text, float x, float y, int color, boolean dropShadow, Matrix4f pose, MultiBufferSource buffers, Font.DisplayMode mode, int background, int light, Operation<Float> original) {
        if (dropShadow && atomplus$singlePass(pose, mode, background)) {
            return 0.0F;
        }
        try {
            return original.call(font, text, x, y, color, dropShadow, pose, buffers, mode, background, light);
        } finally {
            SinglePassTextShadow.take();
        }
    }

    @Unique
    private static boolean atomplus$singlePass(Matrix4f pose, Font.DisplayMode mode, int background) {
        if (!AtomPlusToggles.singlePassTextShadow || background != 0 || mode == Font.DisplayMode.SEE_THROUGH) {
            return false;
        }
        SinglePassTextShadow.offer(pose);
        return true;
    }
}
*///?}
