package dev.atomvyn.atomplus.mixin.client.perf.sodium;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.SortedRenderLists;
import dev.atomvyn.atomplus.client.perf.SpriteMarkVersion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager", remap = false)
public abstract class MixinAnimatedSpriteMarksManager {
    @Shadow
    private SortedRenderLists renderLists;

    @Unique
    private SortedRenderLists atomplus$markedLists;
    @Unique
    private long atomplus$markedVersion = -1L;

    @WrapMethod(method = "tickVisibleRenders")
    private void atomplus$inline$skipRepeatedMarks(Operation<Void> original) {
        long version = SpriteMarkVersion.current();
        if (this.renderLists == this.atomplus$markedLists
                && version == this.atomplus$markedVersion) {
            return;
        }
        original.call();
        this.atomplus$markedLists = this.renderLists;
        this.atomplus$markedVersion = version;
    }
}
