package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.11 && < 26.4 {
/*import dev.atomvyn.atomplus.client.perf.TextureManagerVersion;
import net.minecraft.client.renderer.texture.TextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureManager.class)
public abstract class MixinRenderTypeTexturesVersion implements TextureManagerVersion {

    @Unique
    private int atomplus$version;

    @Inject(method = {"register", "release", "close"}, at = @At("HEAD"))
    private void atomplus$changeTextures(CallbackInfo ci) {
        this.atomplus$version++;
    }

    @Override
    public int atomplus$getVersion() {
        return this.atomplus$version;
    }
}
*///?}
