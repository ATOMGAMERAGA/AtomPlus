package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import com.mojang.blaze3d.opengl.DirectStateAccess;
import com.mojang.blaze3d.opengl.GlBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GlBuffer.Direct.class)
public interface GlBufferDirectAccessor {
    @Accessor("dsa")
    DirectStateAccess atomplus$dsa();
}
//?}
