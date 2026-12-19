package dev.atomvyn.atomplus.mixin.client.perf.opengl;

//? if >= 26.2 && < 26.3 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.opengl.VertexArrayCache;
import com.mojang.renderpearl.backend.opengl.GlProgram;
import com.mojang.renderpearl.backend.opengl.Uniform;
import dev.atomvyn.atomplus.client.perf.GlPassDirty;
import dev.atomvyn.atomplus.client.perf.SodiumGlIndirect;
import dev.atomvyn.atomplus.compat.Mods;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlCommandEncoder")
public abstract class MixinGlDrawSetupDedup {
    @Unique
    private static final boolean atomplus$IRIS = Mods.loaded("iris");

    @Shadow
    private GlProgram lastProgram;
    @Shadow
    private VertexArrayCache.VertexArray lastVertexArray;

    @Unique
    private GlProgram atomplus$programBefore;
    @Unique
    private GlProgram atomplus$texturesProgram;
    @Unique
    private Map<?, ?> atomplus$textures;
    @Unique
    private Set<?> atomplus$passDirty;
    @Unique
    private boolean atomplus$drawBuffersDone;
    @Unique
    private boolean atomplus$scissorSet;
    @Unique
    private int atomplus$scissorX;
    @Unique
    private int atomplus$scissorY;
    @Unique
    private int atomplus$scissorWidth;
    @Unique
    private int atomplus$scissorHeight;
    @Unique
    private Object atomplus$indexArray;
    @Unique
    private int atomplus$indexHandle;
    @Unique
    private boolean atomplus$sodiumBatch;
    @Unique
    private boolean atomplus$lastSodiumBatch;
    @Unique
    private Set<?> atomplus$sodiumIndexPass;
    @Unique
    private Object atomplus$sodiumIndexArray;
    @Unique
    private int atomplus$sodiumIndexHandle;

    @Inject(method = "createRenderPass", at = @At("HEAD"))
    private void atomplus$resetPassState(CallbackInfoReturnable<?> cir) {
        atomplus$passDirty = null;
        atomplus$drawBuffersDone = false;
        atomplus$scissorSet = false;
        atomplus$sodiumIndexPass = null;
    }

    @Inject(method = "trySetup", at = @At("HEAD"))
    private void atomplus$captureProgram(CallbackInfoReturnable<Boolean> cir) {
        atomplus$programBefore = lastProgram;
        atomplus$sodiumBatch = SodiumGlIndirect.batchDrawing;
        SodiumGlIndirect.batchDrawing = false;
    }

