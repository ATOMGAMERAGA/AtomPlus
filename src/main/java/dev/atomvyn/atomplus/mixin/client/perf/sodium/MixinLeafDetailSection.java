package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 26.2 {
import dev.atomvyn.atomplus.client.perf.LeafDetail;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.RenderSection", remap = false)
public abstract class MixinLeafDetailSection implements LeafDetail.Section {
    // written by the meshing threads
    @Unique
    private volatile int atomplus$leafDetail;

    @Override
    public int atomplus$leafDetail() {
        return this.atomplus$leafDetail;
    }

    @Override
    public void atomplus$setLeafDetail(int detail) {
        this.atomplus$leafDetail = detail;
    }
}
//?}
