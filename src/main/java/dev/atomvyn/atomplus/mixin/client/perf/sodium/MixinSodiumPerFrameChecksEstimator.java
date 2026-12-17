package dev.atomvyn.atomplus.mixin.client.perf.sodium;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation.Estimator", remap = false)
public abstract class MixinSodiumPerFrameChecksEstimator {
    @Unique
    private boolean atomplus$hasNewData;

    @Inject(method = "addData", at = @At("HEAD"))
    private void atomplus$markNewData(CallbackInfo ci) {
        this.atomplus$hasNewData = true;
    }

    @WrapMethod(method = "updateModels")
    private void atomplus$skipIdleUpdate(Operation<Void> original) {
        if (!this.atomplus$hasNewData) {
            return;
        }
        this.atomplus$hasNewData = false;
        original.call();
    }
}
