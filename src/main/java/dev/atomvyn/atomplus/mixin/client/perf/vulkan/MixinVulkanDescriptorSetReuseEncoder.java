package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.4 {
import com.mojang.renderpearl.backend.vulkan.Destroyable;
import com.mojang.renderpearl.backend.vulkan.VulkanCommandEncoder;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanRenderPipeline;
import dev.atomvyn.atomplus.client.perf.DescriptorSetCache;
import dev.atomvyn.atomplus.client.perf.DescriptorSetRecycler;
import dev.atomvyn.atomplus.client.perf.VulkanDescriptorWrites;
import org.spongepowered.asm.mixin.Final;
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

    @Unique
    private DescriptorSetRecycler atomplus$recycler;

    @Shadow
    @Final
    private VulkanDevice device;

    @Shadow
    public abstract void queueForDestroy(Destroyable destroyable);

    // this submit's sets are written again once it completes
    @Inject(method = "submit", at = @At("HEAD"))
    private void atomplus$forgetDescriptorSets(CallbackInfo ci) {
        this.atomplus$descriptorSets.clear();
        if (this.atomplus$recycler != null) {
            Destroyable used = this.atomplus$recycler.endSubmit();
            if (used != null) {
                this.queueForDestroy(used);
            }
        }
    }

    @Inject(method = "destroy", at = @At("TAIL"))
    private void atomplus$destroyDescriptorPools(CallbackInfo ci) {
        if (this.atomplus$recycler != null) {
            this.atomplus$recycler.destroy();
        }
    }

    @Override
    public DescriptorSetCache atomplus$descriptorSets() {
        return this.atomplus$descriptorSets;
    }

    @Override
    public long atomplus$allocateDescriptorSet(VulkanRenderPipeline pipeline) {
        if (this.atomplus$recycler == null) {
            this.atomplus$recycler = new DescriptorSetRecycler(this.device);
        }
        return this.atomplus$recycler.acquire(((DescriptorSetRecycler.Owner) (Object) pipeline).atomplus$freeSets(), pipeline.descriptorSetLayout());
    }
}
//?}
