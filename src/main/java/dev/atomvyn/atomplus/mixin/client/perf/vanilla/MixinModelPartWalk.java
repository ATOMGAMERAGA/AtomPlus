package dev.atomvyn.atomplus.mixin.client.perf.vanilla;

//? if >= 26.4 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.client.model.geom.ModelPart;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.ModelPartChildren;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** What perf.sodium.MixinModelCubeWrites does for child parts, for the vanilla renderer. */
@Mixin(ModelPart.class)
public abstract class MixinModelPartWalk {
    @Shadow
    @Final
    private Map<String, ModelPart> children;
    @Shadow
    @Final
    private List<ModelPart.Cube> cubes;

    @Shadow
    protected abstract void compile(PoseStack.Pose pose, VertexConsumer builder, int lightCoords, int overlayCoords, int color);

    @ModifyExpressionValue(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;values()Ljava/util/Collection;"),
            require = 0,
            expect = 0
    )
    private Collection<ModelPart> atomplus$renderChildrenFromArray(Collection<ModelPart> values,
                                                                   @Local(argsOnly = true) PoseStack poseStack,
                                                                   @Local(argsOnly = true) VertexConsumer buffer,
                                                                   @Local(argsOnly = true, ordinal = 0) int lightCoords,
                                                                   @Local(argsOnly = true, ordinal = 1) int overlayCoords,
                                                                   @Local(argsOnly = true, ordinal = 2) int color) {
        if (!AtomPlusToggles.modelFastChildren || !ModelPartChildren.AVAILABLE || this.children.getClass() != Object2ObjectArrayMap.class) {
            return values;
        }
        atomplus$renderChildren((Object2ObjectArrayMap<?, ?>) this.children, poseStack, buffer, lightCoords, overlayCoords, color);
        return Collections.emptyList();
    }

    @Unique
    private static void atomplus$renderChildren(Object2ObjectArrayMap<?, ?> children, PoseStack poseStack, VertexConsumer buffer, int lightCoords, int overlayCoords, int color) {
        Object[] parts = ModelPartChildren.values(children);
        for (int i = 0, size = ModelPartChildren.size(children); i < size; i++) {
            atomplus$renderChild((ModelPart) parts[i], poseStack, buffer, lightCoords, overlayCoords, color);
        }
    }

    @Unique
    private static void atomplus$renderChild(ModelPart part, PoseStack poseStack, VertexConsumer buffer, int lightCoords, int overlayCoords, int color) {
        MixinModelPartWalk self = (MixinModelPartWalk) (Object) part;
        Map<String, ModelPart> children = self.children;
        if (part.getClass() != ModelPart.class || children.getClass() != Object2ObjectArrayMap.class || ModelPartChildren.hasInjectedMesh(part)) {
            part.render(poseStack, buffer, lightCoords, overlayCoords, color);
            return;
        }
        if (!part.visible || self.cubes.isEmpty() && children.isEmpty()) {
            return;
        }
        boolean identity = part.x == 0.0F && part.y == 0.0F && part.z == 0.0F
                && part.xRot == 0.0F && part.yRot == 0.0F && part.zRot == 0.0F
                && part.xScale == 1.0F && part.yScale == 1.0F && part.zScale == 1.0F;
        if (!identity) {
            poseStack.pushPose();
            part.translateAndRotate(poseStack);
        }
        if (!part.skipDraw && !self.cubes.isEmpty()) {
            self.compile(poseStack.last(), buffer, lightCoords, overlayCoords, color);
        }
        atomplus$renderChildren((Object2ObjectArrayMap<?, ?>) children, poseStack, buffer, lightCoords, overlayCoords, color);
        if (!identity) {
            poseStack.popPose();
        }
    }
}
//?}
