package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 26.4 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.atomvyn.atomplus.client.perf.LeafDetail;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildBuffers;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderTask;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.TranslucentGeometryCollector;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import org.joml.Vector3dc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ChunkBuilderMeshingTask.class, remap = false)
public abstract class MixinLeafDetailTask extends ChunkBuilderTask {
    private MixinLeafDetailTask(RenderSection section, int time, Vector3dc camera) {
        super(section, time, camera);
    }

    @WrapOperation(method = "execute(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildContext;Lnet/caffeinemc/mods/sodium/client/util/task/CancellationToken;)Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildOutput;", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer;prepare(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildBuffers;Lnet/caffeinemc/mods/sodium/client/world/LevelSlice;Lnet/caffeinemc/mods/sodium/client/render/chunk/translucent_sorting/TranslucentGeometryCollector;)V"))
    private void atomplus$beginLeaves(BlockRenderer renderer, ChunkBuildBuffers buffers, LevelSlice level, TranslucentGeometryCollector collector, Operation<Void> original) {
        original.call(renderer, buffers, level, collector);
        float distance = this.section.getSquaredDistance((float) this.absoluteCameraPos.x(), (float) this.absoluteCameraPos.y(), (float) this.absoluteCameraPos.z());
        ((LeafDetail.Mesher) renderer).atomplus$beginLeaves(LeafDetail.far(distance, ((LeafDetail.Section) this.section).atomplus$leafDetail()));
    }

    @WrapOperation(method = "execute(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildContext;Lnet/caffeinemc/mods/sodium/client/util/task/CancellationToken;)Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildOutput;", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer;release()V"))
    private void atomplus$endLeaves(BlockRenderer renderer, Operation<Void> original) {
        original.call(renderer);
        ((LeafDetail.Section) this.section).atomplus$setLeafDetail(((LeafDetail.Mesher) renderer).atomplus$endLeaves());
    }
}
//?}
