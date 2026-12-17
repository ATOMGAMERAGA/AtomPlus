package dev.atomvyn.atomplus.mixin.client.perf;

import net.minecraft.world.level.chunk.LevelChunk;
import dev.atomvyn.atomplus.client.perf.ChunkPrefetchCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public abstract class MixinEntityCullingPrefetchChunk implements ChunkPrefetchCache {
    @Unique
    private Object[] atomplus$prefetch;
    @Unique
    private int atomplus$prefetchGeneration;

    @Override
    public Object[] atomplus$storedPrefetch() {
        return this.atomplus$prefetch;
    }

    @Override
    public int atomplus$prefetchGeneration() {
        return this.atomplus$prefetchGeneration;
    }

    @Override
    public void atomplus$setPrefetch(Object[] cullables, int generation) {
        this.atomplus$prefetch = cullables;
        this.atomplus$prefetchGeneration = generation;
    }

    @Inject(method = {"setBlockEntity", "removeBlockEntity", "clearAllBlockEntities"}, at = @At("HEAD"))
    private void atomplus$invalidateOnChange(CallbackInfo ci) {
        this.atomplus$invalidatePrefetch();
    }

    @Inject(method = "getBlockEntity(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/chunk/LevelChunk$EntityCreationType;)Lnet/minecraft/world/level/block/entity/BlockEntity;", at = @At(value = "INVOKE", target = "Ljava/util/Map;remove(Ljava/lang/Object;)Ljava/lang/Object;", ordinal = 1))
    private void atomplus$invalidateOnDrop(CallbackInfoReturnable<?> cir) {
        this.atomplus$invalidatePrefetch();
    }
}
