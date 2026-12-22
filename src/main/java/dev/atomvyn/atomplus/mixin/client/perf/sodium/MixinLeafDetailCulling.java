package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 26.4 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.atomvyn.atomplus.client.perf.LeafDetail;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext", remap = false)
public abstract class MixinLeafDetailCulling implements LeafDetail.Mesher {
    // set only while a distant chunk section is meshed
    @Unique
    private boolean atomplus$farLeaves;
    @Unique
    private boolean atomplus$metLeaves;

    @Shadow
    protected BlockState state;
    @Shadow
    protected BlockPos pos;

    @Override
    public void atomplus$beginLeaves(boolean far) {
        this.atomplus$farLeaves = far;
        this.atomplus$metLeaves = false;
    }

    @Override
    public int atomplus$endLeaves() {
        int detail = !this.atomplus$metLeaves ? LeafDetail.NO_LEAVES : this.atomplus$farLeaves ? LeafDetail.FAR : LeafDetail.NEAR;
        this.atomplus$farLeaves = false;
        return detail;
    }

    @Override
    public boolean atomplus$solidLeaves() {
        this.atomplus$metLeaves = true;
        return this.atomplus$farLeaves;
    }

    @ModifyExpressionValue(method = "shouldDrawSide", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;skipRendering(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z", remap = true), remap = false)
    private boolean atomplus$hideInnerLeafFace(boolean skip, Direction facing, @Local(name = "neighborBlockState") BlockState neighbor, @Local(name = "neighborPos") BlockPos.MutableBlockPos neighborPos) {
        return skip || this.atomplus$farLeaves && this.state.getBlock() instanceof LeavesBlock && neighbor.getBlock() instanceof LeavesBlock
                && LeafDetail.sameSection(this.pos, neighborPos);
    }
}
//?}
