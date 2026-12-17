package dev.atomvyn.atomplus.mixin.client.perf;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import dev.atomvyn.atomplus.client.perf.BlockEntityCullBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockEntity.class)
public abstract class MixinBlockEntityCullBox implements BlockEntityCullBox {
    @Unique
    private AABB atomplus$cullBox;
    @Unique
    private int atomplus$cullBoxEpoch;

    @Override
    public AABB atomplus$storedCullBox() {
        return this.atomplus$cullBox;
    }

    @Override
    public int atomplus$cullBoxEpoch() {
        return this.atomplus$cullBoxEpoch;
    }

    @Override
    public void atomplus$setCullBox(AABB box, int rendererEpoch) {
        this.atomplus$cullBox = box;
        this.atomplus$cullBoxEpoch = rendererEpoch;
    }
}
