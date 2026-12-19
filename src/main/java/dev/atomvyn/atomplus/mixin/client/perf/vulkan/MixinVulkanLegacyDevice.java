package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.4 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.init.FeatureSet;
import dev.atomvyn.atomplus.client.perf.VulkanSync;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VulkanDevice.class)
public abstract class MixinVulkanLegacyDevice {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void atomplus$detectSync2(CallbackInfo ci, @Local(argsOnly = true) FeatureSet enabledFeatures) {
        VulkanSync.sync2 = enabledFeatures.extensions().contains("VK_KHR_synchronization2");
        LogUtils.getLogger().info("Vulkan using {}", VulkanSync.sync2 ? "synchronization2" : "legacy barriers");
    }

    @ModifyExpressionValue(
        method = "<init>",
        at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/vulkan/D3D12GpuSurface;available(Lorg/lwjgl/vulkan/VkPhysicalDevice;Lcom/mojang/renderpearl/backend/vulkan/init/FeatureSet;)Z")
    )
    private boolean atomplus$dxgiNeedsSync2(boolean available, @Local(argsOnly = true) FeatureSet enabledFeatures) {
        return available && enabledFeatures.extensions().contains("VK_KHR_synchronization2");
    }
}
*///?} else if >= 26.2 {
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
//? if >= 26.3
import com.mojang.renderpearl.backend.vulkan.init.FeatureSet;
import dev.atomvyn.atomplus.client.perf.VulkanLegacyRendering;
import dev.atomvyn.atomplus.client.perf.VulkanSync;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(VulkanDevice.class)
public abstract class MixinVulkanLegacyDevice implements VulkanLegacyRendering.Device {
    @Unique
    private boolean atomplus$dynamicRendering;

    @Unique
    private boolean atomplus$pushDescriptors;

    @Unique
    private final VulkanLegacyRendering.RenderPassCache atomplus$renderPassCache = new VulkanLegacyRendering.RenderPassCache((VulkanDevice) (Object) this);

    @Override
    public boolean atomplus$dynamicRendering() {
        return this.atomplus$dynamicRendering;
    }

    @Override
    public boolean atomplus$pushDescriptors() {
        return this.atomplus$pushDescriptors;
    }

    @Override
    public VulkanLegacyRendering.RenderPassCache atomplus$renderPassCache() {
        return this.atomplus$renderPassCache;
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    //? if >= 26.3 {
    private void atomplus$detectExtensions(CallbackInfo ci, @Local(argsOnly = true) FeatureSet enabledFeatures) {
        Set<String> extensions = enabledFeatures.extensions();
    //?} else {
    /*private void atomplus$detectExtensions(CallbackInfo ci, @Local(argsOnly = true) Set<String> extensions) {
    *///?}
        this.atomplus$dynamicRendering = extensions.contains("VK_KHR_dynamic_rendering");
        this.atomplus$pushDescriptors = extensions.contains("VK_KHR_push_descriptor");
        VulkanSync.sync2 = extensions.contains("VK_KHR_synchronization2");
        LogUtils.getLogger().info(
            "Vulkan using {}, {} and {}",
            this.atomplus$dynamicRendering ? "dynamic rendering" : "render passes",
            this.atomplus$pushDescriptors ? "push descriptors" : "descriptor sets",
            VulkanSync.sync2 ? "synchronization2" : "legacy barriers"
        );
    }

    // After the encoder has waited for the GPU, unlike 26.4-snapshot-1 which destroys them first
    @Inject(method = "close", at = @At(value = "INVOKE", target = "Lorg/lwjgl/util/vma/Vma;vmaDestroyAllocator(J)V"))
    private void atomplus$destroyRenderPasses(CallbackInfo ci) {
        this.atomplus$renderPassCache.destroy();
    }
}
//?}
