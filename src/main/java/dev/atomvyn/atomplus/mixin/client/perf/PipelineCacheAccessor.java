package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.5 {
//? if >= 26.3
//import com.mojang.blaze3d.pipeline.PipelineCache;
import com.mojang.blaze3d.pipeline.CompiledRenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

//? if >= 26.4 {
/*@Mixin(PipelineCache.class)
public interface PipelineCacheAccessor {
    @Accessor("cache")
    Map<PipelineCache.Key, CompiledRenderPipeline> atomplus$cache();
}
*///?} else if >= 26.3 {
/*@Mixin(PipelineCache.class)
public interface PipelineCacheAccessor {
    @Accessor("cache")
    Map<RenderPipeline, CompiledRenderPipeline> atomplus$cache();
}
*///?} else {
@Mixin(targets = /*? if >= 26.2 {*/{"com.mojang.blaze3d.opengl.GlDevice", "com.mojang.blaze3d.vulkan.VulkanDevice"}/*?} else {*//*"com.mojang.blaze3d.opengl.GlDevice"*//*?}*/)
public interface PipelineCacheAccessor {
    @Accessor("pipelineCache")
    Map<RenderPipeline, ? extends CompiledRenderPipeline> atomplus$cache();
}
//?}
//?}
