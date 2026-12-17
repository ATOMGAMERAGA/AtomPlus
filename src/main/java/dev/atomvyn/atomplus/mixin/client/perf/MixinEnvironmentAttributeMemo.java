package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.11 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.attribute.EnvironmentAttribute;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(targets = "net.minecraft.world.attribute.EnvironmentAttributeProbe$ValueProbe")
public class MixinEnvironmentAttributeMemo {
    @Shadow
    private Object lastValue;
    @Shadow
    private Object newValue;

    @Unique
    private Object atomplus$memoLast;
    @Unique
    private Object atomplus$memoNew;
    @Unique
    private float atomplus$memoPartialTick;
    @Unique
    private Object atomplus$memoResult;

    @WrapMethod(method = "get")
    private Object atomplus$inline$memoGet(EnvironmentAttribute<?> attribute, float partialTicks, Operation<Object> original) {
        Object next = this.newValue;
        if (next != null && next == this.atomplus$memoNew && this.lastValue == this.atomplus$memoLast && partialTicks == this.atomplus$memoPartialTick) {
            return this.atomplus$memoResult;
        }
        Object result = original.call(attribute, partialTicks);
        this.atomplus$memoLast = this.lastValue;
        this.atomplus$memoNew = this.newValue;
        this.atomplus$memoPartialTick = partialTicks;
        this.atomplus$memoResult = result;
        return result;
    }
}
//?}
