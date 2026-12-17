package dev.atomvyn.atomplus.client.perf;

import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.compat.Mods;
import dev.atomvyn.atomplus.mixin.client.perf.BaseSpawnerSpinAccessor;
import dev.atomvyn.atomplus.mixin.client.perf.ChestLidControllerAccessor;
import dev.atomvyn.atomplus.mixin.client.perf.ChestLidHolderAccessor;
import dev.atomvyn.atomplus.mixin.client.perf.EnderChestLidHolderAccessor;

public final class IdleBlockEntityTicks {
    private static final boolean CHESTS = !Mods.loaded("lithium") && !Mods.loaded("obe");

    private IdleBlockEntityTicks() {
    }

    public static boolean isIdle(BlockEntity entity) {
        if (!AtomPlusToggles.idleBlockEntityTicks)
            return false;
        Level level = entity.getLevel();
        if (level == null || !level.isClientSide())
            return false;

        Class<?> type = entity.getClass();
        if (type == SpawnerBlockEntity.class)
            return isStillAndAlone(level, entity, ((SpawnerBlockEntity) entity).getSpawner());
        if (!CHESTS)
            return false;
        if (type == ChestBlockEntity.class || type == TrappedChestBlockEntity.class)
            return isResting((ChestLidControllerAccessor) ((ChestLidHolderAccessor) entity).atomplus$chestLidController());
        if (type == EnderChestBlockEntity.class)
            return isResting((ChestLidControllerAccessor) ((EnderChestLidHolderAccessor) entity).atomplus$chestLidController());
        return false;
    }

    private static boolean isResting(ChestLidControllerAccessor lid) {
        float openness = lid.atomplus$openness();
        boolean moving = lid.atomplus$shouldBeOpen() ? openness < 1.0F : openness > 0.0F;
        return !moving && Float.floatToRawIntBits(lid.atomplus$oOpenness()) == Float.floatToRawIntBits(openness);
    }

    private static boolean isStillAndAlone(Level level, BlockEntity entity, BaseSpawner spawner) {
        BaseSpawnerSpinAccessor spin = (BaseSpawnerSpinAccessor) spawner;
        return Double.doubleToRawLongBits(spin.atomplus$oSpin()) == Double.doubleToRawLongBits(spin.atomplus$spin())
            && !spin.atomplus$isNearPlayer(level, entity.getBlockPos());
    }
}
