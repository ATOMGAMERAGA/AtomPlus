package dev.atomvyn.atomplus.mixin.client.perf;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
//? if >= 26.4 {
/*import net.minecraft.client.resources.model.sprite.AtlasManager;
*///?} else {
import net.minecraft.client.renderer.texture.TextureManager;
//?}
import dev.atomvyn.atomplus.client.perf.TextureTickDefer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinTextureTickDefer {
    @Unique
    private Operation<Void> atomplus$textureTick;

    @Unique
    private Object atomplus$textureTickTarget;

    @Inject(method = "runTick", at = @At("HEAD"))
    private void atomplus$runDeferredTextureTick(boolean advanceGameTime, CallbackInfo ci) {
        if (TextureTickDefer.takePending())
            this.atomplus$textureTick.call(this.atomplus$textureTickTarget);
    }

    //? if >= 26.4 {
    /*@WrapOperation(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/sprite/AtlasManager;tick()V"))
    private void atomplus$deferTextureTick(AtlasManager manager, Operation<Void> original) {
    *///?} else if >= 1.21.11 {
    @WrapOperation(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureManager;tick()V"))
    private void atomplus$deferTextureTick(TextureManager manager, Operation<Void> original) {
    //?} else {
    /*@WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureManager;tick()V"))
    private void atomplus$deferTextureTick(TextureManager manager, Operation<Void> original) {
    *///?}
        if (TextureTickDefer.atTick())
            original.call(manager);
        this.atomplus$textureTick = original;
        this.atomplus$textureTickTarget = manager;
    }
}
