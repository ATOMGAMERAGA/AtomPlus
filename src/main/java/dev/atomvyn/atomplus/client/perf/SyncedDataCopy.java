package dev.atomvyn.atomplus.client.perf;

import net.minecraft.network.syncher.EntityDataAccessor;

public interface SyncedDataCopy {
    void atomplus$storeSyncedValue(EntityDataAccessor<?> accessor, Object value);
}
