package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.2 {
import java.lang.ref.WeakReference;
import net.minecraft.world.entity.Entity;
import dev.atomvyn.atomplus.client.perf.TransitionRefShare;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public class MixinTransitionRefHolder implements TransitionRefShare.Holder {
    @Unique
    private WeakReference<Object> atomplus$transitionRef;

    @Override
    public WeakReference<Object> atomplus$transitionRef() {
        return this.atomplus$transitionRef;
    }

    @Override
    public void atomplus$setTransitionRef(WeakReference<Object> ref) {
        this.atomplus$transitionRef = ref;
    }
}
//?}
