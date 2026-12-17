package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 1.21.8 {
import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionInfo;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import dev.atomvyn.atomplus.client.perf.OcclusionCuller;
import dev.atomvyn.atomplus.client.perf.OcclusionDepth;
import dev.atomvyn.atomplus.client.perf.RegionOcclusion;
import dev.atomvyn.atomplus.client.perf.SectionBounds;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.RenderSection", remap = false)
public abstract class MixinOcclusionBoundsSection {
    @Shadow @Final private RenderRegion region;

    @Shadow
    public abstract int getSectionIndex();

    @Inject(method = "setInfo", at = @At("HEAD"))
    private void atomplus$storeBounds(BuiltSectionInfo info, CallbackInfoReturnable<?> cir) {
        SectionBounds.Holder holder = (SectionBounds.Holder) (Object) info;

        this.atomplus$replaceBounds(info == null ? 0L : holder.atomplus$getBounds(), info == null ? 0 : holder.atomplus$getAnimatedBounds());
    }

    @Inject(method = "delete", at = @At("HEAD"))
    private void atomplus$forgetBounds(CallbackInfo ci) {
        this.atomplus$replaceBounds(0L, 0);
    }

    @Unique
    private void atomplus$replaceBounds(long built, int animated) {
        RegionOcclusion occlusion = (RegionOcclusion) this.region;
        long[] bounds = occlusion.atomplus$getSectionBounds();
        int section = this.getSectionIndex();
        long previous = bounds[section];

        occlusion.atomplus$getAnimatedBounds()[section] = animated;

        if (previous == built)
            return;

        bounds[section] = built;

        boolean hidden = (occlusion.atomplus$getHiddenSections()[section >>> 6] >>> section & 1L) != 0L;

        if ((int) previous != (int) built) {
            occlusion.atomplus$getChangedAt()[section] = OcclusionDepth.captureCount();

            if (hidden)
                OcclusionCuller.hiddenRebuilt(this.region, section);
            else
                OcclusionCuller.boundsChanged(this.region, section);
        }

        if ((int) previous != 0 && previous >>> Integer.SIZE != built >>> Integer.SIZE)
            OcclusionCuller.occluderChanged(this.region, section, (int) previous, hidden ? occlusion.atomplus$getHiddenAfter() : Long.MAX_VALUE);
    }
}
//?}
