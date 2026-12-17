package dev.atomvyn.atomplus.mixin.client.perf;

import net.minecraft.client.renderer.texture.SpriteContents;
import dev.atomvyn.atomplus.client.perf.UpscaledSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(SpriteContents.class)
public abstract class MixinSpriteContentsUpscale implements UpscaledSprite {
    @Unique
    private int atomplus$upscale = 1;

    @Override
    public int atomplus$upscale() {
        return this.atomplus$upscale;
    }

    @Override
    public void atomplus$setUpscale(int factor) {
        this.atomplus$upscale = factor;
    }
}
