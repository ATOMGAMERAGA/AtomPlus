package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.feature.FeatureRenderer;
import net.minecraft.client.renderer.feature.FeatureRendererMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(FeatureRendererMap.class)
public class MixinFeatureRendererList {
    @Unique
    private List<FeatureRenderer<?>> atomplus$values;

    @Inject(method = "put", at = @At("RETURN"))
    private void atomplus$invalidateValues(CallbackInfo ci) {
        this.atomplus$values = null;
    }

    @WrapMethod(method = "values")
    private Iterable<FeatureRenderer<?>> atomplus$cachedValues(Operation<Iterable<FeatureRenderer<?>>> original) {
        List<FeatureRenderer<?>> values = this.atomplus$values;
        if (values == null) {
            this.atomplus$values = values = ImmutableList.copyOf(original.call());
        }
        return values;
    }
}
//?}
