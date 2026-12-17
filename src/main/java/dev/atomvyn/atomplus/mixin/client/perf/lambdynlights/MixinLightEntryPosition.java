package dev.atomvyn.atomplus.mixin.client.perf.lambdynlights;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import dev.atomvyn.atomplus.client.perf.DynamicLightSourceAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "dev.lambdaurora.lambdynlights.engine.lookup.SpatialLookupEntityEntry", remap = false)
public abstract class MixinLightEntryPosition {
    @Unique
    private Object atomplus$source;
    @Unique
    private double atomplus$x, atomplus$y, atomplus$z;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false, require = 0)
    private void atomplus$copyPosition(int cellKey, @Coerce Object source, CallbackInfo ci) {
        atomplus$source = source;
        atomplus$x = DynamicLightSourceAccess.x(source);
        atomplus$y = DynamicLightSourceAccess.y(source);
        atomplus$z = DynamicLightSourceAccess.z(source);
    }

    @WrapMethod(method = "getDynamicLightLevel", remap = false, require = 0)
    private double atomplus$inline$copiedPositionLight(BlockPos pos, Operation<Double> original) {
        Object source = atomplus$source;
        if (source == null)
            return original.call(pos);
        double dx = pos.getX() - atomplus$x + 0.5;
        double dy = pos.getY() - atomplus$y + 0.5;
        double dz = pos.getZ() - atomplus$z + 0.5;
        double distanceSquared = dx * dx + dy * dy + dz * dz;
        if (distanceSquared > 60.0625)
            return 0.0;
        int luminance = DynamicLightSourceAccess.luminance(source);
        return luminance > 0 ? luminance - Math.sqrt(distanceSquared) / 7.75 * 15.0 : 0.0;
    }
}
