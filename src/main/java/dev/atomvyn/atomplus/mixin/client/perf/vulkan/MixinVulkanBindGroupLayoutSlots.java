package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 && < 26.3 {
/*import com.mojang.blaze3d.vulkan.VulkanBindGroupLayout;
import dev.atomvyn.atomplus.client.perf.VulkanDynamicState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;

@Mixin(VulkanBindGroupLayout.class)
public abstract class MixinVulkanBindGroupLayoutSlots implements VulkanDynamicState.LayoutSlots {
    @Shadow
    public abstract List<VulkanBindGroupLayout.Entry> entries();

    @Unique
    private int[] atomplus$slots;

    @Override
    public int[] atomplus$slots() {
        int[] slots = this.atomplus$slots;
        if (slots == null) {
            slots = this.atomplus$slots = VulkanDynamicState.slots(this.entries());
        }
        return slots;
    }
}
*///?}
