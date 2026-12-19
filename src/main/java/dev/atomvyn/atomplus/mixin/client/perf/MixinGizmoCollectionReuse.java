package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.11 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
public class MixinGizmoCollectionReuse {
    @Unique
    private DrawableGizmoPrimitives atomplus$standard;
    @Unique
    private DrawableGizmoPrimitives atomplus$alwaysOnTop;

    @WrapOperation(
        method = "finalizeGizmoCollection",
        at = @At(value = "NEW", target = "()Lnet/minecraft/client/renderer/gizmos/DrawableGizmoPrimitives;", ordinal = 0)
    )
    private DrawableGizmoPrimitives atomplus$reuseStandard(Operation<DrawableGizmoPrimitives> original) {
        DrawableGizmoPrimitives kept = this.atomplus$standard;
        if (kept == null || !atomplus$isEmpty(kept)) {
            this.atomplus$standard = kept = original.call();
        }
        return kept;
    }

    @WrapOperation(
        method = "finalizeGizmoCollection",
        at = @At(value = "NEW", target = "()Lnet/minecraft/client/renderer/gizmos/DrawableGizmoPrimitives;", ordinal = 1)
    )
    private DrawableGizmoPrimitives atomplus$reuseAlwaysOnTop(Operation<DrawableGizmoPrimitives> original) {
        DrawableGizmoPrimitives kept = this.atomplus$alwaysOnTop;
        if (kept == null || !atomplus$isEmpty(kept)) {
            this.atomplus$alwaysOnTop = kept = original.call();
        }
        return kept;
    }

    @Unique
    private static boolean atomplus$isEmpty(DrawableGizmoPrimitives primitives) {
        //? if >= 26.3 || < 26.2 {
        return primitives.isEmpty();
        //?} else {
        /*return ((DrawableGizmoPrimitivesAccessor) primitives).atomplus$isEmpty();
        *///?}
    }
}
//?}
