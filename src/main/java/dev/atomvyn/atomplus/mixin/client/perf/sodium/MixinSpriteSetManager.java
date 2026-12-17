package dev.atomvyn.atomplus.mixin.client.perf.sodium;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.caffeinemc.mods.sodium.api.texture.SpriteUtil;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.ChunkRenderList;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.SortedRenderLists;
import net.caffeinemc.mods.sodium.client.util.iterator.ByteIterator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import dev.atomvyn.atomplus.client.perf.IrisShaders;
import dev.atomvyn.atomplus.client.perf.SpriteSet;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collections;
import java.util.Iterator;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager", remap = false)
public abstract class MixinSpriteSetManager {
    @Shadow
    private SortedRenderLists renderLists;

    @Unique
    private final ReferenceOpenHashSet<TextureAtlasSprite> atomplus$spriteSet = new ReferenceOpenHashSet<>();
    @Unique
    private TextureAtlasSprite[] atomplus$sprites;
    @Unique
    private SortedRenderLists atomplus$setLists;
    @Unique
    private int atomplus$setGeneration;
    @Unique
    private SortedRenderLists atomplus$lastLists;
    @Unique
    private int atomplus$lastGeneration;
    @Unique
    private boolean atomplus$setUnsupported;

    @ModifyExpressionValue(method = "tickVisibleRenders", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/lists/SortedRenderLists;iterator()Ljava/util/Iterator;"), require = 0)
    private Iterator<ChunkRenderList> atomplus$markSpriteSet(Iterator<ChunkRenderList> lists) {
        if (this.atomplus$setUnsupported || IrisShaders.shadowPass()) {
            return lists;
        }
        SortedRenderLists current = this.renderLists;
        int generation = SpriteSet.generation();
        TextureAtlasSprite[] sprites = this.atomplus$sprites;
        if (current != this.atomplus$setLists || generation != this.atomplus$setGeneration) {
            if (current != this.atomplus$lastLists || generation != this.atomplus$lastGeneration) {
                this.atomplus$lastLists = current;
                this.atomplus$lastGeneration = generation;
                return lists;
            }
            ReferenceOpenHashSet<TextureAtlasSprite> set = this.atomplus$spriteSet;
            set.clear();
            while (lists.hasNext()) {
                ChunkRenderList list = lists.next();
                if (list.getSectionsWithSpritesCount() == 0) {
                    continue;
                }
                if (!((Object) list.getRegion() instanceof SpriteSet.Access region)) {
                    this.atomplus$setUnsupported = true;
                    LoggerFactory.getLogger("atomplus/perf").debug("SpriteSet stands down: region sprite cache is missing");
                    return current.iterator();
                }
                ByteIterator sections = list.sectionsWithSpritesIterator();
                if (sections == null) {
                    continue;
                }
                while (sections.hasNext()) {
                    SpriteSet.add(set, region.atomplus$sectionSprites(sections.nextByteAsInt()));
                }
            }
            this.atomplus$sprites = sprites = set.toArray(new TextureAtlasSprite[0]);
            this.atomplus$setLists = current;
            this.atomplus$setGeneration = generation;
        }
        for (TextureAtlasSprite sprite : sprites) {
            SpriteUtil.INSTANCE.markSpriteActive(sprite);
        }
        return Collections.emptyIterator();
    }
}
