package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.10 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelLoadTracker.class)
public abstract class MixinLevelLoadCloseDelay {
    @ModifyExpressionValue(method = "isLevelReady", at = @At(value = "FIELD", target = "Lnet/minecraft/client/multiplayer/LevelLoadTracker;closeDelayMs:J"))
    private long atomplus$skipCloseDelay(long delay) {
        return AtomPlusToggles.hideLevelLoadingScreen ? 0L : delay;
    }
}
//?}
