package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 1.21.8 {
import java.util.Map;
//? if >= 26.2 {
import net.caffeinemc.mods.sodium.client.gpu.device.batch.MultiDrawBatch;
//?} else {
/*import net.caffeinemc.mods.sodium.client.gl.device.MultiDrawBatch;
*///?}
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import dev.atomvyn.atomplus.client.perf.RegionOcclusion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion", remap = false)
public abstract class MixinOcclusionRegion implements RegionOcclusion {
    @Shadow
    @Final
    private Map<TerrainRenderPass, MultiDrawBatch> cachedBatches;

    @Shadow
    public abstract void clearAllCachedBatches();

    @Unique
    private final long[] atomplus$hiddenSections = new long[RenderRegion.REGION_SIZE / Long.SIZE];
    @Unique
    private final long[] atomplus$testedSections = new long[RenderRegion.REGION_SIZE / Long.SIZE];
    @Unique
    private final long[] atomplus$sectionBounds = new long[RenderRegion.REGION_SIZE];
    @Unique
    private final long[] atomplus$changedAt = new long[RenderRegion.REGION_SIZE];
    @Unique
    private final int[] atomplus$animatedBounds = new int[RenderRegion.REGION_SIZE];
    @Unique
    private int atomplus$testedGeneration;
    @Unique
    private long atomplus$hiddenAfter;
    @Unique
    private int atomplus$culledPasses;

    @Override
    public long[] atomplus$getHiddenSections() {
        return this.atomplus$hiddenSections;
    }

    @Override
    public long[] atomplus$getTestedSections() {
        return this.atomplus$testedSections;
    }

    @Override
    public long[] atomplus$getSectionBounds() {
        return this.atomplus$sectionBounds;
    }

    @Override
    public long[] atomplus$getChangedAt() {
        return this.atomplus$changedAt;
    }

    @Override
    public int[] atomplus$getAnimatedBounds() {
        return this.atomplus$animatedBounds;
    }

    @Override
    public int atomplus$getTestedGeneration() {
        return this.atomplus$testedGeneration;
    }

    @Override
    public void atomplus$setTestedGeneration(int generation) {
        this.atomplus$testedGeneration = generation;
    }

    @Override
    public long atomplus$getHiddenAfter() {
        return this.atomplus$hiddenAfter;
    }

    @Override
    public void atomplus$setHiddenAfter(long captures) {
        this.atomplus$hiddenAfter = captures;
    }

    @Override
    public void atomplus$clearBatches() {
        int culled = this.atomplus$culledPasses;

        for (int index = 0; index < DefaultTerrainRenderPasses.ALL.length; index++) {
            MultiDrawBatch batch = this.cachedBatches.get(DefaultTerrainRenderPasses.ALL[index]);

            if (batch != null && batch.isFilled)
                culled |= 1 << index;
        }

        this.clearAllCachedBatches();
        this.atomplus$culledPasses = culled;
    }

    @Override
    public boolean atomplus$takeRefill(TerrainRenderPass pass) {
        int bit = atomplus$bit(pass);

        if ((this.atomplus$culledPasses & bit) == 0)
            return false;

        this.atomplus$culledPasses &= ~bit;

        return true;
    }

    @Inject(method = "clearAllCachedBatches", at = @At("HEAD"))
    private void atomplus$sodiumClearedAll(CallbackInfo ci) {
        this.atomplus$culledPasses = 0;
    }

    @Inject(method = "clearCachedBatchFor", at = @At("HEAD"))
    private void atomplus$sodiumCleared(TerrainRenderPass pass, CallbackInfo ci) {
        this.atomplus$culledPasses &= ~atomplus$bit(pass);
    }

    @Unique
    private static int atomplus$bit(TerrainRenderPass pass) {
        for (int index = 0; index < DefaultTerrainRenderPasses.ALL.length; index++) {
            if (DefaultTerrainRenderPasses.ALL[index] == pass)
                return 1 << index;
        }

        return 0;
    }
}
//?}
