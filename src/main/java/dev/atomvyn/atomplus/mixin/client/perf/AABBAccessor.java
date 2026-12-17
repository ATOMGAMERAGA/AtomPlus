package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.1 {
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AABB.class)
public interface AABBAccessor {
    @Mutable
    @Accessor("minX")
    void atomplus$setMinX(double minX);

    @Mutable
    @Accessor("minY")
    void atomplus$setMinY(double minY);

    @Mutable
    @Accessor("minZ")
    void atomplus$setMinZ(double minZ);

    @Mutable
    @Accessor("maxX")
    void atomplus$setMaxX(double maxX);

    @Mutable
    @Accessor("maxY")
    void atomplus$setMaxY(double maxY);

    @Mutable
    @Accessor("maxZ")
    void atomplus$setMaxZ(double maxZ);
}
//?}
