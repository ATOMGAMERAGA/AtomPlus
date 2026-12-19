package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.11 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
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
        at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/device/GpuDevice;createTextureView(Lcom/mojang/renderpearl/api/textures/GpuTexture;)Lcom/mojang/renderpearl/api/textures/GpuTextureView;")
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
