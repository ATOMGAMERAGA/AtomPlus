package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
import java.util.Map;

@Mixin(targets = "net.minecraft.client.renderer.feature.FeatureRenderDispatcher$PreparedFrame")
public interface PreparedFrameAccessor {
    @Accessor("context")
    FeatureFrameContext atomplus$context();

    @Accessor("allSubmits")
    List<?> atomplus$allSubmits();

    @Accessor("groupsByPhase")
    Map<?, ?> atomplus$groupsByPhase();

    @Accessor("groupsByFeature")
    Map<?, ?> atomplus$groupsByFeature();
}
//?}
