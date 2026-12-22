package dev.atomvyn.atomplus.mixin.client.perf.vanilla;

//? if >= 26.4 {
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.CubeMesh;
import dev.atomvyn.atomplus.client.perf.DirectVertexBuffers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BufferBuilder.class)
public abstract class MixinBakedQuadWrites implements VertexConsumer {
    @Shadow
    @Final
    private VertexFormat format;
    @Shadow
    @Final
    private boolean blockFormat;
    @Shadow
    @Final
    private boolean entityFormat;

    @Override
    public void putBakedQuad(PoseStack.Pose pose, BakedQuad quad, QuadInstance instance) {
        if ((this.entityFormat || this.blockFormat) && AtomPlusToggles.directModelVertices && CubeMesh.SUPPORTED && RenderSystem.isOnRenderThread()) {
            long pointer = DirectVertexBuffers.reserve(this, this.format, this.entityFormat ? CubeMesh.ENTITY_STRIDE : CubeMesh.BLOCK_STRIDE, 4);
            if (pointer != 0L) {
                CubeMesh.writeQuad(pointer, this.entityFormat, pose, quad, instance, CubeMesh.Scratch.RENDER_THREAD);
                return;
            }
        }
        VertexConsumer.super.putBakedQuad(pose, quad, instance);
    }
}
//?}
