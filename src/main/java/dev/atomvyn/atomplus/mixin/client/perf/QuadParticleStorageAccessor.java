package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.10 {
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if >= 26.1 {
@Mixin(targets = "net.minecraft.client.renderer.state.level.QuadParticleRenderState$Storage")
//?} else {
/*@Mixin(targets = "net.minecraft.client.renderer.state.QuadParticleRenderState$Storage")
*///?}
public interface QuadParticleStorageAccessor {
    @Accessor("floatValues")
    float[] atomplus$floatValues();

    @Accessor("intValues")
    int[] atomplus$intValues();

    @Accessor("currentParticleIndex")
    int atomplus$particleCount();

    @Accessor("floatValues")
    void atomplus$setFloatValues(float[] values);

    @Accessor("intValues")
    void atomplus$setIntValues(int[] values);

    @Accessor("capacity")
    void atomplus$setCapacity(int capacity);

    @Accessor("currentParticleIndex")
    void atomplus$setParticleCount(int count);
}
//?}
