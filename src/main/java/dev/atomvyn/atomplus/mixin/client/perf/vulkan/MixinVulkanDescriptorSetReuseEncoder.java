package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.4 {
import com.mojang.renderpearl.backend.vulkan.VulkanCommandEncoder;
import dev.atomvyn.atomplus.client.perf.DescriptorSetCache;
import dev.atomvyn.atomplus.client.perf.VulkanDescriptorWrites;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VulkanCommandEncoder.class)
public abstract class MixinVulkanDescriptorSetReuseEncoder implements VulkanDescriptorWrites.SetCacheHolder {
    @Unique
    private final DescriptorSetCache atomplus$descriptorSets = new DescriptorSetCache();

    @Shadow
    abstract long allocateDescriptorSet(long setLayout);

    // the pools behind this submit's sets are reset once it completes
    @Inject(method = "submit", at = @At("HEAD"))
    private void atomplus$forgetDescriptorSets(CallbackInfo ci) {
        this.atomplus$descriptorSets.clear();
    }

    @Override
    public DescriptorSetCache atomplus$descriptorSets() {
        return this.atomplus$descriptorSets;
    }

    @Override
    public long atomplus$allocateDescriptorSet(long setLayout) {
        return this.allocateDescriptorSet(setLayout);
    }
}
//?}
