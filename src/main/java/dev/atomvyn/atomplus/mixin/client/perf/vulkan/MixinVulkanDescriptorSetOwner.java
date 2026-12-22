package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.4 {
import com.mojang.renderpearl.backend.vulkan.VulkanRenderPipeline;
import dev.atomvyn.atomplus.client.perf.DescriptorSetRecycler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VulkanRenderPipeline.class)
public abstract class MixinVulkanDescriptorSetOwner implements DescriptorSetRecycler.Owner {
    @Unique
    private final DescriptorSetRecycler.FreeSets atomplus$freeSets = new DescriptorSetRecycler.FreeSets();

    @Override
    public DescriptorSetRecycler.FreeSets atomplus$freeSets() {
        return this.atomplus$freeSets;
    }

    @Inject(method = "destroy", at = @At("HEAD"))
    private void atomplus$freeDescriptorSets(CallbackInfo ci) {
        this.atomplus$freeSets.close();
    }
}
//?}
