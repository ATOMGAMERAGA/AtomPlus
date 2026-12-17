package dev.atomvyn.atomplus.mixin.client.compat.cwb;

import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(OptionInstance.class)
public interface OptionInstanceValueAccessor {
    @Accessor("value")
    Object atomplus$getValue();

    @Accessor("value")
    void atomplus$setValue(Object value);
}
