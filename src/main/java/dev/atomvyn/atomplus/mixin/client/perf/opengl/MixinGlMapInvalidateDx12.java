package dev.atomvyn.atomplus.mixin.client.perf.opengl;

//? if >= 1.21.8 && < 26.2 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.renderpearl.backend.opengl.GlStateManager;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlCommandEncoder")
public abstract class MixinGlMapInvalidateDx12 {
    @Unique
    private static Boolean atomplus$glOnDx12;

    @ModifyExpressionValue(method = "mapBuffer(Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;ZZ)Lcom/mojang/renderpearl/api/buffers/GpuBuffer$MappedView;", at = @At(value = "CONSTANT", args = "intValue=34"))
    private int atomplus$dropInvalidateRange(int flags) {
        if (atomplus$glOnDx12 == null) {
            atomplus$glOnDx12 = Util.getPlatform() == Util.OS.WINDOWS && Util.isAarch64() || GlStateManager._getString(7937).startsWith("D3D12");
        }
        return atomplus$glOnDx12 ? flags & ~32 : flags;
    }
}
*///?}
