package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.11 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.gizmos.Gizmos;
import dev.atomvyn.atomplus.client.perf.GizmoCollectorCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gizmos.TemporaryCollection.class)
public class MixinGizmoCollectorCacheTemporary {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Ljava/lang/ThreadLocal;get()Ljava/lang/Object;"))
    private Object atomplus$cachedCollector(ThreadLocal<?> collector, Operation<Object> original) {
        return GizmoCollectorCache.get(collector);
    }

    @WrapOperation(method = "close", at = @At(value = "INVOKE", target = "Ljava/lang/ThreadLocal;set(Ljava/lang/Object;)V"))
    private void atomplus$restoreCollector(ThreadLocal<?> collector, Object value, Operation<Void> original) {
        original.call(collector, value);
        GizmoCollectorCache.set(value);
    }
}
//?}
