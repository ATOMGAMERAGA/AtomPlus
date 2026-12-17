package dev.atomvyn.atomplus.mixin.client.perf.dh;

//? if >= 1.21.10 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.atomvyn.atomplus.client.perf.DhLodDepth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.seibel.distanthorizons.common.render.openGl.glObject.shader.GlShader", remap = false)
public class MixinDhGlShader {
    @ModifyReturnValue(method = "loadFile", at = @At("RETURN"), require = 0)
    private static String atomplus$dhGlFadeSource(String source, String path) {
        return DhLodDepth.patchFade(path, source);
    }
}
//?}
