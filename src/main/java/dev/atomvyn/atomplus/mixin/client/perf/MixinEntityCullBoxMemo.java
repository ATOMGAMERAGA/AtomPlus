package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.3 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.At;
*///?}
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import dev.atomvyn.atomplus.client.perf.CullBoxMemo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public abstract class MixinEntityCullBoxMemo implements CullBoxMemo {
    @Unique
    private AABB atomplus$memoBase;
    @Unique
    private long atomplus$memoDx;
    @Unique
    private long atomplus$memoDy;
    @Unique
    private long atomplus$memoDz;
    @Unique
    private AABB atomplus$memoBox;

    @Override
    public AABB atomplus$moveCullBox(AABB base, double dx, double dy, double dz) {
        if (!RenderSystem.isOnRenderThread()) {
            return base.move(dx, dy, dz);
        }
        long bx = Double.doubleToRawLongBits(dx);
        long by = Double.doubleToRawLongBits(dy);
        long bz = Double.doubleToRawLongBits(dz);
        if (base != this.atomplus$memoBase || bx != this.atomplus$memoDx || by != this.atomplus$memoDy || bz != this.atomplus$memoDz) {
            this.atomplus$memoBox = base.move(dx, dy, dz);
            this.atomplus$memoBase = base;
            this.atomplus$memoDx = bx;
            this.atomplus$memoDy = by;
            this.atomplus$memoDz = bz;
        }
        return this.atomplus$memoBox;
    }

    //? if >= 26.3 {
    /*// AABB.move is pure, so the memo computes misses itself rather than through original
    @WrapOperation(method = "getInterpolatedBoundingBox", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;move(DDD)Lnet/minecraft/world/phys/AABB;"))
    private AABB atomplus$memoInterpolatedBox(AABB base, double dx, double dy, double dz, Operation<AABB> original) {
        return this.atomplus$moveCullBox(base, dx, dy, dz);
    }
    *///?}
}