    @WrapOperation(method = "trySetup", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlProgram;getUniforms()Ljava/util/Map;", ordinal = 1))
    private Map<?, ?> atomplus$skipCleanUniforms(GlProgram program, Operation<Map<?, ?>> original) {
        Set<?> dirty = atomplus$passDirty;
        if (dirty != null && dirty == GlPassDirty.drawing && dirty.isEmpty() && program == atomplus$programBefore) {
            if (atomplus$sodiumBatch && atomplus$lastSodiumBatch) {
                return Map.of();
            }

            return atomplus$texturesOf(program, original);
        }

        return original.call(program);
    }

    @Unique
    private Map<?, ?> atomplus$texturesOf(GlProgram program, Operation<Map<?, ?>> original) {
        if (program != atomplus$texturesProgram) {
            Map<Object, Object> textures = new HashMap<>();
            for (Map.Entry<?, ?> entry : original.call(program).entrySet()) {
                if (!(entry.getValue() instanceof Uniform.Ubo)) {
                    textures.put(entry.getKey(), entry.getValue());
                }
            }

            atomplus$textures = textures;
            atomplus$texturesProgram = program;
        }

        return atomplus$textures;
    }

    @WrapOperation(method = "trySetup", at = @At(value = "INVOKE", target = "Ljava/util/Set;clear()V"))
    private void atomplus$trackDirtySet(Set<?> dirty, Operation<Void> original) {
        atomplus$passDirty = dirty;
        atomplus$lastSodiumBatch = atomplus$sodiumBatch;
        original.call(dirty);
    }

    @WrapOperation(method = "trySetup", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL33C;glDrawBuffers([I)V"))
    private void atomplus$inline$drawBuffersOnce(int[] buffers, Operation<Void> original) {
        if (atomplus$IRIS || !atomplus$drawBuffersDone) {
            atomplus$drawBuffersDone = true;
            original.call((Object) buffers);
        }
    }

    @WrapOperation(method = "trySetup", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager;_scissorBox(IIII)V"))
    private void atomplus$inline$scissorIfChanged(int x, int y, int width, int height, Operation<Void> original) {
        if (atomplus$scissorSet && x == atomplus$scissorX && y == atomplus$scissorY && width == atomplus$scissorWidth && height == atomplus$scissorHeight) {
            return;
        }

        atomplus$scissorSet = true;
        atomplus$scissorX = x;
        atomplus$scissorY = y;
        atomplus$scissorWidth = width;
        atomplus$scissorHeight = height;
        original.call(x, y, width, height);
    }

    @WrapOperation(method = {"executeDraws", "executeDrawIndirect"}, at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager;_glBindBuffer(II)V"))
    private void atomplus$bindSodiumIndexIfChanged(int target, int handle, Operation<Void> original) {
        if (target == 34963) {
            if (!atomplus$sodiumBatch) {
                atomplus$sodiumIndexPass = null;
            } else if (atomplus$sodiumIndexPass != null && atomplus$sodiumIndexPass == GlPassDirty.drawing && atomplus$sodiumIndexArray == lastVertexArray && atomplus$sodiumIndexHandle == handle) {
                return;
            } else {
                atomplus$sodiumIndexPass = GlPassDirty.drawing;
                atomplus$sodiumIndexArray = lastVertexArray;
                atomplus$sodiumIndexHandle = handle;
            }
        }

        original.call(target, handle);
    }

    @Inject(method = {"executeDraw", "executeDrawMultiple"}, at = @At("HEAD"))
    private void atomplus$resetIndexBinding(CallbackInfo ci) {
        atomplus$indexHandle = -1;
    }

    @WrapOperation(method = "drawFromBuffers", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager;_glBindBuffer(II)V"))
    private void atomplus$inline$bindIndexIfChanged(int target, int handle, Operation<Void> original) {
        atomplus$sodiumIndexPass = null;
        if (handle == atomplus$indexHandle && lastVertexArray == atomplus$indexArray) {
            return;
        }

        atomplus$indexArray = lastVertexArray;
        atomplus$indexHandle = handle;
        original.call(target, handle);
    }
}
*///?} else if >= 1.21.8 && < 26.2 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.opengl.VertexArrayCache;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import com.mojang.renderpearl.backend.opengl.GlBuffer;
import com.mojang.renderpearl.backend.opengl.GlProgram;
import com.mojang.renderpearl.backend.opengl.Uniform;
import dev.atomvyn.atomplus.client.perf.GlPassDirty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlCommandEncoder")
public abstract class MixinGlDrawSetupDedup {
    @Shadow
    private GlProgram lastProgram;

    @Unique
    private GlProgram atomplus$programBefore;
    @Unique
    private GlProgram atomplus$texturesProgram;
    @Unique
    private Map<?, ?> atomplus$textures;
    @Unique
    private Set<?> atomplus$passDirty;
    @Unique
    private boolean atomplus$scissorSet;
    @Unique
    private int atomplus$scissorX;
    @Unique
    private int atomplus$scissorY;
    @Unique
    private int atomplus$scissorWidth;
    @Unique
    private int atomplus$scissorHeight;
    @Unique
    private VertexFormat atomplus$vertexFormat;
    @Unique
    private GlBuffer atomplus$vertexBuffer;
    @Unique
    private int atomplus$indexHandle;

    @Inject(method = "createRenderPass", at = @At("HEAD"))
    private void atomplus$resetPassState(CallbackInfoReturnable<?> cir) {
        atomplus$passDirty = null;
        atomplus$scissorSet = false;
    }

    @Inject(method = "trySetup", at = @At("HEAD"))
    private void atomplus$captureProgram(CallbackInfoReturnable<Boolean> cir) {
        atomplus$programBefore = lastProgram;
    }

    @WrapOperation(method = "trySetup", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlProgram;getUniforms()Ljava/util/Map;", ordinal = 1))
    private Map<?, ?> atomplus$skipCleanUniforms(GlProgram program, Operation<Map<?, ?>> original) {
        Set<?> dirty = atomplus$passDirty;
        if (dirty != null && dirty == GlPassDirty.drawing && dirty.isEmpty() && program == atomplus$programBefore) {
            return atomplus$texturesOf(program, original);
        }

        return original.call(program);
    }

    @Unique
    private Map<?, ?> atomplus$texturesOf(GlProgram program, Operation<Map<?, ?>> original) {
        if (program != atomplus$texturesProgram) {
            Map<Object, Object> textures = new HashMap<>();
            for (Map.Entry<?, ?> entry : original.call(program).entrySet()) {
                if (!(entry.getValue() instanceof Uniform.Ubo)) {
                    textures.put(entry.getKey(), entry.getValue());
                }
            }

            atomplus$textures = textures;
            atomplus$texturesProgram = program;
        }

        return atomplus$textures;
    }

    @WrapOperation(method = "trySetup", at = @At(value = "INVOKE", target = "Ljava/util/Set;clear()V"))
    private void atomplus$trackDirtySet(Set<?> dirty, Operation<Void> original) {
        atomplus$passDirty = dirty;
        original.call(dirty);
    }

    @WrapOperation(method = "trySetup", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager;_scissorBox(IIII)V"))
    private void atomplus$inline$scissorIfChanged(int x, int y, int width, int height, Operation<Void> original) {
        if (atomplus$scissorSet && x == atomplus$scissorX && y == atomplus$scissorY && width == atomplus$scissorWidth && height == atomplus$scissorHeight) {
            return;
        }

        atomplus$scissorSet = true;
        atomplus$scissorX = x;
        atomplus$scissorY = y;
        atomplus$scissorWidth = width;
        atomplus$scissorHeight = height;
        original.call(x, y, width, height);
    }

    @Inject(method = {"executeDraw", "executeDrawMultiple"}, at = @At("HEAD"))
    private void atomplus$resetDrawBindings(CallbackInfo ci) {
        atomplus$vertexFormat = null;
        atomplus$indexHandle = -1;
    }

    @WrapOperation(method = "drawFromBuffers", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/opengl/VertexArrayCache;bindVertexArray(Lcom/mojang/renderpearl/api/vertex/VertexFormat;Lcom/mojang/renderpearl/backend/opengl/GlBuffer;)V"))
    private void atomplus$inline$bindVertexArrayIfChanged(VertexArrayCache cache, VertexFormat format, GlBuffer buffer, Operation<Void> original) {
        if (format == atomplus$vertexFormat && buffer == atomplus$vertexBuffer) {
            return;
        }

        atomplus$vertexFormat = format;
        atomplus$vertexBuffer = buffer;
        original.call(cache, format, buffer);
    }

    @WrapOperation(method = "drawFromBuffers", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager;_glBindBuffer(II)V"))
    private void atomplus$inline$bindIndexIfChanged(int target, int handle, Operation<Void> original) {
        if (handle == atomplus$indexHandle) {
            return;
        }

        atomplus$indexHandle = handle;
        original.call(target, handle);
    }
}
*///?}
