package dev.atomvyn.atomplus.mixin.client.perf.atmospherics;

//? if >= 1.21.11 && < 26.2 {
/*import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import dev.atomvyn.atomplus.client.perf.SkyFarPlane;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = LevelRenderer.class, priority = 1500)
public class MixinAtmosphericsSkyLayers {
    @TargetHandler(mixin = "com.beash.atmospherics.mixin.WorldRendererMixin", name = "ambientfog$renderHorizonHazeLayer")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;debugQuads()Lnet/minecraft/client/renderer/rendertype/RenderType;"), require = 0, expect = 0)
    private static RenderType atomplus$farAtmosphericsHaze(Operation<RenderType> original) {
        return SkyFarPlane.isDrawing() ? SkyFarPlane.farDebugQuads() : original.call();
    }

    @TargetHandler(mixin = "com.beash.atmospherics.mixin.WorldRendererMixin", name = "ambientfog$renderCometLayer")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;debugQuads()Lnet/minecraft/client/renderer/rendertype/RenderType;"), require = 0, expect = 0)
    private static RenderType atomplus$farAtmosphericsComets(Operation<RenderType> original) {
        return SkyFarPlane.isDrawing() ? SkyFarPlane.farDebugQuads() : original.call();
    }
    /^? if >= 26.1 {^/

    @TargetHandler(mixin = "com.beash.ambientfog.mixin.WorldRendererMixin", name = "ambientfog$renderHorizonHazeLayer")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;debugQuads()Lnet/minecraft/client/renderer/rendertype/RenderType;"), require = 0, expect = 0)
    private static RenderType atomplus$farAmbientfogHaze(Operation<RenderType> original) {
        return SkyFarPlane.isDrawing() ? SkyFarPlane.farDebugQuads() : original.call();
    }

    @TargetHandler(mixin = "com.beash.ambientfog.mixin.WorldRendererMixin", name = "ambientfog$renderCometLayer")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;debugQuads()Lnet/minecraft/client/renderer/rendertype/RenderType;"), require = 0, expect = 0)
    private static RenderType atomplus$farAmbientfogComets(Operation<RenderType> original) {
        return SkyFarPlane.isDrawing() ? SkyFarPlane.farDebugQuads() : original.call();
    }
    /^?}^/
}
*///?}
