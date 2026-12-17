package dev.atomvyn.atomplus.mixin.client.compat.flashback;

//? if >= 26.3 {
/*import dev.atomvyn.atomplus.compat.FlashbackImGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.moulberry.flashback.editor.ui.CustomImGuiWindowerSdl", remap = false)
public abstract class MixinImGuiWindowerSdl {
    @Inject(method = "processEvent", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void atomplus$skipWithoutImGui(CallbackInfoReturnable<Boolean> cir) {
        if (!FlashbackImGui.AVAILABLE) cir.setReturnValue(false);
    }
}
*///?}
