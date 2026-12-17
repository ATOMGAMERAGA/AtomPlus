package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.10 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//? if >= 26.2 {
import net.minecraft.client.renderer.feature.QuadParticleFeatureRenderer;
//?} else if >= 26.1 {
/*import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
*///?} else {
/*import net.minecraft.client.renderer.state.QuadParticleRenderState;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//? if >= 26.2 {
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
//?} else {
/*
import java.util.HashMap;
*///?}

//? if >= 26.2 {
@Mixin(QuadParticleFeatureRenderer.class)
public abstract class MixinParticleDrawMapPool {
    @Unique
    private static final int ATOMPLUS_UNRESIZED_ENTRIES = 21;

    @Unique
    private final List<IdentityHashMap<?, ?>> atomplus$freeMaps = new ArrayList<>();
    @Unique
    private final List<IdentityHashMap<?, ?>> atomplus$lentMaps = new ArrayList<>();

    @WrapOperation(method = "prepareGroup", at = @At(value = "NEW", target = "()Ljava/util/IdentityHashMap;"))
    private IdentityHashMap<?, ?> atomplus$lendMap(Operation<IdentityHashMap<?, ?>> original) {
        IdentityHashMap<?, ?> map = this.atomplus$freeMaps.isEmpty() ? original.call() : this.atomplus$freeMaps.removeLast();
        this.atomplus$lentMaps.add(map);
        return map;
    }

    @Inject(method = "finishExecute", at = @At("HEAD"))
    private void atomplus$returnMaps(CallbackInfo ci) {
        List<IdentityHashMap<?, ?>> lent = this.atomplus$lentMaps;
        for (int i = 0; i < lent.size(); i++) {
            IdentityHashMap<?, ?> map = lent.get(i);
            if (map.size() > ATOMPLUS_UNRESIZED_ENTRIES) {
                continue;
            }
            if (!map.isEmpty()) {
                map.clear();
            }
            this.atomplus$freeMaps.add(map);
        }
        lent.clear();
    }
}
//?} else {
/*@Mixin(QuadParticleRenderState.class)
public abstract class MixinParticleDrawMapPool {
    @Unique
    private static final int ATOMPLUS_UNRESIZED_ENTRIES = 12;

    @Unique
    private HashMap<?, ?> atomplus$layers;

    @WrapOperation(method = "prepare", at = @At(value = "NEW", target = "()Ljava/util/HashMap;"))
    private HashMap<?, ?> atomplus$reuseMap(Operation<HashMap<?, ?>> original) {
        HashMap<?, ?> map = this.atomplus$layers;
        if (map == null || map.size() > ATOMPLUS_UNRESIZED_ENTRIES) {
            return this.atomplus$layers = original.call();
        }
        map.clear();
        return map;
    }
}
*///?}
//?}
