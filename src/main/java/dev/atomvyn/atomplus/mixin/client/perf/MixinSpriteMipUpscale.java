package dev.atomvyn.atomplus.mixin.client.perf;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import net.minecraft.ReportedException;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.StitcherException;
import dev.atomvyn.atomplus.client.perf.UpscaledSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(SpriteLoader.class)
public abstract class MixinSpriteMipUpscale {
    @Unique
    private static final int MAX_SIZE = 1024;
    @Unique
    private static final long MAX_SCALED_PIXELS = 1L << 26;

    @WrapMethod(method = "stitch")
    private SpriteLoader.Preparations atomplus$upscaleCappingSprites(List<SpriteContents> sprites, int maxMipmapLevels, Executor executor, Operation<SpriteLoader.Preparations> original) {
        int target = maxMipmapLevels;
        int lowestUnscaled = 1 << maxMipmapLevels;

        for (SpriteContents sprite : sprites) {
            int lowest = atomplus$lowestOneBit(sprite);
            lowestUnscaled = Math.min(lowestUnscaled, lowest);
            if (lowest < 1 << maxMipmapLevels)
                target = Math.min(target, Integer.numberOfTrailingZeros(lowest * atomplus$maxFactor(sprite)));
        }

        if (target <= Integer.numberOfTrailingZeros(lowestUnscaled))
            return original.call(sprites, maxMipmapLevels, executor);

        int needed = 1 << target;
        long pixels = 0;
        for (SpriteContents sprite : sprites) {
            int factor = needed / atomplus$lowestOneBit(sprite);
            if (factor > 1)
                pixels += (long) sprite.width() * sprite.height() * factor * factor;
        }

        if (pixels > MAX_SCALED_PIXELS)
            return original.call(sprites, maxMipmapLevels, executor);

        List<SpriteContents> scaledSprites = new ArrayList<>();
        List<NativeImage> sources = new ArrayList<>();

        try {
            for (SpriteContents sprite : sprites) {
                int lowest = atomplus$lowestOneBit(sprite);
                if (lowest >= needed)
                    continue;

                int factor = needed / lowest;
                SpriteContentsAccessor access = (SpriteContentsAccessor) sprite;
                NativeImage source = access.atomplus$originalImage();
                NativeImage scaled = new NativeImage(sprite.width() * factor, sprite.height() * factor, false);
                atomplus$setImage(access, scaled);
                ((UpscaledSprite) sprite).atomplus$setUpscale(factor);
                scaledSprites.add(sprite);
                sources.add(source);

                for (int y = 0; y < scaled.getHeight(); y++) {
                    for (int x = 0; x < scaled.getWidth(); x++) {
                        //? if >= 1.21.4 {
                        scaled.setPixel(x, y, source.getPixel(x / factor, y / factor));
                        //?} else {
                        /*scaled.setPixelRGBA(x, y, source.getPixelRGBA(x / factor, y / factor));
                        *///?}
                    }
                }
            }
        } catch (RuntimeException e) {
            atomplus$restore(scaledSprites, sources);
            return original.call(sprites, maxMipmapLevels, executor);
        }

        SpriteLoader.Preparations result;
        try {
            result = original.call(sprites, maxMipmapLevels, executor);
        } catch (ReportedException e) {
            if (!(e.getCause() instanceof StitcherException))
                throw e;
            atomplus$restore(scaledSprites, sources);
            return original.call(sprites, maxMipmapLevels, executor);
        }

        sources.forEach(NativeImage::close);
        return result;
    }

    @Unique
    private static void atomplus$restore(List<SpriteContents> scaledSprites, List<NativeImage> sources) {
        for (int i = 0; i < scaledSprites.size(); i++) {
            SpriteContentsAccessor access = (SpriteContentsAccessor) scaledSprites.get(i);
            NativeImage scaled = access.atomplus$originalImage();
            atomplus$setImage(access, sources.get(i));
            ((UpscaledSprite) scaledSprites.get(i)).atomplus$setUpscale(1);
            scaled.close();
        }
    }

    @Unique
    private static int atomplus$lowestOneBit(SpriteContents sprite) {
        return Math.min(Integer.lowestOneBit(sprite.width()), Integer.lowestOneBit(sprite.height()));
    }

    @Unique
    private static int atomplus$maxFactor(SpriteContents sprite) {
        SpriteContentsAccessor access = (SpriteContentsAccessor) sprite;
        NativeImage source = access.atomplus$originalImage();
        int size = Math.max(sprite.width(), sprite.height());
        if (access.atomplus$frameCount() > 1 || size > MAX_SIZE || source.getWidth() != sprite.width() || source.getHeight() != sprite.height() || source.format() != NativeImage.Format.RGBA)
            return 1;
        return Integer.highestOneBit(MAX_SIZE / size);
    }

    @Unique
    private static void atomplus$setImage(SpriteContentsAccessor access, NativeImage image) {
        access.atomplus$setWidth(image.getWidth());
        access.atomplus$setHeight(image.getHeight());
        access.atomplus$setOriginalImage(image);
        access.atomplus$setByMipLevel(new NativeImage[]{image});
    }
}
