package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.8 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import dev.atomvyn.atomplus.client.perf.FontGeneration;
import dev.atomvyn.atomplus.client.perf.PreparedTextCache;
import dev.atomvyn.atomplus.compat.CosmeticaCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Font.class)
public abstract class MixinPreparedTextCache implements PreparedTextCache.Access {
    @Unique private static final int ATOMPLUS_SHADOW = 1;
    @Unique private static final int ATOMPLUS_INCLUDE_EMPTY = 2;
    @Unique private static final int ATOMPLUS_STRING = 4;
    @Unique private static final int ATOMPLUS_OUTLINE = 8;

    @Unique
    private PreparedTextCache<Font.PreparedText> atomplus$preparedTextCache;

    @Unique
    private FormattedCharSink atomplus$preparedTextCapture;

    @Override
    public void atomplus$enablePreparedTextCache() {
        PreparedTextCache<Font.PreparedText> cache = new PreparedTextCache<>(PreparedTextCache.LIMIT);
        this.atomplus$preparedTextCache = cache;
        this.atomplus$preparedTextCapture = (position, style, codePoint) -> PreparedTextCache.cacheable(style) && cache.add(position, style, codePoint);
    }

    @WrapMethod(method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;")
    private Font.PreparedText atomplus$inline$cachedSequence(FormattedCharSequence text, float x, float y, int color, boolean shadow, boolean includeEmpty, int background, Operation<Font.PreparedText> original) {
        PreparedTextCache<Font.PreparedText> cache = this.atomplus$preparedTextCache;
        PreparedTextCache.Key key = null;
        if (cache != null && RenderSystem.isOnRenderThread() && !CosmeticaCompat.iconPending()) {
            cache.begin(FontGeneration.get());
            int flags = (shadow ? ATOMPLUS_SHADOW : 0) | (includeEmpty ? ATOMPLUS_INCLUDE_EMPTY : 0);
            Font.PreparedText seen = cache.seen(text, x, y, color, background, flags);
            if (seen != null) {
                return seen;
            }
            if (text.accept(this.atomplus$preparedTextCapture)) {
                Font.PreparedText cached = cache.get(x, y, color, background, flags);
                if (cached != null) {
                    return cache.remember(cached);
                }
                key = cache.miss();
                text = atomplus$replay(key);
            }
        }
        Font.PreparedText prepared = original.call(text, x, y, color, shadow, includeEmpty, background);
        if (key != null) {
            cache.put(key, cache.remember(prepared));
        }
        return prepared;
    }

    @WrapMethod(method = "prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;")
    private Font.PreparedText atomplus$inline$cachedString(String text, float x, float y, int color, boolean shadow, int background, Operation<Font.PreparedText> original) {
        PreparedTextCache<Font.PreparedText> cache = this.atomplus$preparedTextCache;
        PreparedTextCache.Key key = null;
        if (cache != null && text != null && RenderSystem.isOnRenderThread() && !Language.getInstance().isDefaultRightToLeft() && !CosmeticaCompat.iconPending()) {
            cache.begin(FontGeneration.get());
            if (StringDecomposer.iterateFormatted(text, Style.EMPTY, this.atomplus$preparedTextCapture)) {
                Font.PreparedText cached = cache.get(x, y, color, background, (shadow ? ATOMPLUS_SHADOW : 0) | ATOMPLUS_STRING);
                if (cached != null) {
                    return cached;
                }
                key = cache.miss();
            }
        }
        Font.PreparedText prepared = original.call(text, x, y, color, shadow, background);
        if (key != null) {
            cache.put(key, prepared);
        }
        return prepared;
    }

    //? if >= 26.2 {
    @WrapMethod(method = "prepare8xTextOutline")
    private Font.PreparedText atomplus$inline$cachedOutline(FormattedCharSequence text, float x, float y, int outlineColor, Operation<Font.PreparedText> original) {
        PreparedTextCache<Font.PreparedText> cache = this.atomplus$preparedTextCache;
        PreparedTextCache.Key key = null;
        if (cache != null && RenderSystem.isOnRenderThread() && !CosmeticaCompat.iconPending()) {
            cache.begin(FontGeneration.get());
            Font.PreparedText seen = cache.seen(text, x, y, outlineColor, 0, ATOMPLUS_OUTLINE);
            if (seen != null) {
                return seen;
            }
            if (text.accept(this.atomplus$preparedTextCapture)) {
                Font.PreparedText cached = cache.get(x, y, outlineColor, 0, ATOMPLUS_OUTLINE);
                if (cached != null) {
                    return cache.remember(cached);
                }
                key = cache.miss();
                text = atomplus$replay(key);
            }
        }
        Font.PreparedText prepared = original.call(text, x, y, outlineColor);
        if (key != null) {
            cache.put(key, cache.remember(prepared));
        }
        return prepared;
    }
    //?}

    @Unique
    private static FormattedCharSequence atomplus$replay(PreparedTextCache.Key key) {
        return sink -> {
            for (int i = 0, length = key.length(); i < length; i++) {
                if (!sink.accept(key.position(i), (Style) key.style(i), key.codePoint(i))) {
                    return false;
                }
            }
            return true;
        };
    }
}
//?}
