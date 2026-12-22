package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 26.4 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.atomvyn.atomplus.client.perf.LeafDetail;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", remap = false)
public abstract class MixinLeafDetailSolid {
    @ModifyExpressionValue(method = "renderModel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/ModelBlockRenderer;forceOpaque(ZLnet/minecraft/world/level/block/state/BlockState;)Z", remap = true), remap = false)
    private boolean atomplus$solidFarLeaves(boolean opaque, @Local(argsOnly = true) BlockState state) {
        return state.getBlock() instanceof LeavesBlock && ((LeafDetail.Mesher) this).atomplus$solidLeaves() || opaque;
    }
}
//?}
