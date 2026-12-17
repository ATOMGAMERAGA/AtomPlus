package dev.atomvyn.atomplus.mixin.client.perf;

//? if < 1.21.4 {
/*import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BakedGlyph.Effect.class)
public interface BakedGlyphEffectAccessor {
    @Accessor("x0") float atomplus$x0();
    @Accessor("y0") float atomplus$y0();
    @Accessor("x1") float atomplus$x1();
    @Accessor("y1") float atomplus$y1();
    @Accessor("depth") float atomplus$depth();
    @Accessor("r") float atomplus$r();
    @Accessor("g") float atomplus$g();
    @Accessor("b") float atomplus$b();
    @Accessor("a") float atomplus$a();
}
*///?}
