package dev.atomvyn.atomplus.mixin.client.perf;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.atomvyn.atomplus.client.perf.FrameStats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "me.flashyreese.mods.sodiumextra.client.FrameCounter", remap = false)
public abstract class MixinSodiumExtraFrameCounter {
    @Unique private static final long IDLE_NANOS = 2_000_000_000L;

    @Shadow private double cachedSmoothFps;
    @Shadow private double cachedAverageFps;
    @Shadow private double cachedOnePercentLowFps;
    @Shadow private double cachedPointOnePercentLowFps;

    @Unique private final FrameStats atomplus$stats = new FrameStats();
    @Unique private long atomplus$lastRead = System.nanoTime() - IDLE_NANOS;
    @Unique private boolean atomplus$readsSeen;
    // markRead goes into every getter that exists, so when all of them do, no read can be missed and
    // Sodium Extra's own onFrame is never needed. Otherwise fall back to it until a read is seen.
    @Unique private final boolean atomplus$readsHooked = atomplus$hasGetters(((Object) this).getClass());

    @Unique
    private static boolean atomplus$hasGetters(Class<?> type) {
        // A local, not a static field: FrameCounter builds its INSTANCE in its static initializer, before the
        // static fields this mixin adds are set.
        for (String name : new String[]{"getSmoothFps", "getAverageFps", "getOnePercentLowFps", "getPointOnePercentLowFps"}) {
            try {
                type.getDeclaredMethod(name);
            } catch (NoSuchMethodException e) {
                return false;
            }
        }
        return true;
    }

    @Inject(method = {"getSmoothFps", "getAverageFps", "getOnePercentLowFps", "getPointOnePercentLowFps"}, at = @At("HEAD"), remap = false, require = 0)
    private void atomplus$markRead(CallbackInfoReturnable<Integer> cir) {
        this.atomplus$lastRead = System.nanoTime();
        this.atomplus$readsSeen = true;
    }

    @WrapMethod(method = "onFrame", remap = false, require = 0)
    private void atomplus$sample(Operation<Void> original) {
        if (!this.atomplus$readsSeen && !this.atomplus$readsHooked) {
            original.call();
            return;
        }

        long now = System.nanoTime();
        FrameStats stats = this.atomplus$stats;
        if (now - this.atomplus$lastRead >= IDLE_NANOS) {
            stats.pause();
            return;
        }

        if (stats.frame(now)) {
            this.cachedSmoothFps = stats.smooth;
            this.cachedAverageFps = stats.average;
            this.cachedOnePercentLowFps = stats.onePercentLow;
            this.cachedPointOnePercentLowFps = stats.pointOnePercentLow;
        }
    }
}
