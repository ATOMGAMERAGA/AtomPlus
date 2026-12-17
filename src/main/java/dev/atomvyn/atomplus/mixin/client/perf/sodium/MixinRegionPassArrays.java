package dev.atomvyn.atomplus.mixin.client.perf.sodium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import dev.atomvyn.atomplus.client.perf.SodiumRegionPassCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion", remap = false)
public abstract class MixinRegionPassArrays {
    @Unique
    private final SodiumRegionPassCache atomplus$storages = new SodiumRegionPassCache();
    @Unique
    private final SodiumRegionPassCache atomplus$batches = new SodiumRegionPassCache();

    @WrapOperation(
            method = "getStorage",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;")
    )
    private Object atomplus$storageByPass(Map<?, ?> map, Object pass, Operation<Object> original) {
        return this.atomplus$lookup(this.atomplus$storages, map, pass, original);
    }

    @WrapOperation(
            method = "getCachedBatch",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;")
    )
    private Object atomplus$batchByPass(Map<?, ?> map, Object pass, Operation<Object> original) {
        return this.atomplus$lookup(this.atomplus$batches, map, pass, original);
    }

    @Inject(method = "delete", at = @At("TAIL"))
    private void atomplus$forgetPasses(CallbackInfo ci) {
        this.atomplus$storages.clear();
        this.atomplus$batches.clear();
    }

    @Unique
    private Object atomplus$lookup(SodiumRegionPassCache cache, Map<?, ?> map, Object pass, Operation<Object> original) {
        int index = pass == DefaultTerrainRenderPasses.SOLID ? 0
                : pass == DefaultTerrainRenderPasses.CUTOUT ? 1
                : pass == DefaultTerrainRenderPasses.TRANSLUCENT ? 2
                : -1;
        if (index < 0) {
            return original.call(map, pass);
        }
        Object[] slots = cache.slotsFor(map);
        Object value = slots[index];
        if (value == null) {
            slots[index] = value = original.call(map, pass);
        }
        return value;
    }
}
