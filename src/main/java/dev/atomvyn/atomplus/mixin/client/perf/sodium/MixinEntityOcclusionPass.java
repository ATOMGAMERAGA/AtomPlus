package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 26.4 {
import com.llamalad7.mixinextras.sugar.Local;
import dev.atomvyn.atomplus.client.perf.EntityOcclusion;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public abstract class MixinEntityOcclusionPass {
    @Inject(method = "extractVisibleEntities", at = @At("HEAD"))
    private void atomplus$beginOcclusion(CallbackInfo ci, @Local(argsOnly = true) Camera camera) {
        Vec3 position = camera.position();
        EntityOcclusion.begin(position.x, position.y, position.z);
    }

    @Inject(method = "extractBlockOutline", at = @At("HEAD"))
    private void atomplus$endOcclusion(CallbackInfo ci) {
        EntityOcclusion.end();
    }
}
//?}
