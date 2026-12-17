package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.1 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.BlockModelSet;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.client.renderer.entity.state.BlockDisplayEntityRenderState;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DisplayRenderer.BlockDisplayRenderer.class)
public abstract class MixinBlockDisplaySharedModel {
    @Unique
    private static final Map<BlockState, BlockModelRenderState> atomplus$models = new IdentityHashMap<>();
    @Unique
    private static BlockModelSet atomplus$modelSet;

    @WrapOperation(
        method = "extractRenderState(Lnet/minecraft/world/entity/Display$BlockDisplay;Lnet/minecraft/client/renderer/entity/state/BlockDisplayEntityRenderState;F)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockModelResolver;update(Lnet/minecraft/client/renderer/block/BlockModelRenderState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/client/renderer/block/model/BlockDisplayContext;)V")
    )
    private void atomplus$shareModel(BlockModelResolver resolver, BlockModelRenderState renderState, BlockState blockState, BlockDisplayContext context, Operation<Void> original, Display.BlockDisplay display, BlockDisplayEntityRenderState state) {
        BlockModelSet current = Minecraft.getInstance().getModelManager().getBlockModelSet();
        if (current != atomplus$modelSet) {
            atomplus$modelSet = current;
            atomplus$models.clear();
        }

        BlockModelRenderState shared = atomplus$models.get(blockState);
        if (shared == null) {
            shared = new BlockModelRenderState();
            original.call(resolver, shared, blockState, context);
            atomplus$models.put(blockState, shared);
        }
        ((BlockDisplayRenderStateAccessor) state).atomplus$setBlockModel(shared);
    }
}
//?}
