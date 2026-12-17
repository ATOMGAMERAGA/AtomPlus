package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.1 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import dev.atomvyn.atomplus.client.perf.PerfClock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Particle.class)
public class MixinParticleLightCache {
    @Shadow
    protected double x;
    @Shadow
    protected double y;
    @Shadow
    protected double z;

    @Unique
    private long atomplus$lightTick;
    @Unique
    private double atomplus$lightX;
    @Unique
    private double atomplus$lightY;
    @Unique
    private double atomplus$lightZ;
    @Unique
    private int atomplus$light;

    // not a field initialiser, which Mixin drops for this class (see MixinInitialiserTest)
    @Inject(method = "<init>", at = @At("RETURN"))
    private void atomplus$invalidateLight(CallbackInfo ci) {
        this.atomplus$lightTick = -1L;
    }

    @WrapOperation(method = /*? if >= 26.1 {*/"getLightCoords(F)I"/*?} else {*//*"getLightColor(F)I"*//*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;hasChunkAt(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean atomplus$inline$skipCachedLookup(ClientLevel level, BlockPos pos, Operation<Boolean> original) {
        return !this.atomplus$lightCached() && original.call(level, pos);
    }

    @ModifyReturnValue(method = /*? if >= 26.1 {*/"getLightCoords(F)I"/*?} else {*//*"getLightColor(F)I"*//*?}*/, at = @At("RETURN"))
    private int atomplus$cacheLight(int light) {
        if (this.atomplus$lightCached()) {
            return this.atomplus$light;
        }
        this.atomplus$lightTick = PerfClock.tick;
        this.atomplus$lightX = this.x;
        this.atomplus$lightY = this.y;
        this.atomplus$lightZ = this.z;
        this.atomplus$light = light;
        return light;
    }

    @Unique
    private boolean atomplus$lightCached() {
        return this.atomplus$lightTick == PerfClock.tick && this.atomplus$lightX == this.x && this.atomplus$lightY == this.y && this.atomplus$lightZ == this.z;
    }

    @Unique
    private static final BlockPos.MutableBlockPos atomplus$LIGHT_POS = new BlockPos.MutableBlockPos();

    @WrapOperation(
            //? if >= 26.1 {
            method = "getLightCoords(F)I",
            //?} else {
            /*method = "getLightColor(F)I",
            *///?}
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;containing(DDD)Lnet/minecraft/core/BlockPos;")
    )
    private BlockPos atomplus$inline$lightPosition(double x, double y, double z, Operation<BlockPos> original) {
        //? if >= 1.21.10 {
        if (this.atomplus$lightCached()) {
            return BlockPos.ZERO;
        }
        //?}
        if (!RenderSystem.isOnRenderThread()) {
            return original.call(x, y, z);
        }
        return atomplus$LIGHT_POS.set(x, y, z);
    }
}
//?}
