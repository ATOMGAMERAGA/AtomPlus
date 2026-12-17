package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.1 {
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import dev.atomvyn.atomplus.client.perf.EntityRendererCacheHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({EntityType.class, BlockEntityType.class})
public class MixinEntityRendererCacheHolder implements EntityRendererCacheHolder {
    @Unique
    private Entry atomplus$rendererCache;

    @Override
    public Entry atomplus$getRendererCache() {
        return this.atomplus$rendererCache;
    }

    @Override
    public void atomplus$setRendererCache(Entry entry) {
        this.atomplus$rendererCache = entry;
    }
}
//?}
