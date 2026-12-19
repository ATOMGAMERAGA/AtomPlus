package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.backend.vulkan.VulkanRenderPass;
import com.mojang.renderpearl.backend.vulkan.VulkanRenderPipeline;
//? if >= 26.3 {
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
//?} else {
/*import com.mojang.blaze3d.vulkan.VulkanBindGroupLayout;
import com.mojang.blaze3d.vulkan.VulkanGpuSampler;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.backend.vulkan.VulkanGpuTextureView;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.HashMap;
*///?}
import it.unimi.dsi.fastutil.objects.ReferenceList;
import org.lwjgl.vulkan.VkCommandBuffer;
import dev.atomvyn.atomplus.client.perf.VulkanDynamicState;
import dev.atomvyn.atomplus.client.perf.VulkanPassPool;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(VulkanRenderPass.class)
public abstract class MixinVulkanDescriptorPushSkip implements VulkanPassPool.Releasable {
    @Shadow
    protected VulkanRenderPipeline pipeline;

    @Shadow
    private boolean anyDescriptorDirty;

    @Shadow
    @Final
    private VkCommandBuffer commandBuffer;

    @Unique
    private boolean atomplus$released;

    //? if >= 26.3 {
    @Shadow
    @Final
    protected ReferenceList<Object> uniforms;

    @WrapOperation(method = "<init>", at = @At(value = "NEW", target = "()Lit/unimi/dsi/fastutil/objects/ReferenceArrayList;"))
    private ReferenceArrayList<Object> atomplus$pooledUniforms(Operation<ReferenceArrayList<Object>> original) {
        ReferenceArrayList<Object> list = VulkanPassPool.pollList();
        return list != null ? list : original.call();
    }

    @Override
    public void atomplus$release() {
        if (this.atomplus$released || !RenderSystem.isOnRenderThread()) {
            return;
        }
        this.atomplus$released = true;
        if (this.uniforms instanceof ReferenceArrayList<Object> list) {
            VulkanPassPool.offer(list);
        }
    }
    //?} else {
    /*@Shadow
    @Final
    protected HashMap<String, GpuBufferSlice> uniforms;

    @Shadow
    @Final
    protected HashMap<String, Object> textures;

    @Unique
    private Object[] atomplus$uniformSlots;

    @Unique
    private Object[] atomplus$textureSlots;

    // not field initialisers, which Mixin drops for this class (see MixinInitialiserTest)
    @Inject(method = "<init>", at = @At("RETURN"))
    private void atomplus$pollSlots(CallbackInfo ci) {
        this.atomplus$uniformSlots = VulkanPassPool.pollSlots();
        this.atomplus$textureSlots = VulkanPassPool.pollSlots();
    }

    @WrapOperation(method = "<init>", at = @At(value = "NEW", target = "()Ljava/util/HashMap;"))
    private HashMap<Object, Object> atomplus$pooledMap(Operation<HashMap<Object, Object>> original) {
        HashMap<Object, Object> map = VulkanPassPool.pollMap();
        return map != null ? map : original.call();
    }

    @Override
    public void atomplus$release() {
        if (this.atomplus$released || !RenderSystem.isOnRenderThread()) {
            return;
        }
        this.atomplus$released = true;
        VulkanPassPool.offer(this.uniforms);
        VulkanPassPool.offer(this.textures);
        VulkanPassPool.offer(this.atomplus$uniformSlots);
        VulkanPassPool.offer(this.atomplus$textureSlots);
        this.atomplus$uniformSlots = VulkanDynamicState.NO_SLOTS;
        this.atomplus$textureSlots = VulkanDynamicState.NO_SLOTS;
    }

    @Coerce
    @WrapOperation(
        method = "bindTexture",
        at = @At(value = "NEW", target = "(Lcom/mojang/renderpearl/backend/vulkan/VulkanGpuTextureView;Lcom/mojang/blaze3d/vulkan/VulkanGpuSampler;)Lcom/mojang/renderpearl/backend/vulkan/VulkanRenderPass$TextureViewAndSampler;")
    )
    private Object atomplus$sharedBinding(VulkanGpuTextureView view, VulkanGpuSampler sampler, Operation<Object> original) {
        Object binding = VulkanPassPool.binding(view, sampler);
        if (binding == null) {
            binding = original.call(view, sampler);
            VulkanPassPool.remember(binding);
        }
        return binding;
    }

    @WrapOperation(
        method = {
            "setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/buffers/GpuBuffer;)V",
            "setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;)V",
            "bindTexture"
        },
        at = @At(value = "INVOKE", target = "Ljava/util/HashMap;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")
    )
    private Object atomplus$mirrorSlot(HashMap<Object, Object> map, Object name, Object value, Operation<Object> original) {
        Object previous = original.call(map, name, value);
        if (!value.equals(previous)) {
            if (map == (Object) this.textures) {
                this.atomplus$textureSlots = VulkanDynamicState.setSlot(this.atomplus$textureSlots, (String) name, value);
            } else {
                this.atomplus$uniformSlots = VulkanDynamicState.setSlot(this.atomplus$uniformSlots, (String) name, value);
            }
        }
        return previous;
    }

    @WrapOperation(method = "bindTexture", at = @At(value = "INVOKE", target = "Ljava/util/HashMap;remove(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object atomplus$clearSlot(HashMap<Object, Object> map, Object name, Operation<Object> original) {
        Object previous = original.call(map, name);
        if (previous != null) {
            this.atomplus$textureSlots = VulkanDynamicState.setSlot(this.atomplus$textureSlots, (String) name, null);
        }
        return previous;
    }

    *///?}

    @WrapWithCondition(
        method = {
            "drawIndexed(IIIII)V",
            "multiDrawIndexed(Ljava/nio/IntBuffer;III)V",
            "drawIndexedIndirect(Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;I)V",
            "draw(IIII)V",
            "multiDraw(Ljava/nio/IntBuffer;III)V",
            "drawIndirect(Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;I)V"
        },
        at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanRenderPass;pushDescriptors()V")
    )
    private boolean atomplus$pushChangedDescriptors(VulkanRenderPass pass) {
        if (!this.anyDescriptorDirty) {
            return false;
        }
        VulkanRenderPipeline pipeline = this.pipeline;
        if (pipeline != null) {
            //? if >= 26.3 {
            boolean changed = VulkanDynamicState.changesDescriptors(this.commandBuffer.address(), pipeline.pipelineLayout(), this.uniforms);
            //?} else {
            /*VulkanBindGroupLayout layout = pipeline.layout();
            boolean changed = VulkanDynamicState.changesDescriptors(this.commandBuffer.address(), pipeline.pipelineLayout(), layout.entries(),
                ((VulkanDynamicState.LayoutSlots) (Object) layout).atomplus$slots(), this.atomplus$textureSlots, this.atomplus$uniformSlots);
            *///?}
            if (changed) {
                return true;
            }
            this.anyDescriptorDirty = false;
            return false;
        }
        VulkanDynamicState.forgetDescriptors();
        return true;
    }
}
//?}
