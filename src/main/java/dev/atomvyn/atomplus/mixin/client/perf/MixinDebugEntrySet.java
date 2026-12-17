package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.10 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DebugScreenEntryList.class)
public class MixinDebugEntrySet {
    @Shadow
    private long currentlyEnabledVersion;

    @Unique
    private Set<Object> atomplus$enabledSet;
    @Unique
    private long atomplus$enabledSetVersion;

    //? if >= 26.2 {
    @Unique
    private List<Object> atomplus$enabledCopy;
    @Unique
    private long atomplus$enabledCopyVersion;

    @WrapOperation(
        method = "getCurrentlyEnabled",
        at = @At(value = "INVOKE", target = "Ljava/util/List;copyOf(Ljava/util/Collection;)Ljava/util/List;")
    )
    private List<Object> atomplus$reuseEnabledCopy(Collection<Object> currentlyEnabled, Operation<List<Object>> original) {
        List<Object> copy = this.atomplus$enabledCopy;
        if (copy == null || this.atomplus$enabledCopyVersion != this.currentlyEnabledVersion) {
            copy = original.call(currentlyEnabled);
            this.atomplus$enabledCopy = copy;
            this.atomplus$enabledCopyVersion = this.currentlyEnabledVersion;
        }
        return copy;
    }
    //?}

    @WrapOperation(
        method = "isCurrentlyEnabled",
        at = @At(value = "INVOKE", target = "Ljava/util/List;contains(Ljava/lang/Object;)Z")
    )
    private boolean atomplus$lookupInSet(List<Object> currentlyEnabled, Object location, Operation<Boolean> original) {
        Set<Object> set = this.atomplus$enabledSet;
        if (set == null || this.atomplus$enabledSetVersion != this.currentlyEnabledVersion) {
            set = new HashSet<>(currentlyEnabled);
            this.atomplus$enabledSet = set;
            this.atomplus$enabledSetVersion = this.currentlyEnabledVersion;
        }
        return set.contains(location);
    }
}
//?}
