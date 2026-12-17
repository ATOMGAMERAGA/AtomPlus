package dev.atomvyn.atomplus.mixin.client.perf;

import net.minecraft.world.level.block.entity.ChestLidController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChestLidController.class)
public interface ChestLidControllerAccessor {
    @Accessor("shouldBeOpen")
    boolean atomplus$shouldBeOpen();

    @Accessor("openness")
    float atomplus$openness();

    @Accessor("oOpenness")
    float atomplus$oOpenness();
}
