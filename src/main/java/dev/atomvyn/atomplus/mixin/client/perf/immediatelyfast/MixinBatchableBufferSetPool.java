package dev.atomvyn.atomplus.mixin.client.perf.immediatelyfast;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//? if < 26.2 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReceiver;
import dev.atomvyn.atomplus.client.perf.BufferSetPool;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?}
//? if < 26.2 && != 1.21.5 {
/*import com.llamalad7.mixinextras.sugar.Local;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;
*///?}

@Pseudo
@Mixin(targets = "net.raphimc.immediatelyfast.feature.core.BatchableBufferSource", remap = false)
public abstract class MixinBatchableBufferSetPool {
    //? if < 26.2 {
    /*@Unique
    private final BufferSetPool atomplus$sets = new BufferSetPool();
    *///?}

    //? if < 26.2 && != 1.21.5 {
    /*@ModifyArg(method = {"getBuffer", "method_73477"}, at = @At(value = "INVOKE", target = "Ljava/util/Map;computeIfAbsent(Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;"), index = 1, remap = false, require = 0)
    private Function<Object, Object> atomplus$pooledSetFactory(Function<Object, Object> factory) {
        return this.atomplus$sets;
    }

    @ModifyExpressionValue(method = "drawDirect", at = @At(value = "INVOKE", target = "Ljava/util/Iterator;hasNext()Z"), remap = false, require = 0)
    private boolean atomplus$releaseDrawnSet(boolean hasNext, @Local Set<?> buffers) {
        if (!hasNext) {
            this.atomplus$sets.release(buffers);
        }
        return hasNext;
    }

    @ModifyReceiver(method = "close", at = @At(value = "INVOKE", target = "Ljava/util/Map;clear()V"), remap = false, require = 0)
    private Map<?, ?> atomplus$releaseClearedSets(Map<?, ?> dynamicBuffers) {
        if (!dynamicBuffers.isEmpty()) {
            for (Object buffers : dynamicBuffers.values()) {
                this.atomplus$sets.release(buffers);
            }
        }
        return dynamicBuffers;
    }
    *///?}
}
