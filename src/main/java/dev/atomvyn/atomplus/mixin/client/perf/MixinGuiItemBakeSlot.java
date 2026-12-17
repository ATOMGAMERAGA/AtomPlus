package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.8 {
import dev.atomvyn.atomplus.client.perf.GuiItemBake;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

//~ if >= 26.1 'GuiRenderer$AtlasPosition' -> 'DynamicAtlasAllocator$Slot'
@Mixin(targets = "net.minecraft.client.gui.render.DynamicAtlasAllocator$Slot")
public class MixinGuiItemBakeSlot implements GuiItemBake.Slot {
    @Unique
    private long atomplus$stamp;

    @Override
    public long atomplus$stamp() {
        return this.atomplus$stamp;
    }

    @Override
    public void atomplus$setStamp(long stamp) {
        this.atomplus$stamp = stamp;
    }
}
//?}
