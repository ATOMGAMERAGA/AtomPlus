//~ identifier
package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.5 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.Identifier;
import dev.atomvyn.atomplus.client.perf.DhLodDepth;
import dev.atomvyn.atomplus.client.perf.IrisShaders;
import dev.atomvyn.atomplus.client.perf.SkyFarPlane;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ShaderManager.class)
public abstract class MixinShaderSourcePatch {
    @Unique
    private static final String atomplus$RGSS_SHADER = "shaders/blocks/block_layer_opaque.fsh";
    @Unique
    private static final String atomplus$RGSS_BLEND = "    float blendFactor = smoothstep(transitionStart, transitionEnd, maxTexelSize);\n";
    @Unique
    private static final String atomplus$RGSS_SKIP = "    if (blendFactor == 0.0) {\n        return sampleNearest(source, uv, pixelSize, du, dv, texelScreenSize);\n    }\n";

    //? if >= 26.3 {
    @ModifyExpressionValue(method = "loadShader", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/Resource;readAllAsString()Ljava/lang/String;"))
    //?} else {
    /*@ModifyExpressionValue(method = "loadShader", at = @At(value = "INVOKE", target = "Lorg/apache/commons/io/IOUtils;toString(Ljava/io/Reader;)Ljava/lang/String;"))
    *///?}
    private static String atomplus$patchSources(String contents, @Local(argsOnly = true) Identifier location) {
        contents = SkyFarPlane.patch(location, contents);
        contents = DhLodDepth.patchFade(location.toString(), contents);
        return atomplus$rgssSkip(location, contents);
    }

    @Unique
    private static String atomplus$rgssSkip(Identifier location, String source) {
        if (!location.getNamespace().equals("sodium") || !location.getPath().equals(atomplus$RGSS_SHADER)
                || IrisShaders.packInUse()) {
            return source;
        }
        String normalized = source.replace("\r\n", "\n");
        if (!normalized.contains(atomplus$RGSS_BLEND)) {
            return source;
        }
        return normalized.replace(atomplus$RGSS_BLEND, atomplus$RGSS_BLEND + atomplus$RGSS_SKIP);
    }
}
//?}
