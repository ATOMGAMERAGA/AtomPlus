package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.1 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.audio.Library;
//? if >= 1.21.11 {
import net.minecraft.util.Util;
//?} else
/*import net.minecraft.Util;*/
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

@Mixin(SoundEngine.class)
public abstract class MixinSoundDevicePoll {
    @Unique
    private final AtomicBoolean atomplus$pollInFlight = new AtomicBoolean();
    @Unique
    private volatile int atomplus$deviceGeneration;

    @Unique
    private volatile int atomplus$lostGeneration = -1;

    @Inject(method = "reload", at = @At("HEAD"))
    private void atomplus$invalidateDevicePoll(CallbackInfo ci) {
        this.atomplus$deviceGeneration++;
    }

    @WrapOperation(method = "shouldChangeDevice", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/audio/Library;isCurrentDeviceDisconnected()Z"))
    private boolean atomplus$pollDeviceOffThread(Library library, Operation<Boolean> original) {
        int generation = this.atomplus$deviceGeneration;
        if (this.atomplus$lostGeneration == generation) {
            this.atomplus$lostGeneration = -1;
            return true;
        }
        if (this.atomplus$pollInFlight.compareAndSet(false, true)) {
            try {
                Util.ioPool().execute(() -> {
                    try {
                        if (original.call(library)) {
                            this.atomplus$lostGeneration = generation;
                        }
                    } finally {
                        this.atomplus$pollInFlight.set(false);
                    }
                });
            } catch (RejectedExecutionException e) {
                this.atomplus$pollInFlight.set(false);
            }
        }
        return false;
    }
}
//?}
