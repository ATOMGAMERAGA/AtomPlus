package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import net.minecraft.util.Mth;
import dev.atomvyn.atomplus.client.perf.WrapDegrees;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(Mth.class)
public abstract class MixinWrapDegrees {
    /**
     * @author AtomPlus
     * @reason Called several times per entity and frame; an injector's callback would cost as much as it saves
     */
    @Overwrite
    public static float wrapDegrees(float angle) {
        return WrapDegrees.wrap(angle);
    }

    /**
     * @author AtomPlus
     * @reason Same as the float version
     */
    @Overwrite
    public static double wrapDegrees(double angle) {
        return WrapDegrees.wrap(angle);
    }
}
//?}
