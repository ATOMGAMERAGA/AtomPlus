package dev.atomvyn.atomplus.mixin.client.perf.sodium.vulkan;

import com.mojang.renderpearl.api.commands.GpuFence;
import com.mojang.blaze3d.systems.RenderSystem;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.minecraft.client.Minecraft;
//? if < 26.1
/*import dev.atomvyn.atomplus.client.perf.GpuWaitMeter;*/
import dev.atomvyn.atomplus.vulkan.VulkanActive;
import dev.atomvyn.atomplus.vulkan.VulkanDevice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;

@Mixin(value = Minecraft.class, priority = 1500)
public class MixinVulkanRenderAhead {

    @Unique
    private final ArrayDeque<GpuFence> atomplus$fences = new ArrayDeque<>();

    @Inject(method = "runTick", at = @At("HEAD"))
    private void atomplus$waitForGpu(boolean tick, CallbackInfo ci) {
        if (!VulkanActive.active)
            return;

        //? if < 26.1
        /*GpuWaitMeter.beginWait();*/
        int limit = Math.max(1, SodiumClientMod.options().advanced.cpuRenderAheadLimit);

        while (this.atomplus$fences.size() > limit) {
            try (GpuFence fence = this.atomplus$fences.removeFirst()) {
                fence.awaitCompletion(Long.MAX_VALUE);
            }
        }
        //? if < 26.1 {
        /*if (!((Minecraft) (Object) this).options.enableVsync().get())
            GpuWaitMeter.endWait();
        *///?}
    }

    @Unique
    private long atomplus$fencedSubmit;

    @Inject(method = "runTick", at = @At("RETURN"))
    private void atomplus$fenceFrame(boolean tick, CallbackInfo ci) {
        if (!VulkanActive.active)
            return;

        long submit = VulkanDevice.active.createCommandEncoder().currentSubmitIndex();
        if (submit == this.atomplus$fencedSubmit)
            return;

        this.atomplus$fencedSubmit = submit;
        this.atomplus$fences.addLast(RenderSystem.getDevice().createCommandEncoder().createFence());
    }
}
