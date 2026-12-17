package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.1 {
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import dev.atomvyn.atomplus.client.perf.ParticleAirCollision;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunkSection.class)
public abstract class MixinParticleCollisionReachSection {
    @Inject(method = "setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;", at = @At("RETURN"))
    private void atomplus$bumpAfterCounts(CallbackInfoReturnable<BlockState> cir) {
        ((ParticleAirCollision.Reach) ((LevelChunkSection) (Object) this).getStates()).atomplus$bumpPaletteVersion();
    }
}
//?}
