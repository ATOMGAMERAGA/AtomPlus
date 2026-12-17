package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.3 {
/*import com.mojang.renderpearl.frontend.FrontendRenderPipeline;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import dev.atomvyn.atomplus.client.perf.PipelineUniforms;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(FrontendRenderPipeline.class)
public abstract class MixinFrontendRenderPipelineUniforms implements PipelineUniforms {
    @Shadow
    @Final
    private Object2IntMap<String> uniformIndices;

    @Unique
    private String[] atomplus$names;

    @Unique
    private int[] atomplus$slots;

    @Unique
    private long atomplus$validatedPass;

    @Override
    public long atomplus$validatedPass() {
        return this.atomplus$validatedPass;
    }

    @Override
    public void atomplus$validatedPass(long pass) {
        this.atomplus$validatedPass = pass;
    }

    @Override
    public String[] atomplus$uniformNames() {
        if (this.atomplus$names == null) {
            this.atomplus$flatten();
        }
        return this.atomplus$names;
    }

    @Override
    public int[] atomplus$uniformSlots() {
        if (this.atomplus$names == null) {
            this.atomplus$flatten();
        }
        return this.atomplus$slots;
    }

    @Unique
    private void atomplus$flatten() {
        String[] names = new String[this.uniformIndices.size()];
        int[] slots = new int[names.length];
        int index = 0;
        for (Object2IntMap.Entry<String> uniform : this.uniformIndices.object2IntEntrySet()) {
            names[index] = uniform.getKey();
            slots[index] = uniform.getIntValue();
            index++;
        }
        this.atomplus$slots = slots;
        this.atomplus$names = names;
    }
}
*///?}
