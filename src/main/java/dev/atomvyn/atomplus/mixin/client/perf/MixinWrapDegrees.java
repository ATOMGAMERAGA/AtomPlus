package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.util.Mth;
import dev.atomvyn.atomplus.client.perf.WrapDegrees;
import org.spongepowered.asm.mixin.Mixin;

/** Called several times per entity and frame. */
@Mixin(Mth.class)
public abstract class MixinWrapDegrees {
    @WrapMethod(method = "wrapDegrees(F)F")
    private static float atomplus$inline$wrapFloat(float angle, Operation<Float> original) {
        return WrapDegrees.covers(angle) ? WrapDegrees.wrap(angle) : original.call(angle);
    }

    @WrapMethod(method = "wrapDegrees(D)D")
    private static double atomplus$inline$wrapDouble(double angle, Operation<Double> original) {
        return WrapDegrees.covers(angle) ? WrapDegrees.wrap(angle) : original.call(angle);
    }
}
//?}
