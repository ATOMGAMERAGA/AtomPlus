package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.8 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.lang.ref.WeakReference;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.lighting.LayerLightEventListener;
import dev.atomvyn.atomplus.client.perf.PerfClock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AtmosphericFogEnvironment.class)
public class MixinRainFogTickCache {
    @Unique
    private long atomplus$rainFogTick = -1L;
    @Unique
    private long atomplus$rainFogPos;
    @Unique
    private WeakReference<ClientLevel> atomplus$rainFogLevel = new WeakReference<>(null);
    @Unique
    private Holder<Biome> atomplus$rainFogBiome;
    @Unique
    private int atomplus$rainFogSkyLight = -1;

    @WrapOperation(method = "updateRainFogState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBiome(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Holder;"))
    private Holder<Biome> atomplus$reuseTickBiome(ClientLevel level, BlockPos pos, Operation<Holder<Biome>> original) {
        long tick = PerfClock.tick;
        long key = pos.asLong();
        if (tick == this.atomplus$rainFogTick && key == this.atomplus$rainFogPos && this.atomplus$rainFogLevel.refersTo(level)) {
            return this.atomplus$rainFogBiome;
        }
        Holder<Biome> biome = original.call(level, pos);
        if (!this.atomplus$rainFogLevel.refersTo(level)) {
            this.atomplus$rainFogLevel = new WeakReference<>(level);
        }
        this.atomplus$rainFogTick = tick;
        this.atomplus$rainFogPos = key;
        this.atomplus$rainFogBiome = biome;
        this.atomplus$rainFogSkyLight = -1;
        return biome;
    }

    @WrapOperation(method = "updateRainFogState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/lighting/LayerLightEventListener;getLightValue(Lnet/minecraft/core/BlockPos;)I"))
    private int atomplus$reuseTickSkyLight(LayerLightEventListener listener, BlockPos pos, Operation<Integer> original) {
        if (this.atomplus$rainFogSkyLight < 0) {
            this.atomplus$rainFogSkyLight = original.call(listener, pos);
        }
        return this.atomplus$rainFogSkyLight;
    }
}
//?}
