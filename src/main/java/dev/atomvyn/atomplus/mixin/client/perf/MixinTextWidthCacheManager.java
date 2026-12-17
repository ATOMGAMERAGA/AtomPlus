package dev.atomvyn.atomplus.mixin.client.perf;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontManager;
import dev.atomvyn.atomplus.client.perf.TextWidthCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FontManager.class)
public abstract class MixinTextWidthCacheManager {
    @ModifyReturnValue(method = {"createFont", "createFontFilterFishy"}, at = @At("RETURN"))
    private Font atomplus$enableWidthCache(Font font) {
        if (font.getClass() == Font.class) {
            ((TextWidthCache.Access) font).atomplus$enableWidthCache();
        }
        return font;
    }
}
