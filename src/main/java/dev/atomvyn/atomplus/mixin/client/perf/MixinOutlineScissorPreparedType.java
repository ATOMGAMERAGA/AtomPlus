package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import org.joml.Matrix4fc;
import dev.atomvyn.atomplus.client.perf.OutlineScissor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PreparedRenderType.class)
public abstract class MixinOutlineScissorPreparedType implements OutlineScissor.ModelView {
    @Unique
    private Matrix4fc atomplus$modelView;

    @Override
    public Matrix4fc atomplus$modelView() {
        return this.atomplus$modelView;
    }

    @Override
    public void atomplus$setModelView(Matrix4fc modelView) {
        this.atomplus$modelView = modelView;
    }
}
//?}
