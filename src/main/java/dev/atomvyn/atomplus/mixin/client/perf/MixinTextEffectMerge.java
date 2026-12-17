package dev.atomvyn.atomplus.mixin.client.perf;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//? if >= 1.21.10 {
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.EffectGlyph;
//?} else {
/*import net.minecraft.client.gui.font.glyphs.BakedGlyph;
*///?}
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.TextEffectRun;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

//? if >= 1.21.8 {
@Mixin(targets = "net.minecraft.client.gui.Font$PreparedTextBuilder")
//?} else {
/*@Mixin(targets = "net.minecraft.client.gui.Font$StringRenderOutput")
*///?}
public abstract class MixinTextEffectMerge {
    //? if >= 1.21.10 {
    @Shadow private List<TextRenderable> effects;

    @Shadow protected abstract void markSize(float left, float top, float right, float bottom);

    @Unique private final TextEffectRun atomplus$strikethrough = new TextEffectRun();
    @Unique private final TextEffectRun atomplus$underline = new TextEffectRun();
    @Unique private TextEffectRun atomplus$pending;

    @WrapOperation(
            method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/font/glyphs/EffectGlyph;createEffect(FFFFFIIF)Lnet/minecraft/client/gui/font/TextRenderable;", ordinal = 0)
    )
    private TextRenderable atomplus$extendStrikethrough(EffectGlyph glyph, float x0, float y0, float x1, float y1, float depth, int color, int shadowColor, float shadowOffset, Operation<TextRenderable> original) {
        return original.call(glyph, this.atomplus$extend(this.atomplus$strikethrough, x0, y0, x1, y1, depth, color, shadowColor, shadowOffset), y0, x1, y1, depth, color, shadowColor, shadowOffset);
    }

    @WrapOperation(
            method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/font/glyphs/EffectGlyph;createEffect(FFFFFIIF)Lnet/minecraft/client/gui/font/TextRenderable;", ordinal = 1)
    )
    private TextRenderable atomplus$extendUnderline(EffectGlyph glyph, float x0, float y0, float x1, float y1, float depth, int color, int shadowColor, float shadowOffset, Operation<TextRenderable> original) {
        return original.call(glyph, this.atomplus$extend(this.atomplus$underline, x0, y0, x1, y1, depth, color, shadowColor, shadowOffset), y0, x1, y1, depth, color, shadowColor, shadowOffset);
    }

    @Unique
    private float atomplus$extend(TextEffectRun run, float x0, float y0, float x1, float y1, float depth, int color, int shadowColor, float shadowOffset) {
        this.atomplus$pending = run;
        if (AtomPlusToggles.textEffectMerge && run.continues(x0, y0, y1, depth, color, shadowColor, shadowOffset)) {
            run.x1 = x1;
            run.extended = true;
            return run.x0;
        }
        run.start(x0, y0, x1, y1, depth, color, shadowColor, shadowOffset);
        return x0;
    }

    @WrapMethod(method = "addEffect")
    private void atomplus$inline$replaceExtendedEffect(TextRenderable effect, Operation<Void> original) {
        TextEffectRun run = this.atomplus$pending;
        this.atomplus$pending = null;
        if (run != null && run.extended) {
            this.effects.set(run.index, effect);
            this.markSize(effect.left(), effect.top(), effect.right(), effect.bottom());
            return;
        }
        if (run != null) {
            run.index = this.effects == null ? 0 : this.effects.size();
        }
        original.call(effect);
    }
    //?} else {
    /*@Shadow private List<BakedGlyph.Effect> effects;

    @WrapMethod(method = "addEffect")
    private void atomplus$inline$extendPreviousEffect(BakedGlyph.Effect effect, Operation<Void> original) {
        List<BakedGlyph.Effect> effects = this.effects;
        BakedGlyphEffectAccessor next = (BakedGlyphEffectAccessor) (Object) effect;
        if (effects != null && AtomPlusToggles.textEffectMerge && next.atomplus$a() == 1.0F) {
            int size = effects.size();
            for (int index = size - 1; index >= 0 && index >= size - 2; index--) {
                BakedGlyphEffectAccessor previous = (BakedGlyphEffectAccessor) (Object) effects.get(index);
                if (previous.atomplus$x1() - 1.0F == next.atomplus$x0() && previous.atomplus$y0() == next.atomplus$y0() && previous.atomplus$y1() == next.atomplus$y1()
                        && previous.atomplus$depth() == next.atomplus$depth() && previous.atomplus$r() == next.atomplus$r() && previous.atomplus$g() == next.atomplus$g()
                        && previous.atomplus$b() == next.atomplus$b() && previous.atomplus$a() == 1.0F) {
                    effects.set(index, new BakedGlyph.Effect(previous.atomplus$x0(), next.atomplus$y0(), next.atomplus$x1(), next.atomplus$y1(), next.atomplus$depth(),
                            next.atomplus$r(), next.atomplus$g(), next.atomplus$b(), 1.0F));
                    return;
                }
            }
        }
        original.call(effect);
    }
    *///?}
}
