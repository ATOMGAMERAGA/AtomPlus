package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 26.2 {
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.caffeinemc.mods.sodium.client.gpu.device.batch.MultiDrawBatch;
import net.caffeinemc.mods.sodium.client.gpu.device.context.DrawContext;
import org.lwjgl.system.MemoryUtil;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.SodiumGlIndirect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static dev.atomvyn.atomplus.client.perf.SodiumGlIndirect.COMMAND_SIZE;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.gpu.device.batch.GLDrawBatch", remap = false)
public abstract class MixinGlIndirectTerrainBatch implements SodiumGlIndirect.Batch {
    @Unique
    private long atomplus$commands;

    @Unique
    private GpuBufferSlice atomplus$prepared;

    @Unique
    private long atomplus$preparedGeneration;

    @Override
    public long atomplus$commands() {
        return atomplus$commands;
    }

    @Override
    public int atomplus$commandBytes() {
        return ((MultiDrawBatch) (Object) this).size * COMMAND_SIZE;
    }

    @Override
    public void atomplus$prepared(GpuBufferSlice commands, long generation) {
        atomplus$prepared = commands;
        atomplus$preparedGeneration = generation;
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void atomplus$allocCommands(int capacity, CallbackInfo ci) {
        if (!SodiumGlIndirect.supported()) {
            return;
        }

        long bytes = (long) capacity * COMMAND_SIZE;
        long commands = MemoryUtil.nmemAlignedAlloc(32, bytes);
        MemoryUtil.memSet(commands, 0, bytes);
        for (int i = 0; i < capacity; i++) {
            MemoryUtil.memPutInt(commands + (long) i * COMMAND_SIZE + 4, 1);
        }

        atomplus$commands = commands;
    }

    @Inject(method = "put", at = @At("TAIL"))
    private void atomplus$putCommand(int size, int elementCount, int baseVertex, long elementOffset, CallbackInfo ci) {
        long commands = atomplus$commands;
        if (commands == 0) {
            return;
        }

        long command = commands + (long) size * COMMAND_SIZE;
        MemoryUtil.memPutInt(command, elementCount);
        MemoryUtil.memPutInt(command + 8, (int) elementOffset);
        MemoryUtil.memPutInt(command + 12, baseVertex);
    }

    @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
    private void atomplus$drawIndirect(DrawContext context, CallbackInfo ci) {
        SodiumGlIndirect.batchDrawing = true;
        GpuBufferSlice prepared = atomplus$prepared;
        atomplus$prepared = null;
        long commands = atomplus$commands;
        if (commands == 0 || SodiumGlIndirect.irisTessellation || !AtomPlusToggles.glIndirectTerrain) {
            return;
        }

        int count = ((MultiDrawBatch) (Object) this).size;
        boolean usable = prepared != null && atomplus$preparedGeneration == SodiumGlIndirect.generation()
                && prepared.length() == (long) count * COMMAND_SIZE && !prepared.buffer().isClosed();
        SodiumGlIndirect.countDraw(usable);
        if (!usable) {
            prepared = SodiumGlIndirect.upload(commands, count * COMMAND_SIZE);
        }

        context.getPass().drawIndexedIndirect(prepared, count);
        ci.cancel();
    }

    @Inject(method = "delete", at = @At("TAIL"))
    private void atomplus$freeCommands(CallbackInfo ci) {
        if (atomplus$commands != 0) {
            MemoryUtil.nmemAlignedFree(atomplus$commands);
            atomplus$commands = 0;
        }
    }
}
//?}
