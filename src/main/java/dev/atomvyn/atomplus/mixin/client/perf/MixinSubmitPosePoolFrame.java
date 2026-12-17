package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.10 {
import net.minecraft.client.Minecraft;
import dev.atomvyn.atomplus.client.perf.EtfSubmitDataPool;
import dev.atomvyn.atomplus.client.perf.SubmitPosePool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinSubmitPosePoolFrame {
    @Inject(method = "runTick", at = @At("HEAD"))
    private void atomplus$recycleSubmitPoses(CallbackInfo ci) {
        SubmitPosePool.recycle();
        EtfSubmitDataPool.recycle();
    }
}
//?}
