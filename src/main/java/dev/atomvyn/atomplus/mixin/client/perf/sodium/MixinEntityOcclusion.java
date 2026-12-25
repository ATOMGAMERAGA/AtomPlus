package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.atomvyn.atomplus.client.perf.EntityOcclusion;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Joins vanilla's own box test, so renderers that opt out of culling, leashes and beams keep their exceptions
@Mixin(EntityRenderer.class)
public abstract class MixinEntityOcclusion {
    @ModifyExpressionValue(method = "shouldRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/culling/Frustum;isVisible(Lnet/minecraft/world/phys/AABB;)Z", ordinal = 0))
    private boolean atomplus$skipHidden(boolean visible, @Local(argsOnly = true) Entity entity, @Local(ordinal = 0) AABB box) {
        return visible && !EntityOcclusion.hides(entity, box);
    }
}
//?}
