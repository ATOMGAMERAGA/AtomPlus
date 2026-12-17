package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 26.1 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.caffeinemc.mods.sodium.client.util.collections.BitArray;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.occlusion.DirectionalVisGraph", remap = false)
public abstract class MixinVisGraphScratch {
    @Unique
    private BitArray atomplus$visited;

    @WrapOperation(method = "resolveWithDirections", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/util/collections/BitArray;copy()Lnet/caffeinemc/mods/sodium/client/util/collections/BitArray;"))
    private BitArray atomplus$inline$copyIntoScratch(BitArray blocks, Operation<BitArray> original) {
        BitArray visited = this.atomplus$visited;
        if (visited == null) {
            return this.atomplus$visited = original.call(blocks);
        }
        long[] from = ((BitArrayAccessor) blocks).atomplus$words();
        System.arraycopy(from, 0, ((BitArrayAccessor) visited).atomplus$words(), 0, from.length);
        return visited;
    }
}
//?}
