package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 {
//? if >= 26.3 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.renderpearl.backend.api.BackendRenderPipeline;
//?}
//? if >= 26.4
//import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import org.lwjgl.vulkan.VkDevice;
import dev.atomvyn.atomplus.client.perf.VulkanPipelineCache;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VulkanDevice.class)
public abstract class MixinVulkanPipelineCache implements VulkanPipelineCache.Holder {
    @Shadow
    @Final
    private VkDevice vkDevice;

    @Unique
    private final VulkanPipelineCache atomplus$pipelineCache = new VulkanPipelineCache();

    @Override
    public VulkanPipelineCache atomplus$pipelineCache() {
        return this.atomplus$pipelineCache;
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void atomplus$createPipelineCache(CallbackInfo ci) {
        this.atomplus$pipelineCache.create(this.vkDevice);
    }

    //? if >= 26.3 {
    @WrapMethod(method = "compilePipeline")
    private BackendRenderPipeline.Pending atomplus$compileWhileOpen(/*? if >= 26.4 {*//*CompiledRenderPipeline*//*?} else {*/BackendRenderPipeline/*?}*/.CreateInfo createInfo, Operation<BackendRenderPipeline.Pending> original) {
        return this.atomplus$pipelineCache.compile(() -> original.call(createInfo));
    }
    //?}

    //? if >= 26.4 {
    /*// RenderSystem closes the device before the pipeline builder now, so in-flight compiles are drained here
    @Inject(method = "close", at = @At("HEAD"))
    private void atomplus$stopCompiles(CallbackInfo ci) {
        this.atomplus$pipelineCache.closeDevice();
    }
    *///?}

    @Inject(method = "close", at = @At(value = "INVOKE", target = "Lorg/lwjgl/vulkan/VK12;vkDestroyDevice(Lorg/lwjgl/vulkan/VkDevice;Lorg/lwjgl/vulkan/VkAllocationCallbacks;)V"))
    private void atomplus$destroyPipelineCache(CallbackInfo ci) {
        this.atomplus$pipelineCache.destroy(this.vkDevice);
    }
}
//?}
