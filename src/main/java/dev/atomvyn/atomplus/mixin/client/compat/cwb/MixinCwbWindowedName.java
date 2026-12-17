package dev.atomvyn.atomplus.mixin.client.compat.cwb;

//? if >= 1.21.11 {
import net.minecraft.util.Util;
//?} else
/*import net.minecraft.Util;*/
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Set;

@Pseudo
@Mixin(targets = "dev.kirant.cwb.util.Components", remap = false)
public abstract class MixinCwbWindowedName {
    private static final Set<String> atomplus$RENAMED = Set.of(
            "cwb.fullscreenMode.windowed",
            "cwb.options.fullscreenMode.tooltip.windows",
            "cwb.options.windowedFullscreenType",
            "cwb.options.windowedFullscreenType.tooltip");

    @ModifyVariable(method = "translatable", at = @At("HEAD"), argsOnly = true, remap = false, require = 0)
    private static String atomplus$renameWindowed(String key) {
        return Util.getPlatform() == Util.OS.WINDOWS && atomplus$RENAMED.contains(key) ? "atomplus." + key : key;
    }
}
