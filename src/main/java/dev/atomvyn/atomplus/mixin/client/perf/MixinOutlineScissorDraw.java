package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import com.mojang.blaze3d.vertex.MeshData;
import net.minecraft.client.renderer.StagedVertexBuffer;
import dev.atomvyn.atomplus.client.perf.OutlineScissor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(StagedVertexBuffer.Draw.class)
public abstract class MixinOutlineScissorDraw implements OutlineScissor.Draw {
    @Unique
    private float[] atomplus$outlineBoxes;

    @Unique
    private int atomplus$outlineBoxValues;

    @Override
    public void atomplus$trackOutline() {
        this.atomplus$outlineBoxes = new float[OutlineScissor.BOX_VALUES * 2];
    }

    @Override
    public float[] atomplus$outlineBoxes() {
        return this.atomplus$outlineBoxes;
    }

    @Override
    public int atomplus$outlineBoxValues() {
        return this.atomplus$outlineBoxValues;
    }

    @Inject(method = "append", at = @At("RETURN"))
    private void atomplus$measureOutline(MeshData mesh, CallbackInfo ci) {
        float[] boxes = this.atomplus$outlineBoxes;
        if (boxes == null)
            return;
        if (this.atomplus$outlineBoxValues == boxes.length)
            this.atomplus$outlineBoxes = boxes = Arrays.copyOf(boxes, boxes.length * 2);
        OutlineScissor.measureVertices(mesh, boxes, this.atomplus$outlineBoxValues);
        this.atomplus$outlineBoxValues += OutlineScissor.BOX_VALUES;
    }
}
//?}
