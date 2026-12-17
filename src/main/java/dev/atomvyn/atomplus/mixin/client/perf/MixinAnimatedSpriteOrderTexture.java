package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.11 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.texture.SpriteContents;
import dev.atomvyn.atomplus.client.perf.AnimatedSpriteOrder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.renderer.texture.SpriteContents$AnimatedTexture")
public abstract class MixinAnimatedSpriteOrderTexture {
    @Shadow
    @Final
    boolean interpolateFrames;

    @ModifyReturnValue(method = "createAnimationState", at = @At("RETURN"))
    private SpriteContents.AnimationState atomplus$markInterpolated(SpriteContents.AnimationState state) {
        if (state != null)
            ((AnimatedSpriteOrder.Interpolated) state).atomplus$interpolateFrames(this.interpolateFrames);

        return state;
    }
}
//?}
