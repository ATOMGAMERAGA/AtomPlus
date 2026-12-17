package dev.atomvyn.atomplus.client.perf;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public final class SpriteSet {
    private static int generation;

    private SpriteSet() {
    }

    public interface Access {
        TextureAtlasSprite[] atomplus$sectionSprites(int section);

        void atomplus$forgetSprites();
    }

    //? if >= 26.1 && < 26.2 {
    /*public interface SectionSprites {
        TextureAtlasSprite[] atomplus$animatedSprites();
    }
    *///?}

    public static int generation() {
        return generation;
    }

    public static void invalidate() {
        generation++;
    }

    public static <T> void add(ReferenceOpenHashSet<T> set, T[] sprites) {
        if (sprites == null) {
            return;
        }
        for (T sprite : sprites) {
            if (sprite != null) {
                set.add(sprite);
            }
        }
    }
}
