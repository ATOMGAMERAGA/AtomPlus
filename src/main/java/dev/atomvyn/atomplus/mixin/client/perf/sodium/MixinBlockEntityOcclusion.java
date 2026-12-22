package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 26.4 {
import com.llamalad7.mixinextras.sugar.Local;
import dev.atomvyn.atomplus.client.perf.EntityOcclusion;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer", remap = false)
public abstract class MixinBlockEntityOcclusion {
    // Global block entities such as beacons draw far outside their block
    @Inject(method = "extractBlockEntity", at = @At("HEAD"), cancellable = true)
    private void atomplus$skipHidden(CallbackInfo ci, @Local(argsOnly = true) BlockEntity blockEntity, @Local(argsOnly = true) boolean global) {
        if (!global && EntityOcclusion.hides(blockEntity))
            ci.cancel();
    }
}
//?}
