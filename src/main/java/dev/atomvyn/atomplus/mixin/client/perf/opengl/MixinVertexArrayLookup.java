package dev.atomvyn.atomplus.mixin.client.perf.opengl;

//? if >= 26.2 && < 26.3 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.opengl.VertexArrayCache;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Map;

@Mixin(targets = {"com.mojang.blaze3d.opengl.VertexArrayCache$Separate", "com.mojang.blaze3d.opengl.VertexArrayCache$Emulated"})
public abstract class MixinVertexArrayLookup {
    @Unique
    private Object[] atomplus$lastBindings;
    @Unique
    private Object atomplus$lastArray;

    @WrapOperation(method = "bindVertexArray", at = @At(value = "INVOKE", target = "Ljava/util/Arrays;asList([Ljava/lang/Object;)Ljava/util/List;"))
    private List<?> atomplus$skipKey(Object[] bindings, Operation<List<?>> original) {
        return bindings == atomplus$lastBindings ? null : original.call((Object) bindings);
    }

    @WrapOperation(method = "bindVertexArray", at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object atomplus$reuseLast(Map<?, ?> cache, Object key, Operation<Object> original, VertexFormat[] bindings) {
        if (key == null) {
            return atomplus$lastArray;
        }

        Object array = original.call(cache, key);
        if (array != null) {
            atomplus$lastBindings = bindings;
            atomplus$lastArray = array;
        }

        return array;
    }

    @WrapOperation(method = "bindVertexArray", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager;_glBindVertexArray(I)V", ordinal = 1))
    private void atomplus$inline$bindIfChanged(int id, Operation<Void> original, VertexFormat[] bindings, GpuBufferSlice[] buffers, VertexArrayCache.VertexArray lastBound) {
        if (lastBound != atomplus$lastArray) {
            original.call(id);
        }
    }
}
*///?}
