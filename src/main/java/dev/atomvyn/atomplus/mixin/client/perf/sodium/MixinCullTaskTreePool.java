package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 26.1 {
import net.caffeinemc.mods.sodium.client.render.chunk.async.CullTask;
import dev.atomvyn.atomplus.client.perf.SodiumCullTreePool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;

@Mixin(value = CullTask.class, remap = false)
public abstract class MixinCullTaskTreePool implements SodiumCullTreePool.Owner {
    @Unique
    private final ArrayList<long[]> atomplus$treeArrays = new ArrayList<>();

    @Override
    public ArrayList<long[]> atomplus$treeArrays() {
        return this.atomplus$treeArrays;
    }

    @Inject(method = "runTask", at = @At("HEAD"))
    private void atomplus$collectTrees(CallbackInfoReturnable<?> cir) {
        SodiumCullTreePool.begin(this.atomplus$treeArrays);
    }

    @Inject(method = "runTask", at = @At("RETURN"))
    private void atomplus$stopCollecting(CallbackInfoReturnable<?> cir) {
        SodiumCullTreePool.end();
    }
}
//?}
