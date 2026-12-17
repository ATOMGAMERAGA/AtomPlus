package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.1 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.phys.AABB;
import dev.atomvyn.atomplus.mixin.AtomPlusMixinPlugin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityCullBoxReuse {
    @Unique
    private static final boolean atomplus$MUTABLE = !AtomPlusMixinPlugin.isDisabled("dev.atomvyn.atomplus.mixin.client.perf.AABBAccessor");
    @Unique
    private static final AABB atomplus$cullBox = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);

    @WrapOperation(method = "shouldRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;inflate(D)Lnet/minecraft/world/phys/AABB;"))
    private AABB atomplus$inline$reuseCullBox(AABB base, double amount, Operation<AABB> original) {
        if (!atomplus$MUTABLE || !RenderSystem.isOnRenderThread()) {
            return original.call(base, amount);
        }
        double minX = base.minX - amount;
        double minY = base.minY - amount;
        double minZ = base.minZ - amount;
        double maxX = base.maxX + amount;
        double maxY = base.maxY + amount;
        double maxZ = base.maxZ + amount;
        AABBAccessor box = (AABBAccessor) atomplus$cullBox;
        box.atomplus$setMinX(Math.min(minX, maxX));
        box.atomplus$setMinY(Math.min(minY, maxY));
        box.atomplus$setMinZ(Math.min(minZ, maxZ));
        box.atomplus$setMaxX(Math.max(minX, maxX));
        box.atomplus$setMaxY(Math.max(minY, maxY));
        box.atomplus$setMaxZ(Math.max(minZ, maxZ));
        return atomplus$cullBox;
    }
}
//?}
