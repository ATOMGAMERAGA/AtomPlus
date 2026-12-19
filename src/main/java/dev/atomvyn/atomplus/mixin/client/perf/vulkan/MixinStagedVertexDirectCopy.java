package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.CompactVectorArray;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.backend.opengl.GlBuffer;
import com.mojang.renderpearl.backend.vulkan.VulkanGpuBuffer;
import net.minecraft.client.renderer.StagedVertexBuffer;
import org.lwjgl.system.MemoryUtil;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.GlSubData;
import dev.atomvyn.atomplus.client.perf.VertexCopy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

@Mixin(StagedVertexBuffer.class)
public abstract class MixinStagedVertexDirectCopy implements VertexCopy.Owner {
    @Unique
    private final VertexCopy atomplus$vertexCopy = new VertexCopy();

    @Unique
    private final List<StagedVertexBuffer.Draw> atomplus$copiedDraws = new ArrayList<>();

    @Unique
    private static final int ATOMPLUS$SUBDATA_MAX_BYTES = 16 * 1024;

    @Unique
    private GpuBufferSlice.MappedView atomplus$vertexView;

    @Unique
    private ByteBuffer atomplus$subDataStaging;

    @Shadow
    private static CompactVectorArray decodeSortingPoints(StagedVertexBuffer.Draw draw) {
        throw new AssertionError();
    }

    @WrapMethod(method = "uploadDrawsToBuffers")
    private void atomplus$writeDirectly(GpuDevice device, List<StagedVertexBuffer.Draw> draws, GpuBuffer vertexGpuBuffer, GpuBuffer indexGpuBuffer, int vertexBufferSize, int indexBufferSize, Operation<Void> original) {
        if (!atomplus$isWritable(vertexGpuBuffer)
            || (indexGpuBuffer != null && !atomplus$isWritable(indexGpuBuffer))) {
            original.call(device, draws, vertexGpuBuffer, indexGpuBuffer, vertexBufferSize, indexBufferSize);
            return;
        }
        if (AtomPlusToggles.backgroundVertexCopy && VertexCopy.isLevelPrepare() && vertexGpuBuffer instanceof VulkanGpuBuffer.Direct) {
            this.atomplus$queueCopies(draws, vertexGpuBuffer, indexGpuBuffer, vertexBufferSize, indexBufferSize);
            return;
        }
        if (Math.max(vertexBufferSize, indexBufferSize) <= ATOMPLUS$SUBDATA_MAX_BYTES
            && GlSubData.applies(vertexGpuBuffer) && (indexGpuBuffer == null || GlSubData.applies(indexGpuBuffer))) {
            this.atomplus$uploadWithSubData(draws, vertexGpuBuffer, indexGpuBuffer, vertexBufferSize, indexBufferSize);
            return;
        }
        try (GpuBufferSlice.MappedView view = vertexGpuBuffer.slice(0L, vertexBufferSize).map(false, true)) {
            atomplus$writeVertices(draws, view.data());
        }
        try (GpuBufferSlice.MappedView view = indexGpuBuffer == null ? null : indexGpuBuffer.slice(0L, indexBufferSize).map(false, true)) {
            atomplus$writeIndices(draws, view == null ? null : view.data());
        }
    }

    @Unique
    private void atomplus$uploadWithSubData(List<StagedVertexBuffer.Draw> draws, GpuBuffer vertexGpuBuffer, GpuBuffer indexGpuBuffer, int vertexBufferSize, int indexBufferSize) {
        ByteBuffer staging = this.atomplus$subDataStaging;
        if (staging == null) {
            staging = this.atomplus$subDataStaging = MemoryUtil.memAlloc(ATOMPLUS$SUBDATA_MAX_BYTES);
        }
        staging.clear().limit(vertexBufferSize);
        atomplus$writeVertices(draws, staging);
        GlSubData.write(vertexGpuBuffer, 0L, staging.position(0));
        if (indexGpuBuffer == null) {
            atomplus$writeIndices(draws, null);
            return;
        }
        staging.clear().limit(indexBufferSize);
        atomplus$writeIndices(draws, staging);
        GlSubData.write(indexGpuBuffer, 0L, staging.position(0));
    }

    @Unique
    private static void atomplus$writeVertices(List<StagedVertexBuffer.Draw> draws, ByteBuffer buffer) {
        for (StagedVertexBuffer.Draw draw : draws) {
            if (!draw.isEmpty()) {
                MixinStagedDrawAccessor accessor = (MixinStagedDrawAccessor) draw;
                buffer.position(accessor.atomplus$vertexOffset());
                for (ByteBufferBuilder.Result slice : accessor.atomplus$vertexBufferSlices()) {
                    buffer.put(slice.byteBuffer());
                }
            }
        }
    }

