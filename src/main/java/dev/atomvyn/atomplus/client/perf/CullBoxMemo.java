package dev.atomvyn.atomplus.client.perf;

import net.minecraft.world.phys.AABB;

public interface CullBoxMemo {
    AABB atomplus$moveCullBox(AABB base, double dx, double dy, double dz);
}
