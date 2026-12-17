package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.11 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureAtlas.class)
public abstract class MixinAtlasScratchView {
    @Unique
    private GpuTexture atomplus$scratchTexture;

    @Unique
    private GpuTextureView atomplus$scratchView;

    @WrapOperation(
        method = "uploadInitialContents",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/GpuDevice;createTextureView(Lcom/mojang/blaze3d/textures/GpuTexture;)Lcom/mojang/blaze3d/textures/GpuTextureView;")
    )
    private GpuTextureView atomplus$shareScratchView(GpuDevice device, GpuTexture scratchTexture, Operation<GpuTextureView> original) {
        if (scratchTexture == this.atomplus$scratchTexture) {
            return this.atomplus$scratchView;
        }
        GpuTextureView view = original.call(device, scratchTexture);
        this.atomplus$scratchTexture = scratchTexture;
        this.atomplus$scratchView = view;
        return view;
    }

    @Inject(method = "uploadInitialContents", at = @At("TAIL"))
    private void atomplus$forgetScratchView(CallbackInfo ci) {
        this.atomplus$scratchTexture = null;
        this.atomplus$scratchView = null;
    }
}
//?}
