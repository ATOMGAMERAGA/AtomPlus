package dev.atomvyn.atomplus.mixin.client.perf;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.SyncedDataCopy;
import dev.atomvyn.atomplus.mixin.AtomPlusMixinPlugin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = Entity.class, priority = 999)
public abstract class MixinEntitySyncedDataCopy implements SyncedDataCopy {
    @Unique
    private static final boolean atomplus$STORED = !AtomPlusMixinPlugin.isDisabled("dev.atomvyn.atomplus.mixin.client.perf.MixinSyncedDataStore");

    @Shadow
    @Final
    protected static EntityDataAccessor<Byte> DATA_SHARED_FLAGS_ID;
    @Shadow
    @Final
    private static EntityDataAccessor<Optional<Component>> DATA_CUSTOM_NAME;
    @Shadow
    @Final
    private static EntityDataAccessor<Boolean> DATA_CUSTOM_NAME_VISIBLE;

    @Unique
    private byte atomplus$sharedFlags;
    @Unique
    private Optional<?> atomplus$customName = Optional.empty();
    @Unique
    private boolean atomplus$customNameVisible;

    @Override
    public void atomplus$storeSyncedValue(EntityDataAccessor<?> accessor, Object value) {
        if (accessor == DATA_SHARED_FLAGS_ID)
            this.atomplus$sharedFlags = (Byte) value;
        else if (accessor == DATA_CUSTOM_NAME)
            this.atomplus$customName = (Optional<?>) value;
        else if (accessor == DATA_CUSTOM_NAME_VISIBLE)
            this.atomplus$customNameVisible = (Boolean) value;
    }

    @Unique
    private static boolean atomplus$copies() {
        return atomplus$STORED && AtomPlusToggles.syncedDataCopies;
    }

    @WrapOperation(method = {"getSharedFlag", "getCustomName", "hasCustomName", "isCustomNameVisible"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/network/syncher/SynchedEntityData;get(Lnet/minecraft/network/syncher/EntityDataAccessor;)Ljava/lang/Object;"))
    private Object atomplus$readCopy(SynchedEntityData data, EntityDataAccessor<?> accessor, Operation<Object> original) {
        if (atomplus$copies()) {
            if (accessor == DATA_SHARED_FLAGS_ID)
                return this.atomplus$sharedFlags;
            if (accessor == DATA_CUSTOM_NAME)
                return this.atomplus$customName;
            if (accessor == DATA_CUSTOM_NAME_VISIBLE)
                return this.atomplus$customNameVisible;
        }
        return original.call(data, accessor);
    }
}
