package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 1.21.8 {
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import dev.atomvyn.atomplus.client.perf.SectionBounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.buffers.ChunkVertexConsumer", remap = false)
public abstract class MixinOcclusionBoundsConsumer {
    @Shadow private Material material;

    //~ if >= 26.4 '"potentiallyEndVertex"' -> '"pushQuad"'
    @ModifyArg(method = "potentiallyEndVertex", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/buffers/ChunkModelBuilder;addSprite"))
    private TextureAtlasSprite atomplus$trackAnimatedCutout(TextureAtlasSprite sprite) {
        SectionBounds.spritePushed(sprite, this.material);

        return sprite;
    }
}
//?}
