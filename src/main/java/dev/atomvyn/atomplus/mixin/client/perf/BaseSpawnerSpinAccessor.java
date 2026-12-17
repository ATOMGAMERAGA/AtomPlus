package dev.atomvyn.atomplus.mixin.client.perf;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BaseSpawner.class)
public interface BaseSpawnerSpinAccessor {
    @Accessor("spin")
    double atomplus$spin();

    @Accessor("oSpin")
    double atomplus$oSpin();

    @Invoker("isNearPlayer")
    boolean atomplus$isNearPlayer(Level level, BlockPos pos);
}
