package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 1.21.8 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
//? if < 26.2
/*import com.mojang.renderpearl.api.commands.CommandEncoder;*/
import com.mojang.renderpearl.backend.opengl.GlBuffer;
//? if >= 26.2 {
import com.mojang.renderpearl.backend.vulkan.VulkanGpuBuffer;
//?} else {
/*import dev.atomvyn.atomplus.vulkan.VulkanGpuBuffer;
*///?}
//? if >= 26.3 {
import net.minecraft.client.renderer.DynamicGpuDataStorageMapped;
//?} else {
/*import net.minecraft.client.renderer.DynamicUniformStorage;
*///?}
import net.minecraft.client.renderer.MappableRingBuffer;
import dev.atomvyn.atomplus.client.perf.PersistentRingBuffer;
//? if < 26.2 {
/*import dev.atomvyn.atomplus.client.perf.PersistentUniformView;
import dev.atomvyn.atomplus.mixin.client.perf.GlBufferAccessor;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.nio.ByteBuffer;
//? if >= 26.2 {
import java.nio.ByteOrder;
import org.lwjgl.system.MemoryUtil;
import dev.atomvyn.atomplus.client.perf.GlSubData;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

//? if >= 26.3 {
@Mixin(DynamicGpuDataStorageMapped.class)
//?} else {
/*@Mixin(DynamicUniformStorage.class)
*///?}
public abstract class MixinDynamicGpuDataPersistentWrite {
    @Unique
    //? if >= 26.3 {
    private static final String ATOMPLUS$WRITE_DATA = "writeData(Lnet/minecraft/client/renderer/DynamicGpuDataStorage$DynamicGpuData;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;";
    //?} else {
    /*private static final String ATOMPLUS$WRITE_DATA = "writeUniform";
    *///?}

    //? if >= 26.3 {
    @Unique
    private static final String ATOMPLUS$WRITE_DATA_ARRAY = "writeData([Lnet/minecraft/client/renderer/DynamicGpuDataStorage$DynamicGpuData;)[Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;";
    @Unique
    private static final String ATOMPLUS$WRITE_DATA_BATCHED = "writeDataBatched";
    @Unique
    private static final String ATOMPLUS$WRITE_DATA_BATCHED_MULTIPLE = "writeDataBatchedMultiple";
    //?} else {
    /*@Unique
    private static final String ATOMPLUS$WRITE_DATA_ARRAY = "writeUniforms";
    *///?}

    @Shadow
    private MappableRingBuffer ringBuffer;

    //? if >= 26.2 {
    @Unique
    private static final Runnable ATOMPLUS$KEEP_MAPPED = () -> {
    };

    @Unique
    private ByteBuffer atomplus$staging;

    @Unique
    private GpuBufferSlice atomplus$stagedSlice;

    @Unique
    private ByteBuffer atomplus$stagedBlock;

    @Unique
    private final Runnable atomplus$uploadStaged = () -> GlSubData.write(this.atomplus$stagedSlice.buffer(), this.atomplus$stagedSlice.offset(), this.atomplus$stagedBlock.clear());
    //?} else {
    /*@Unique
    private final PersistentUniformView atomplus$view = new PersistentUniformView();
    *///?}

    @Unique
    private GpuBufferSlice atomplus$lastSlice;

    @WrapOperation(
        method = ATOMPLUS$WRITE_DATA,
        at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/buffers/GpuBuffer;slice(JJ)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;")
    )
    private GpuBufferSlice atomplus$reuseSlice(GpuBuffer buffer, long offset, long length, Operation<GpuBufferSlice> original) {
        GpuBufferSlice last = this.atomplus$lastSlice;
        if (last != null && last.buffer() == buffer && last.offset() == offset && last.length() == length) {
            return last;
        }
        return this.atomplus$lastSlice = original.call(buffer, offset, length);
    }

    //? if >= 26.2 {
    @WrapOperation(
        //? if >= 26.3 {
        method = {ATOMPLUS$WRITE_DATA, ATOMPLUS$WRITE_DATA_ARRAY, ATOMPLUS$WRITE_DATA_BATCHED, ATOMPLUS$WRITE_DATA_BATCHED_MULTIPLE},
        //?} else {
        /*method = {ATOMPLUS$WRITE_DATA, ATOMPLUS$WRITE_DATA_ARRAY},
        *///?}
        at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;map(ZZ)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice$MappedView;")
    )
    private GpuBufferSlice.MappedView atomplus$inline$writeThroughPersistentView(GpuBufferSlice slice, boolean read, boolean write, Operation<GpuBufferSlice.MappedView> original) {
        if ((slice.buffer() instanceof VulkanGpuBuffer.Direct || slice.buffer() instanceof GlBuffer.Direct) && !slice.buffer().isClosed()) {
            ByteBuffer data = PersistentRingBuffer.persistentData(this.ringBuffer, slice.buffer());
            if (data != null) {
                ByteBuffer block = data.slice((int) slice.offset(), (int) slice.length()).order(ByteOrder.nativeOrder());
                return new GpuBufferSlice.MappedView(slice, block, ATOMPLUS$KEEP_MAPPED);
            }
            if (GlSubData.applies(slice.buffer())) {
                return this.atomplus$stagedView(slice);
            }
        }
        return original.call(slice, read, write);
    }

    @Unique
    private GpuBufferSlice.MappedView atomplus$stagedView(GpuBufferSlice slice) {
        int length = (int) slice.length();
        ByteBuffer staging = this.atomplus$staging;
        if (staging == null || staging.capacity() < length) {
            if (staging != null) {
                MemoryUtil.memFree(staging);
            }
            staging = this.atomplus$staging = MemoryUtil.memAlloc(Math.max(length, 256));
        }
        this.atomplus$stagedSlice = slice;
        ByteBuffer block = staging.slice(0, length).order(ByteOrder.nativeOrder());
        this.atomplus$stagedBlock = block;
        return new GpuBufferSlice.MappedView(slice, block, this.atomplus$uploadStaged);
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void atomplus$freeStaging(CallbackInfo ci) {
        if (this.atomplus$staging != null) {
            MemoryUtil.memFree(this.atomplus$staging);
            this.atomplus$staging = null;
        }
    }
    //?} else {
    /*@WrapOperation(
        method = {ATOMPLUS$WRITE_DATA, ATOMPLUS$WRITE_DATA_ARRAY},
        at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;mapBuffer(Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;ZZ)Lcom/mojang/renderpearl/api/buffers/GpuBuffer$MappedView;")
    )
    private GpuBuffer.MappedView atomplus$inline$writeThroughPersistentView(CommandEncoder encoder, GpuBufferSlice slice, boolean read, boolean write, Operation<GpuBuffer.MappedView> original) {
        if (slice.buffer() instanceof VulkanGpuBuffer.Direct buffer && !buffer.isClosed()) {
            ByteBuffer data = PersistentRingBuffer.persistentData(this.ringBuffer, buffer);
            if (data != null) {
                return this.atomplus$view.over(buffer, data, slice);
            }
        }
        if (slice.buffer() instanceof GlBuffer buffer && !buffer.isClosed() && (buffer.usage() & GpuBuffer.USAGE_MAP_WRITE) != 0) {
            ByteBuffer data = ((GlBufferAccessor) buffer).atomplus$persistentBuffer();
            if (data != null) {
                return this.atomplus$view.over(buffer, data, slice);
            }
        }
        return original.call(encoder, slice, read, write);
    }
    *///?}
}
//?}
