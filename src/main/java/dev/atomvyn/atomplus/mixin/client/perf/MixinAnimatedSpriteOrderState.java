package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.11 {
import net.minecraft.client.renderer.texture.SpriteContents;
import dev.atomvyn.atomplus.client.perf.AnimatedSpriteOrder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(SpriteContents.AnimationState.class)
public abstract class MixinAnimatedSpriteOrderState implements AnimatedSpriteOrder.Interpolated {
    @Unique
    private boolean atomplus$interpolateFrames;

    @Override
    public boolean atomplus$interpolateFrames() {
        return this.atomplus$interpolateFrames;
    }

    @Override
    public void atomplus$interpolateFrames(boolean interpolate) {
        this.atomplus$interpolateFrames = interpolate;
    }
}
//?}
