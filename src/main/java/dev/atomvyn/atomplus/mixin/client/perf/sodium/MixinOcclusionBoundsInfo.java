package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 1.21.8 {
import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionInfo;
import dev.atomvyn.atomplus.client.perf.SectionBounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionInfo", remap = false)
public abstract class MixinOcclusionBoundsInfo implements SectionBounds.Holder {
    @Unique
    private long atomplus$bounds;
    @Unique
    private int atomplus$animatedBounds;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atomplus$takeBounds(CallbackInfo ci) {
        if (BuiltSectionInfo.EMPTY != null) {
            this.atomplus$animatedBounds = SectionBounds.takeAnimated();
            this.atomplus$bounds = SectionBounds.take();
        }
    }

    @Override
    public long atomplus$getBounds() {
        return this.atomplus$bounds;
    }

    @Override
    public int atomplus$getAnimatedBounds() {
        return this.atomplus$animatedBounds;
    }
}
//?}
