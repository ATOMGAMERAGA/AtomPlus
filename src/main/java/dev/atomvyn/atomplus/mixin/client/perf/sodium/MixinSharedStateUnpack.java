package dev.atomvyn.atomplus.mixin.client.perf.sodium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.caffeinemc.mods.sodium.client.world.cloned.ChunkRenderContext;
import net.caffeinemc.mods.sodium.client.world.cloned.ClonedChunkSection;
import net.minecraft.world.level.block.state.BlockState;
import dev.atomvyn.atomplus.client.perf.SectionStates;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.LevelSlice", remap = false)
public abstract class MixinSharedStateUnpack {
    @Shadow @Final
    private BlockState[][] blockArrays;

    @Unique
    private BlockState[][] atomplus$ownArrays;

    @Unique
    private SectionStates.Shared[] atomplus$held;

    @WrapOperation(method = "copySectionData", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/world/LevelSlice;unpackBlockData"), require = 0)
    private void atomplus$shareUnpacked(LevelSlice slice, BlockState[] blockArray, ChunkRenderContext context, ClonedChunkSection section, Operation<Void> original, ChunkRenderContext sliceContext, int sectionIndex) {
        if (this.atomplus$ownArrays == null) {
            this.atomplus$ownArrays = this.blockArrays.clone();
            this.atomplus$held = new SectionStates.Shared[this.blockArrays.length];
        }

        SectionStates.Shared held = this.atomplus$held[sectionIndex];
        if (held != null) {
            this.atomplus$held[sectionIndex] = null;
            held.release();
        }

        BlockState[] shared = SectionStates.shared(section, context, this.atomplus$held, sectionIndex);
        if (shared != null) {
            this.blockArrays[sectionIndex] = shared;
            return;
        }

        BlockState[] own = this.atomplus$ownArrays[sectionIndex];
        this.blockArrays[sectionIndex] = own;
        original.call(slice, own, context, section);
    }

    @Inject(method = "reset", at = @At("HEAD"), require = 0)
    private void atomplus$releaseShared(CallbackInfo ci) {
        if (this.atomplus$held != null) {
            SectionStates.release(this.atomplus$held);
        }
    }
}
