package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.8 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import dev.atomvyn.atomplus.client.perf.GuiItemBake;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStackRenderState.class)
public class MixinGuiItemBakeState implements GuiItemBake.Access {
    @Unique
    private int atomplus$baked;
    @Unique
    private TextureAtlasSprite atomplus$glintSprite;

    @Override
    public void atomplus$bake(int reason) {
        this.atomplus$baked |= reason;
    }

    @Override
    public int atomplus$baked() {
        return this.atomplus$baked;
    }

    @Override
    public void atomplus$setGlintSprite(TextureAtlasSprite sprite) {
        this.atomplus$glintSprite = sprite;
    }

    @Override
    public TextureAtlasSprite atomplus$glintSprite() {
        return this.atomplus$glintSprite;
    }

    @Inject(method = "clear", at = @At("TAIL"))
    private void atomplus$clearBaked(CallbackInfo ci) {
        this.atomplus$baked = 0;
    }

    @ModifyReturnValue(method = "isAnimated", at = @At("RETURN"))
    private boolean atomplus$bakedAnimated(boolean original) {
        return original || this.atomplus$baked != 0 && GuiItemBake.animated((ItemStackRenderState) (Object) this);
    }
}
//?}
