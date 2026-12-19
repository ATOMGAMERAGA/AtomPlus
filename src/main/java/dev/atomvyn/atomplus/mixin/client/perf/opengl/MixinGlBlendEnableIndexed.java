package dev.atomvyn.atomplus.mixin.client.perf.opengl;

//? if >= 26.2 && < 26.3 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.backend.opengl.GlStateManager;
import org.lwjgl.opengl.GL33C;
import dev.atomvyn.atomplus.client.perf.IrisShaders;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin(GlStateManager.class)
public abstract class MixinGlBlendEnableIndexed {
    @Unique
    private static boolean atomplus$global;
    @Unique
    private static int atomplus$epoch;
    @Unique
    private static final int[] atomplus$seenEpoch = new int[8];

    @WrapOperation(method = "_enableBlend", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager$BooleanState;enable()V"))
    private static void atomplus$enableIndexed(@Coerce Object mode, Operation<Void> original, int index) {
        GlBooleanStateAccessor state = (GlBooleanStateAccessor) mode;
        if (IrisShaders.packInUse()) {
            atomplus$global = true;
            original.call(mode);
            return;
        }

        if (atomplus$stale(index) || !state.atomplus$enabled()) {
            state.atomplus$setEnabled(true);
            GL33C.glEnablei(3042, index);
        }
    }

    @WrapOperation(method = "_disableBlend", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager$BooleanState;disable()V"))
    private static void atomplus$disableIndexed(@Coerce Object mode, Operation<Void> original, int index) {
        GlBooleanStateAccessor state = (GlBooleanStateAccessor) mode;
        if (IrisShaders.packInUse()) {
            atomplus$global = true;
            original.call(mode);
            return;
        }

        if (atomplus$stale(index) || state.atomplus$enabled()) {
            state.atomplus$setEnabled(false);
            GL33C.glDisablei(3042, index);
        }
    }

    @Unique
    private static boolean atomplus$stale(int index) {
        if (atomplus$global) {
            atomplus$global = false;
            atomplus$epoch++;
        }

        if (atomplus$seenEpoch[index] == atomplus$epoch) {
            return false;
        }

        atomplus$seenEpoch[index] = atomplus$epoch;
        return true;
    }
}
*///?}
