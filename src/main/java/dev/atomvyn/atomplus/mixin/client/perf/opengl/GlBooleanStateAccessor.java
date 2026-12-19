package dev.atomvyn.atomplus.mixin.client.perf.opengl;

//? if >= 26.2 && < 26.3 {
/*import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlStateManager$BooleanState")
public interface GlBooleanStateAccessor {
    @Accessor("enabled")
    boolean atomplus$enabled();

    @Accessor("enabled")
    void atomplus$setEnabled(boolean enabled);
}
*///?}
