package dev.atomvyn.atomplus.mixin.client.perf.emf;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "traben.entity_model_features.models.animation.state.EMFEntityRenderStateViaReference", remap = false)
public abstract class MixinEmfTypeStringCache {
    @Unique
    private String atomplus$typeString;

    @Shadow
    public abstract String typeString();

    @Inject(method = "<init>", at = @At("RETURN"), remap = false, require = 0)
    private void atomplus$readTypeString(@Coerce Object entity, CallbackInfo ci) {
        if (entity != null)
            typeString();
    }

    @WrapMethod(method = "typeString", remap = false, require = 0)
    private String atomplus$inline$cachedTypeString(Operation<String> original) {
        String type = atomplus$typeString;
        if (type == null) {
            type = original.call();
            atomplus$typeString = type;
        }
        return type;
    }
}
