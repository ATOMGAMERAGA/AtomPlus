package dev.atomvyn.atomplus.mixin.client.perf;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SpriteContents.class)
public interface SpriteContentsMipAccessor {
    @Accessor("byMipLevel")
    NativeImage[] atomplus$byMipLevel();

    @Accessor("byMipLevel")
    void atomplus$setByMipLevel(NativeImage[] levels);
}
