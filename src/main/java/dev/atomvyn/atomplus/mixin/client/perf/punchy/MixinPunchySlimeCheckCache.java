package dev.atomvyn.atomplus.mixin.client.perf.punchy;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "punchy.client.state.MovementStateMachine", remap = false)
public class MixinPunchySlimeCheckCache {
    @Unique
    private static LocalPlayer atomplus$slimePlayer;
    @Unique
    private static int atomplus$slimeTick = Integer.MIN_VALUE;
    @Unique
    private static boolean atomplus$slimeBelow;

    @WrapMethod(method = "isStandingOnSlime", remap = false, require = 0)
    private static boolean atomplus$cachedSlimeCheck(LocalPlayer player, Operation<Boolean> original) {
        if (player != atomplus$slimePlayer || player.tickCount != atomplus$slimeTick) {
            atomplus$slimeBelow = original.call(player);
            atomplus$slimePlayer = player;
            atomplus$slimeTick = player.tickCount;
        }
        return atomplus$slimeBelow;
    }
}
