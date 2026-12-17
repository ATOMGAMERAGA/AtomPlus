package dev.atomvyn.atomplus.mixin.client.perf;

import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ModelPart.class)
public abstract class MixinModelPartCallbackPool {
}