    @Unique
    private static void atomplus$writeIndices(List<StagedVertexBuffer.Draw> draws, ByteBuffer buffer) {
        for (StagedVertexBuffer.Draw draw : draws) {
            if (!draw.isEmpty()) {
                MixinStagedDrawAccessor accessor = (MixinStagedDrawAccessor) draw;
                VertexSorting sorting = accessor.atomplus$quadSorting();
                if (buffer != null && sorting != null) {
                    MeshData.SortState sortState = new MeshData.SortState(decodeSortingPoints(draw), accessor.atomplus$indexType());
                    buffer.position(accessor.atomplus$indexOffset());
                    sortState.writeSortedIndexBuffer(buffer, sorting);
                }
                accessor.atomplus$freeVertexData();
            }
        }
    }

    @Unique
    private void atomplus$queueCopies(List<StagedVertexBuffer.Draw> draws, GpuBuffer vertexGpuBuffer, GpuBuffer indexGpuBuffer, int vertexBufferSize, int indexBufferSize) {
        if (this.atomplus$vertexView != null)
            throw new IllegalStateException("The previous vertex upload has not finished");

        VertexCopy.track(this);
        this.atomplus$vertexView = vertexGpuBuffer.slice(0L, vertexBufferSize).map(false, true);

        try {
            ByteBuffer vertices = this.atomplus$vertexView.data();

            this.atomplus$vertexCopy.begin();

            for (StagedVertexBuffer.Draw draw : draws) {
                if (draw.isEmpty())
                    continue;

                MixinStagedDrawAccessor accessor = (MixinStagedDrawAccessor) draw;

                this.atomplus$copiedDraws.add(draw);
                vertices.position(accessor.atomplus$vertexOffset());

                for (ByteBufferBuilder.Result slice : accessor.atomplus$vertexBufferSlices())
                    this.atomplus$queueCopy(slice, vertices);
            }

            this.atomplus$vertexCopy.seal();

            if (indexGpuBuffer == null)
                return;

            try (GpuBufferSlice.MappedView view = indexGpuBuffer.slice(0L, indexBufferSize).map(false, true)) {
                ByteBuffer buffer = view.data();

                for (StagedVertexBuffer.Draw draw : draws) {
                    MixinStagedDrawAccessor accessor = (MixinStagedDrawAccessor) draw;

                    if (draw.isEmpty() || accessor.atomplus$quadSorting() == null)
                        continue;

                    MeshData.SortState sortState = new MeshData.SortState(decodeSortingPoints(draw), accessor.atomplus$indexType());

                    buffer.position(accessor.atomplus$indexOffset());
                    sortState.writeSortedIndexBuffer(buffer, accessor.atomplus$quadSorting());
                }
            }
        } catch (Throwable thrown) {
            try {
                this.atomplus$finishVertexCopy();
            } catch (Throwable suppressed) {
                thrown.addSuppressed(suppressed);
            }

            throw thrown;
        }
    }

    @Unique
    private void atomplus$queueCopy(ByteBufferBuilder.Result slice, ByteBuffer buffer) {
        int size = slice.size();
        int start = buffer.position();

        if (size > buffer.remaining())
            throw new BufferOverflowException();

        this.atomplus$vertexCopy.add(MemoryUtil.memAddress(slice.byteBuffer()), MemoryUtil.memAddress(buffer), size);
        buffer.position(start + size);
    }

    @ModifyVariable(method = "getVertexBuilder", at = @At("HEAD"), argsOnly = true)
    private StagedVertexBuffer.Draw atomplus$finishBeforeReuse(StagedVertexBuffer.Draw draw) {
        this.atomplus$finishVertexCopy();

        return draw;
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void atomplus$finishBeforeClose(CallbackInfo ci) {
        this.atomplus$finishVertexCopy();
        if (this.atomplus$subDataStaging != null) {
            MemoryUtil.memFree(this.atomplus$subDataStaging);
            this.atomplus$subDataStaging = null;
        }
    }

    @Override
    public void atomplus$finishVertexCopy() {
        if (this.atomplus$vertexView == null)
            return;

        try {
            this.atomplus$vertexCopy.finish();
        } finally {
            GpuBufferSlice.MappedView view = this.atomplus$vertexView;

            this.atomplus$vertexView = null;
            VertexCopy.untrack(this);

            try {
                view.close();
            } finally {
                for (StagedVertexBuffer.Draw draw : this.atomplus$copiedDraws)
                    ((MixinStagedDrawAccessor) draw).atomplus$freeVertexData();

                this.atomplus$copiedDraws.clear();
            }
        }
    }

    @Unique
    private static boolean atomplus$isWritable(GpuBuffer buffer) {
        return (buffer instanceof VulkanGpuBuffer.Direct || buffer instanceof GlBuffer.Direct) && (buffer.usage() & GpuBuffer.USAGE_MAP_WRITE) != 0;
    }
}
//?}
