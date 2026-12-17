package dev.atomvyn.atomplus.mixin.client.perf;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.atomvyn.atomplus.client.perf.BlockEntityLight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockEntity.class)
public class MixinBlockEntityLightCacheHolder implements BlockEntityLight.Access {
    @Unique
    private BlockState atomplus$lightState;
    @Unique
    private int atomplus$lightGeneration;
    @Unique
    private int atomplus$light;

    @Override
    public int atomplus$cachedLight(int generation, BlockState state) {
        return this.atomplus$lightState == state && this.atomplus$lightGeneration == generation ? this.atomplus$light : -1;
    }

    @Override
    public void atomplus$cacheLight(int generation, BlockState state, int light) {
        this.atomplus$lightState = state;
        this.atomplus$lightGeneration = generation;
        this.atomplus$light = light;
    }
}
