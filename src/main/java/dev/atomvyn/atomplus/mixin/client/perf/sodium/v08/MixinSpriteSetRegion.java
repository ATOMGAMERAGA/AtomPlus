package dev.atomvyn.atomplus.mixin.client.perf.sodium.v08;

//? if >= 26.1 && < 26.2 {
/*import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import dev.atomvyn.atomplus.client.perf.SpriteSet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion", remap = false)
public abstract class MixinSpriteSetRegion implements SpriteSet.Access {
    @Shadow @Final private RenderSection[] sections;

    @Override
    public TextureAtlasSprite[] atomplus$sectionSprites(int section) {
        RenderSection render = this.sections[section];
        return render != null ? ((SpriteSet.SectionSprites) (Object) render).atomplus$animatedSprites() : null;
    }

    @Override
    public void atomplus$forgetSprites() {
        SpriteSet.invalidate();
    }
}
*///?}
