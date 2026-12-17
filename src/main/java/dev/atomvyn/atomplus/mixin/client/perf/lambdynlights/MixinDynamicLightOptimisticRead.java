package dev.atomvyn.atomplus.mixin.client.perf.lambdynlights;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
//? if >= 26.1 {
import net.minecraft.world.level.BlockAndLightGetter;
//?} else
/*import net.minecraft.world.level.BlockAndTintGetter;*/
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.locks.StampedLock;

@Pseudo
@Mixin(targets = "dev.lambdaurora.lambdynlights.LambDynLights", remap = false)
public abstract class MixinDynamicLightOptimisticRead {
    @Unique
    private final StampedLock atomplus$sourcesStamp = new StampedLock();
    @Unique
    private long atomplus$writeStamp;
    @Unique
    private volatile boolean atomplus$writesStamped;

    @Shadow(remap = false)
    public abstract double getDynamicLightLevel(BlockPos pos);

    @Shadow(remap = false)
    public abstract int getLightmapWithDynamicLight(double dynamicLightLevel, int lightmap);

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;lock()V"), remap = false, require = 0)
    private void atomplus$stampWrite(ReentrantReadWriteLock.WriteLock lock, Operation<Void> original) {
        original.call(lock);
        if (lock.getHoldCount() == 1) {
            atomplus$writeStamp = atomplus$sourcesStamp.writeLock();
            atomplus$writesStamped = true;
        }
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;unlock()V"), remap = false, require = 0)
    private void atomplus$unstampWrite(ReentrantReadWriteLock.WriteLock lock, Operation<Void> original) {
        long stamp = atomplus$writeStamp;
        if (stamp != 0 && lock.getHoldCount() == 1) {
            atomplus$writeStamp = 0;
            atomplus$sourcesStamp.unlockWrite(stamp);
        }
        original.call(lock);
    }

    @WrapMethod(
            method = /*? if >= 26.1 {*/"getLightmapWithDynamicLight(Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/core/BlockPos;I)I"/*?} else {*//*"getLightmapWithDynamicLight(Lnet/minecraft/class_1920;Lnet/minecraft/class_2338;I)I"*//*?}*/,
            remap = false, require = 0)
    private int atomplus$inline$optimisticLightmap(
            //? if >= 26.1 {
            BlockAndLightGetter level,
            //?} else {
            /*BlockAndTintGetter level,
            *///?}
            BlockPos pos, int lightmap, Operation<Integer> original
    ) {
        if (AtomPlusToggles.dynamicLightOptimisticRead && atomplus$writesStamped) {
            long stamp = atomplus$sourcesStamp.tryOptimisticRead();
            if (stamp != 0) {
                try {
                    double dynamicLevel = getDynamicLightLevel(pos);
                    if (atomplus$sourcesStamp.validate(stamp))
                        return getLightmapWithDynamicLight(dynamicLevel, lightmap);
                } catch (RuntimeException ignored) {
                }
            }
        }
        return original.call(level, pos, lightmap);
    }
}
