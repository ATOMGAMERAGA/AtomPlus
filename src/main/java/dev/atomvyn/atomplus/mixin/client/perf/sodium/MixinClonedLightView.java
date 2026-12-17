package dev.atomvyn.atomplus.mixin.client.perf.sodium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.lighting.LayerLightEventListener;
import dev.atomvyn.atomplus.client.perf.LightNibbleView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.cloned.ClonedChunkSection", remap = false)
public abstract class MixinClonedLightView {
    @WrapOperation(method = "copyLightArray", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/lighting/LayerLightEventListener;getDataLayerData(Lnet/minecraft/core/SectionPos;)Lnet/minecraft/world/level/chunk/DataLayer;", remap = true), remap = false, require = 0)
    private static DataLayer atomplus$viewLight(LayerLightEventListener listener, SectionPos pos, Operation<DataLayer> original) {
        LightNibbleView.viewer = Thread.currentThread();
        try {
            return original.call(listener, pos);
        } finally {
            LightNibbleView.viewer = null;
        }
    }
}
