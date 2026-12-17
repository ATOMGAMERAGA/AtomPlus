package dev.atomvyn.atomplus.mixin.client.perf;

//? if < 1.21.10 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.DebugTextCache;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(DebugScreenOverlay.class)
public abstract class MixinDebugTextCache {
    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    private CompletableFuture<LevelChunk> serverChunk;

    @Unique
    private final DebugTextCache atomplus$gameText = new DebugTextCache();
    @Unique
    private final DebugTextCache atomplus$systemText = new DebugTextCache();

    @WrapMethod(method = "getGameInformation")
    private List<String> atomplus$cachedGameInformation(Operation<List<String>> original) {
        return atomplus$cached(this.atomplus$gameText, original, this.minecraft.fpsString);
    }

    @WrapMethod(method = "getSystemInformation")
    private List<String> atomplus$cachedSystemInformation(Operation<List<String>> original) {
        return atomplus$cached(this.atomplus$systemText, original, null);
    }

    @Unique
    private List<String> atomplus$cached(DebugTextCache cache, Operation<List<String>> original, String fps) {
        Entity camera = this.minecraft.getCameraEntity();
        ClientLevel level = this.minecraft.level;
        if (!AtomPlusToggles.debugEntryCache || camera == null || level == null) {
            return original.call();
        }
        BlockPos pos = camera.blockPosition();
        long chunk = ChunkPos.asLong(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        CompletableFuture<LevelChunk> serverChunk = this.serverChunk;
        int flags = (this.minecraft.showOnlyReducedInfo() ? 1 : 0) | (serverChunk == null ? 0 : serverChunk.isDone() ? 4 : 2);
        long now = System.nanoTime();
        List<String> lines = cache.get(level, chunk, flags, now, fps);
        if (lines == null) {
            lines = original.call();
            serverChunk = this.serverChunk;
            flags = (flags & 1) | (serverChunk == null ? 0 : serverChunk.isDone() ? 4 : 2);
            cache.put(lines, level, chunk, flags, now, fps);
        }
        return lines;
    }
}
*///?}
