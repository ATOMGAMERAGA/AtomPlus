package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.3 {
/*import java.util.ArrayList;
import net.minecraft.world.level.levelgen.densityfunction.DensityBufferPool;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import dev.atomvyn.atomplus.client.perf.DensityPoolContexts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(DensityBufferPool.class)
public abstract class MixinDensityPoolContexts implements DensityPoolContexts {
    @Unique
    private final ArrayList<SamplerContext> atomplus$contexts = new ArrayList<>();

    @Override
    public void atomplus$track(SamplerContext context) {
        this.atomplus$contexts.add(context);
    }

    @Override
    public void atomplus$closeContexts() {
        for (int i = 0, n = this.atomplus$contexts.size(); i < n; i++) {
            DensityPoolContexts.closeCaches(this.atomplus$contexts.get(i));
        }
        this.atomplus$contexts.clear();
    }
}
*///?}
