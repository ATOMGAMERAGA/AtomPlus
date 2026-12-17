package dev.atomvyn.atomplus.mixin.client.perf;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SpriteContents.class)
public interface SpriteContentsAccessor {
    @Accessor("originalImage")
    NativeImage atomplus$originalImage();

    @Mutable
    @Accessor("originalImage")
    void atomplus$setOriginalImage(NativeImage image);

    @Accessor("byMipLevel")
    void atomplus$setByMipLevel(NativeImage[] images);

    @Mutable
    @Accessor("width")
    void atomplus$setWidth(int width);

    @Mutable
    @Accessor("height")
    void atomplus$setHeight(int height);

    @Invoker("getFrameCount")
    int atomplus$frameCount();
}
