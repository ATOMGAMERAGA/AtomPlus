package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 1.21.8 {
//? if >= 26.3 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.api.RenderPassBackend;
import com.mojang.renderpearl.backend.vulkan.VulkanRenderPass;
import com.mojang.renderpearl.frontend.FrontendRenderPass;
import com.mojang.renderpearl.frontend.FrontendRenderPipeline;
import com.mojang.renderpearl.util.TextureViewAndSampler;
import dev.atomvyn.atomplus.client.perf.IrisShaders;
import dev.atomvyn.atomplus.client.perf.PipelineUniforms;
import dev.atomvyn.atomplus.client.perf.TextureList;
import dev.atomvyn.atomplus.client.perf.VulkanPassPool;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashMap;
import java.util.function.BiConsumer;
//?} else if >= 26.2 {
/*import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.backend.vulkan.VulkanRenderPass;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Set;
*///?} else {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashMap;
import java.util.Set;
*///?}

//? if >= 26.3 {
@Mixin(FrontendRenderPass.class)
public abstract class MixinFrontendRenderPassUniforms implements TextureList.Binder {
    @Unique
    private static long atomplus$passes;

    @Shadow
    @Final
    private RenderPassBackend backend;

    @Shadow
    private FrontendRenderPipeline boundPipeline;

    @Shadow
    @Final
    protected HashMap<String, Object> uniforms;

    @Shadow
    private boolean constantsPushed;

    @Shadow
    private boolean isClosed;

    @Shadow
    private void setUniform(String name, Object value) {
    }

    @Unique
    private long atomplus$pass;

    @Unique
    private boolean atomplus$sameValue;

    @Unique
    private byte atomplus$backendKind;

    @Unique
    private boolean atomplus$settingPipeline;

    @Unique
    private CompiledRenderPipeline atomplus$requestedPipeline;

    @Unique
    private boolean atomplus$tracksBackend() {
        byte kind = this.atomplus$backendKind;
        if (kind == 0) {
            boolean tracked = this.backend instanceof VulkanRenderPass
                || "com.mojang.renderpearl.backend.opengl.GlRenderPass".equals(this.backend.getClass().getName()) && !IrisShaders.packInUse();
            kind = this.atomplus$backendKind = (byte) (tracked ? 1 : 2);
        }
        return kind == 1;
    }

    @Override
    public boolean atomplus$bindTexture(String name, TextureViewAndSampler binding) {
        if (!this.atomplus$tracksBackend()) {
            return false;
        }
        if (this.uniforms.get(name) != binding) {
            this.setUniform(name, (Object) binding);
        }
        return true;
    }

    @Unique
    private long atomplus$pass() {
        if (this.atomplus$pass == 0L) {
            this.atomplus$pass = ++atomplus$passes;
        }
        return this.atomplus$pass;
    }

    @WrapMethod(method = "setPipeline")
    private void atomplus$inline$skipRebind(CompiledRenderPipeline pipeline, Operation<Void> original) {
        boolean tracked = this.atomplus$tracksBackend();
        //? if >= 26.4 {
        /*// nextSubpass unbinds the pipeline, so the next subpass binds it again
        if (tracked && pipeline != null && pipeline == this.atomplus$requestedPipeline && pipeline == this.boundPipeline) {
        *///?} else
        if (tracked && pipeline != null && pipeline == this.atomplus$requestedPipeline) {
            this.constantsPushed = false;
            return;
        }
        this.atomplus$requestedPipeline = null;
        this.atomplus$settingPipeline = true;
        try {
            original.call(pipeline);
        } finally {
            this.atomplus$settingPipeline = false;
        }
        this.atomplus$requestedPipeline = pipeline;
        if (tracked && pipeline == this.boundPipeline) {
            ((PipelineUniforms) pipeline).atomplus$validatedPass(this.atomplus$pass());
        }
    }

    //? if < 26.4 {
    // ordinal 2 is the attachment loop bound; returning 0 skips re-validating a pipeline already checked in this pass
    @ModifyExpressionValue(method = "setPipeline", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 2))
    private int atomplus$skipValidatedAttachments(int attachments, CompiledRenderPipeline pipeline) {
        return this.atomplus$tracksBackend() && ((PipelineUniforms) pipeline).atomplus$validatedPass() == this.atomplus$pass() ? 0 : attachments;
    }
    //?}

    @WrapOperation(method = "setPipeline", at = @At(value = "INVOKE", target = "Ljava/util/HashMap;forEach(Ljava/util/function/BiConsumer;)V"))
    private void atomplus$applyPipelineUniforms(HashMap<String, Object> uniforms, BiConsumer<String, Object> action, Operation<Void> original,
                                                CompiledRenderPipeline pipeline) {
        if (!this.atomplus$tracksBackend()) {
            original.call(uniforms, action);
            return;
        }
        if (this.isClosed) {
            return;
        }
        PipelineUniforms layout = (PipelineUniforms) pipeline;
        String[] names = layout.atomplus$uniformNames();
        int[] slots = layout.atomplus$uniformSlots();
        for (int i = 0; i < names.length; i++) {
            Object value = uniforms.get(names[i]);
            if (value != null) {
                this.backend.setUniform(slots[i], value);
            }
        }
    }

    @WrapOperation(
        method = "setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Lcom/mojang/renderpearl/api/textures/GpuSampler;)V",
        at = @At(value = "NEW", target = "(Lcom/mojang/renderpearl/api/textures/GpuTextureView;Lcom/mojang/renderpearl/api/textures/GpuSampler;)Lcom/mojang/renderpearl/util/TextureViewAndSampler;")
    )
    private TextureViewAndSampler atomplus$reuseBoundTexture(GpuTextureView textureView, GpuSampler sampler, Operation<TextureViewAndSampler> original,
                                                             String name) {
        if (!this.atomplus$tracksBackend()) {
            return original.call(textureView, sampler);
        }
        if (this.uniforms.get(name) instanceof TextureViewAndSampler bound && bound.view() == textureView && bound.sampler() == sampler) {
            return bound;
        }
        Object shared = VulkanPassPool.binding(textureView, sampler);
        if (shared != null) {
            return (TextureViewAndSampler) shared;
        }
        TextureViewAndSampler created = original.call(textureView, sampler);
        VulkanPassPool.remember(created);
        return created;
    }

    @ModifyExpressionValue(
        method = "setUniform(Ljava/lang/String;Ljava/lang/Object;)V",
        at = @At(value = "INVOKE", target = "Ljava/util/HashMap;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")
    )
    private Object atomplus$compareWithPrevious(Object previous, @Local(argsOnly = true) Object value) {
        this.atomplus$sameValue = !this.atomplus$settingPipeline && value.equals(previous) && this.atomplus$tracksBackend();
        return previous;
    }

    @WrapWithCondition(
        method = "setUniform(Ljava/lang/String;Ljava/lang/Object;)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/api/RenderPassBackend;setUniform(ILjava/lang/Object;)V")
    )
    private boolean atomplus$storeChangedUniform(RenderPassBackend backend, int index, Object value) {
        boolean same = this.atomplus$sameValue;
        this.atomplus$sameValue = false;
        return value == null || !same;
    }
}
//?} else if >= 26.2 {
/*@Mixin(targets = {"com.mojang.renderpearl.backend.vulkan.VulkanRenderPass", "com.mojang.renderpearl.backend.opengl.GlRenderPass"})
public abstract class MixinFrontendRenderPassUniforms {
    @Unique
    private boolean atomplus$sameValue;

    @Unique
    private RenderPipeline atomplus$pipeline;

    @Unique
    private boolean atomplus$samePipeline;

    @WrapOperation(
        method = {
            "setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/buffers/GpuBuffer;)V",
            "setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;)V",
            "bindTexture"
        },
        at = @At(value = "INVOKE", target = "Ljava/util/HashMap;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")
    )
    private Object atomplus$compareWithPrevious(HashMap<Object, Object> map, Object name, Object value, Operation<Object> original) {
        Object previous = original.call(map, name, value);
        this.atomplus$sameValue = value.equals(previous);
        return previous;
    }

    @Inject(method = "setPipeline", at = @At("HEAD"))
    private void atomplus$compareWithBound(RenderPipeline pipeline, CallbackInfo ci) {
        this.atomplus$samePipeline = pipeline == this.atomplus$pipeline;
        this.atomplus$pipeline = pipeline;
    }

    @WrapWithCondition(
        method = "setPipeline",
        at = @At(value = "FIELD", target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanRenderPass;anyDescriptorDirty:Z", opcode = Opcodes.PUTFIELD),
        require = 0
    )
    private boolean atomplus$markChangedPipeline(VulkanRenderPass pass, boolean dirty) {
        return !this.atomplus$samePipeline;
    }

    @WrapWithCondition(
        method = {
            "setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/buffers/GpuBuffer;)V",
            "setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;)V",
            "bindTexture"
        },
        at = @At(value = "FIELD", target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanRenderPass;anyDescriptorDirty:Z", opcode = Opcodes.PUTFIELD),
        require = 0
    )
    private boolean atomplus$markChangedDescriptor(VulkanRenderPass pass, boolean dirty) {
        boolean same = this.atomplus$sameValue;
        this.atomplus$sameValue = false;
        return !same;
    }

    @WrapOperation(
        method = {
            "setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/buffers/GpuBuffer;)V",
            "setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;)V",
            "bindTexture"
        },
        at = @At(value = "INVOKE", target = "Ljava/util/Set;add(Ljava/lang/Object;)Z"),
        require = 0
    )
    private boolean atomplus$markChangedUniform(Set<Object> dirty, Object name, Operation<Boolean> original) {
        boolean same = this.atomplus$sameValue;
        this.atomplus$sameValue = false;
        return !same && original.call(dirty, name);
    }
}
*///?} else {
/*@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlRenderPass")
public abstract class MixinFrontendRenderPassUniforms {
    @Unique
    private boolean atomplus$sameValue;

    @WrapOperation(
        method = {
            "setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/buffers/GpuBuffer;)V",
            "setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;)V",
"bindTexture"
        },
        at = @At(value = "INVOKE", target = "Ljava/util/HashMap;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")
    )
    private Object atomplus$compareWithPrevious(HashMap<Object, Object> map, Object name, Object value, Operation<Object> original) {
        Object previous = original.call(map, name, value);
        this.atomplus$sameValue = value.equals(previous);
        return previous;
    }

    @WrapOperation(
        method = {
            "setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/buffers/GpuBuffer;)V",
            "setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;)V",
"bindTexture"
        },
        at = @At(value = "INVOKE", target = "Ljava/util/Set;add(Ljava/lang/Object;)Z")
    )
    private boolean atomplus$markChangedUniform(Set<Object> dirty, Object name, Operation<Boolean> original) {
        boolean same = this.atomplus$sameValue;
        this.atomplus$sameValue = false;
        return !same && original.call(dirty, name);
    }
}
*///?}
//?}
