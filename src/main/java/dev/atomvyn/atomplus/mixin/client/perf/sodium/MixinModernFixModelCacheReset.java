package dev.atomvyn.atomplus.mixin.client.perf.sodium;

import dev.atomvyn.atomplus.client.perf.ModernFixModelCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer", remap = false)
public abstract class MixinModernFixModelCacheReset {
    @Inject(method = "initRenderer", at = @At("RETURN"))
    private void atomplus$resetModernFixModels(CallbackInfo ci) {
        ModernFixModelCache.reset();
    }
}
