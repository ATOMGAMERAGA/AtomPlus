package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.10 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//? if >= 26.1 {
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
//?} else {
/*import net.minecraft.client.renderer.state.QuadParticleRenderState;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.function.Function;

@Mixin(QuadParticleRenderState.class)
public class MixinQuadParticleLayerCache {
    @Unique
    private static final int ATOMPLUS_CACHED_LAYERS = 8;

    @Unique
    private final Object[] atomplus$layers = new Object[ATOMPLUS_CACHED_LAYERS];
    @Unique
    private final Object[] atomplus$storages = new Object[ATOMPLUS_CACHED_LAYERS];
    @Unique
    private int atomplus$cachedLayers;

    @WrapOperation(
            method = "add",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;computeIfAbsent(Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;")
    )
    private Object atomplus$reuseLayerStorage(Map<Object, Object> particles, Object layer, Function<Object, Object> factory, Operation<Object> original) {
        int count = atomplus$cachedLayers;
        for (int i = 0; i < count; i++) {
            if (atomplus$layers[i] == layer) {
                return atomplus$storages[i];
            }
        }

        Object storage = original.call(particles, layer, factory);
        if (count < ATOMPLUS_CACHED_LAYERS) {
            atomplus$layers[count] = layer;
            atomplus$storages[count] = storage;
            atomplus$cachedLayers = count + 1;
        }
        return storage;
    }
}
//?}
