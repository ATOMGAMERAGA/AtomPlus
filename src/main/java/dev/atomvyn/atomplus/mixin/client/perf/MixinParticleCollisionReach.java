package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.1 {
import net.minecraft.world.level.chunk.PalettedContainer;
import dev.atomvyn.atomplus.client.perf.ParticleAirCollision;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.invoke.VarHandle;

@Mixin(PalettedContainer.class)
public abstract class MixinParticleCollisionReach implements ParticleAirCollision.Reach {
    @Unique
    private int atomplus$paletteVersion;

    @Unique
    private int atomplus$reachCode = -1;

    @Override
    public int atomplus$paletteVersion() {
        return this.atomplus$paletteVersion;
    }

    @Override
    public int atomplus$reachCode() {
        return this.atomplus$reachCode;
    }

    @Override
    public void atomplus$setReachCode(int code) {
        this.atomplus$reachCode = code;
    }

    @Override
    public void atomplus$bumpPaletteVersion() {
        VarHandle.releaseFence();
        this.atomplus$paletteVersion++;
    }

    @Override
    public void atomplus$detachPaletteVersion() {
        VarHandle.releaseFence();
        this.atomplus$paletteVersion |= Integer.MIN_VALUE;
    }

    @Inject(method = "set(ILjava/lang/Object;)V", at = @At("RETURN"))
    private void atomplus$bumpOnSet(CallbackInfo ci) {
        this.atomplus$bumpPaletteVersion();
    }

    @Inject(method = "getAndSet(ILjava/lang/Object;)Ljava/lang/Object;", at = @At("RETURN"))
    private void atomplus$bumpOnGetAndSet(CallbackInfoReturnable<Object> cir) {
        this.atomplus$bumpPaletteVersion();
    }

    @Inject(method = "read", at = @At("RETURN"))
    private void atomplus$bumpOnRead(CallbackInfo ci) {
        this.atomplus$bumpPaletteVersion();
    }
}
//?}
