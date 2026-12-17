package dev.atomvyn.atomplus.mixin.client.perf;

import net.minecraft.client.Minecraft;
import dev.atomvyn.atomplus.client.perf.InventoryClassPreload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinInventoryClassPreload {
    @Inject(method = "onGameLoadFinished", at = @At("TAIL"))
    private void atomplus$preloadInventoryClasses(CallbackInfo ci) {
        InventoryClassPreload.start();
    }
}
