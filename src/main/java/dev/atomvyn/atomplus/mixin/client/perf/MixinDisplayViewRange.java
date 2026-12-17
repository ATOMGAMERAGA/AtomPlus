package dev.atomvyn.atomplus.mixin.client.perf;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Display.class)
public abstract class MixinDisplayViewRange {
    @Shadow
    @Final
    private static EntityDataAccessor<Float> DATA_VIEW_RANGE_ID;

    @Unique
    private float atomplus$viewRange;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atomplus$initViewRange(CallbackInfo ci) {
        this.atomplus$storeViewRange();
    }

    @Inject(method = "onSyncedDataUpdated(Lnet/minecraft/network/syncher/EntityDataAccessor;)V", at = @At("HEAD"))
    private void atomplus$updateViewRange(EntityDataAccessor<?> accessor, CallbackInfo ci) {
        if (DATA_VIEW_RANGE_ID.equals(accessor))
            this.atomplus$storeViewRange();
    }

    @WrapOperation(method = "shouldRenderAtSqrDistance", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Display;getViewRange()F"))
    private float atomplus$inline$storedViewRange(Display display, Operation<Float> original) {
        return AtomPlusToggles.syncedDataCopies ? this.atomplus$viewRange : original.call(display);
    }

    @Unique
    private void atomplus$storeViewRange() {
        this.atomplus$viewRange = ((Entity) (Object) this).getEntityData().get(DATA_VIEW_RANGE_ID);
    }
}
