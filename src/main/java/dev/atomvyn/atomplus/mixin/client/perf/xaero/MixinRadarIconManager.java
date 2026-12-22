package dev.atomvyn.atomplus.mixin.client.perf.xaero;

//? if xaerominimap {
/*import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import dev.atomvyn.atomplus.compat.XaeroRadarIconCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xaero.common.icon.XaeroIcon;
import xaero.hud.minimap.radar.icon.RadarIconManager;

@Pseudo
@Mixin(targets = "xaero.hud.minimap.radar.icon.RadarIconManager", remap = false)
public class MixinRadarIconManager {
    @Unique
    private final XaeroRadarIconCache atomplus$icons = new XaeroRadarIconCache();

    @Inject(method = "get*", at = @At("HEAD"), cancellable = true, remap = false)
    private void atomplus$cachedIcon(CallbackInfoReturnable<XaeroIcon> cir, @Local(argsOnly = true) Entity entity) {
        Object icon = atomplus$icons.get(entity.getId());
        if (icon != null) cir.setReturnValue((XaeroIcon) icon);
    }

    @Inject(method = "get*", at = @At("RETURN"), remap = false)
    private void atomplus$storeIcon(CallbackInfoReturnable<XaeroIcon> cir, @Local(argsOnly = true) Entity entity) {
        if (cir.getReturnValue() != RadarIconManager.DOT) atomplus$icons.put(entity.getId(), cir.getReturnValue());
    }

    @Inject(method = "reset", at = @At("HEAD"), remap = false)
    private void atomplus$clearIcons(CallbackInfo ci) {
        atomplus$icons.clear();
    }
}
*///?}
