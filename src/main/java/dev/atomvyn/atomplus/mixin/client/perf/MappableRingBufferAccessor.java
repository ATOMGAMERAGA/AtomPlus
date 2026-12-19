package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import com.mojang.renderpearl.api.commands.GpuFence;
import net.minecraft.client.renderer.MappableRingBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MappableRingBuffer.class)
public interface MappableRingBufferAccessor {
    @Accessor("fences")
    GpuFence[] atomplus$fences();

    @Accessor("current")
    int atomplus$current();
}
//?}
