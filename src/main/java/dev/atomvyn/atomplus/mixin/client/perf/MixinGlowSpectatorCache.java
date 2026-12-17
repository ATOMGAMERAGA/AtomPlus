package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.1 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import dev.atomvyn.atomplus.client.perf.PerfClock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public class MixinGlowSpectatorCache {
    @Unique
    private long atomplus$spectatorFrame = -1L;
    @Unique
    private LocalPlayer atomplus$spectatorPlayer;
    @Unique
    private boolean atomplus$spectator;

    @WrapOperation(
        method = "shouldEntityAppearGlowing",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z")
    )
    private boolean atomplus$spectatorOncePerFrame(LocalPlayer player, Operation<Boolean> original) {
        if (!((Minecraft) (Object) this).isSameThread()) {
            return original.call(player);
        }
        long frame = PerfClock.frame;
        if (frame == this.atomplus$spectatorFrame && player == this.atomplus$spectatorPlayer) {
            return this.atomplus$spectator;
        }
        boolean spectator = original.call(player);
        this.atomplus$spectatorFrame = frame;
        this.atomplus$spectatorPlayer = player;
        this.atomplus$spectator = spectator;
        return spectator;
    }
}
//?}
