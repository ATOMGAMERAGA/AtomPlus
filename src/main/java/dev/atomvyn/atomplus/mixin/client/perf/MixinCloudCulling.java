package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.CloudCulling;
import dev.atomvyn.atomplus.client.perf.IrisShaders;
import net.minecraft.client.renderer.CloudRenderer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.ByteBuffer;

/** Uploads only the cloud faces in view, and refills the buffer when the camera turns past what it holds. */
@Mixin(CloudRenderer.class)
public abstract class MixinCloudCulling {
    //? if >= 26.3 {
    @Unique
    private static final String ATOMPLUS$PREPARE = "prepare(ILnet/minecraft/client/CloudStatus;FILnet/minecraft/world/phys/Vec3;JF)V";
    //?} else {
    /*@Unique
    private static final String ATOMPLUS$PREPARE = "render(ILnet/minecraft/client/CloudStatus;FILnet/minecraft/world/phys/Vec3;JF)V";
    *///?}

    @Unique
    private final CloudCulling atomplus$culling = new CloudCulling();
    @Unique
    private boolean atomplus$culled, atomplus$meshStale = true;
    @Unique
    private int atomplus$cellX, atomplus$cellZ, atomplus$radius;
    @Unique
    private boolean atomplus$fancy;
    @Unique
    private Object atomplus$cameraPos;

    @ModifyExpressionValue(method = ATOMPLUS$PREPARE,
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/CloudRenderer;needsRebuild:Z", opcode = Opcodes.GETFIELD))
    private boolean atomplus$refillForView(boolean needsRebuild, @Local(ordinal = 2) float bottomY, @Local(ordinal = 5) float xInCell, @Local(ordinal = 6) float zInCell) {
        this.atomplus$meshStale |= needsRebuild;
        if (!AtomPlusToggles.cloudCulling || IrisShaders.packInUse()) {
            return needsRebuild || this.atomplus$culled;
        }
        this.atomplus$culling.view(CloudCulling.projection, RenderSystem.getModelViewMatrixCopy(), -xInCell, bottomY, -zInCell);
        return needsRebuild || !this.atomplus$culled || this.atomplus$culling.missesVisible();
    }

    @WrapOperation(method = ATOMPLUS$PREPARE,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/CloudRenderer;buildMesh(Lnet/minecraft/client/renderer/CloudRenderer$RelativeCameraPos;Ljava/nio/ByteBuffer;IIZI)V"))
    private void atomplus$writeVisible(CloudRenderer self, @Coerce Object cameraPos, ByteBuffer target, int cellX, int cellZ, boolean fancy, int radius, Operation<Void> original) {
        this.atomplus$culled = AtomPlusToggles.cloudCulling && !IrisShaders.packInUse();
        if (!this.atomplus$culled) {
            this.atomplus$meshStale = true;
            original.call(self, cameraPos, target, cellX, cellZ, fancy, radius);
            return;
        }
        if (this.atomplus$meshStale || cellX != this.atomplus$cellX || cellZ != this.atomplus$cellZ || radius != this.atomplus$radius
                || fancy != this.atomplus$fancy || cameraPos != this.atomplus$cameraPos) {
            ByteBuffer faces = this.atomplus$culling.scratch(target.remaining());
            original.call(self, cameraPos, faces, cellX, cellZ, fancy, radius);
            this.atomplus$culling.accept(faces);
            this.atomplus$meshStale = false;
            this.atomplus$cellX = cellX;
            this.atomplus$cellZ = cellZ;
            this.atomplus$radius = radius;
            this.atomplus$fancy = fancy;
            this.atomplus$cameraPos = cameraPos;
        }
        this.atomplus$culling.write(target);
    }

    @Inject(method = "close", at = @At("RETURN"))
    private void atomplus$freeFaces(CallbackInfo ci) {
        this.atomplus$culling.close();
        this.atomplus$meshStale = true;
    }
}
//?}
