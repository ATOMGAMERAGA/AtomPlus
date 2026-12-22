package dev.atomvyn.atomplus.mixin.client.perf.vanilla;

//? if >= 26.4 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.CubeMesh;
import dev.atomvyn.atomplus.client.perf.DirectVertexBuffers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ModelPart.Cube.class)
public abstract class MixinModelCubeMesh {
    @Shadow
    @Final
    public ModelPart.Polygon[] polygons;

    @Unique
    private CubeMesh atomplus$mesh;

    @WrapMethod(method = "compile")
    private void atomplus$inline$writeMesh(PoseStack.Pose pose, VertexConsumer builder, int lightCoords, int overlayCoords, int color, Operation<Void> original) {
        if (AtomPlusToggles.directModelVertices && CubeMesh.SUPPORTED && RenderSystem.isOnRenderThread()) {
            CubeMesh mesh = this.atomplus$mesh;
            if (mesh == null || !mesh.matches(this.polygons)) {
                this.atomplus$mesh = mesh = CubeMesh.of(this.polygons);
            }
            if (mesh != null && mesh.vertices() > 0) {
                long pointer = DirectVertexBuffers.reserve(builder, DefaultVertexFormat.ENTITY, CubeMesh.ENTITY_STRIDE, mesh.vertices());
                if (pointer != 0L) {
                    mesh.write(pointer, pose, lightCoords, overlayCoords, color, CubeMesh.Scratch.RENDER_THREAD);
                    return;
                }
            }
        }
        original.call(pose, builder, lightCoords, overlayCoords, color);
    }
}
//?}
