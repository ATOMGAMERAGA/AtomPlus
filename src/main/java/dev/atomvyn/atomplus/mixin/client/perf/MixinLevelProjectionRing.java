package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.8 {
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.MappableRingBuffer;
//? if >= 26.1 {
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
//?} else {
/*import net.minecraft.client.renderer.PerspectiveProjectionMatrixBuffer;
*///?}
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;
import dev.atomvyn.atomplus.client.perf.LevelProjectionRing;
import dev.atomvyn.atomplus.client.perf.UniformRing;
import org.spongepowered.asm.mixin.Mixin;
//? if >= 26.1
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if >= 26.1 {
@Mixin(value = ProjectionMatrixBuffer.class, priority = 1100)
//?} else {
/*@Mixin(value = PerspectiveProjectionMatrixBuffer.class, priority = 1100)
*///?}
public abstract class MixinLevelProjectionRing implements LevelProjectionRing {
    //? if >= 26.1 {
    @Shadow
    private Projection lastUploadedProjection;

    @Shadow
    private long projectionMatrixVersion;
    //?}

    @Unique
    private boolean atomplus$level;

    @Unique
    private MappableRingBuffer atomplus$ring;

    @Override
    public void atomplus$useRing() {
        this.atomplus$level = true;
    }

    //? if >= 26.1 {
    @Inject(method = "writeBuffer", at = @At("HEAD"), cancellable = true)
    //?} else {
    /*@Inject(method = "getBuffer(Lorg/joml/Matrix4f;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;", at = @At("HEAD"), cancellable = true)
    *///?}
    private void atomplus$writeRing(Matrix4f projectionMatrix, CallbackInfoReturnable<GpuBufferSlice> cir) {
        if (!this.atomplus$level) {
            return;
        }
        //? if >= 26.1 {
        this.lastUploadedProjection = null;
        this.projectionMatrixVersion = -1L;
        //?}
        if (this.atomplus$ring == null) {
            this.atomplus$ring = new MappableRingBuffer(() -> "Level Projection UBO", GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE, RenderSystem.PROJECTION_MATRIX_UBO_SIZE);
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            GpuBuffer written = UniformRing.write(this.atomplus$ring, Std140Builder.onStack(stack, RenderSystem.PROJECTION_MATRIX_UBO_SIZE).putMat4f(projectionMatrix).get());
            if (written != null) {
                cir.setReturnValue(written.slice());
            }
        }
    }

    @Inject(method = "close", at = @At("RETURN"))
    private void atomplus$closeRing(CallbackInfo ci) {
        if (this.atomplus$ring != null) {
            this.atomplus$ring.close();
            this.atomplus$ring = null;
        }
    }
}
//?}
