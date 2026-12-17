package dev.atomvyn.atomplus.mixin.client.perf;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import dev.atomvyn.atomplus.client.perf.BlockEntityCenter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockEntity.class)
public abstract class MixinBlockEntityRenderDistanceCenter implements BlockEntityCenter {
    @Unique
    private Vec3 atomplus$center;

    @Override
    public Vec3 atomplus$center() {
        return this.atomplus$center;
    }

    @Override
    public void atomplus$setCenter(Vec3 center) {
        this.atomplus$center = center;
    }
}
