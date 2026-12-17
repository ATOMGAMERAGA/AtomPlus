package dev.atomvyn.atomplus.client.perf;

//? if sodium {
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;

public interface RegionOcclusion {

    long[] atomplus$getHiddenSections();

    long[] atomplus$getTestedSections();

    long[] atomplus$getSectionBounds();

    long[] atomplus$getChangedAt();

    int[] atomplus$getAnimatedBounds();

    int atomplus$getTestedGeneration();

    void atomplus$setTestedGeneration(int generation);

    long atomplus$getHiddenAfter();

    void atomplus$setHiddenAfter(long captures);

    void atomplus$clearBatches();

    boolean atomplus$takeRefill(TerrainRenderPass pass);
}
//?}
