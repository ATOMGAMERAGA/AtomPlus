package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 26.2 {
import dev.atomvyn.atomplus.client.perf.LeafDetail;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkUpdateTypes;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager;
import net.minecraft.client.Minecraft;
import org.joml.Vector3dc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Meshes sections again whose leaves have the detail for another distance. */
@Mixin(value = RenderSectionManager.class, remap = false)
public abstract class MixinLeafDetailRebuild {
    @Unique
    private static final long ATOMPLUS$LEAF_CHECK_INTERVAL = 250_000_000L;

    @Unique
    private long atomplus$lastLeafCheck;

    @Shadow
    private RenderSection getRenderSection(int x, int y, int z) {
        throw new AssertionError();
    }

    @Shadow
    public abstract void scheduleRebuild(int x, int y, int z, boolean playerChanged);

    @Inject(method = "prepareFrame", at = @At("TAIL"))
    private void atomplus$updateLeafDetail(Vector3dc camera, CallbackInfo ci) {
        long now = System.nanoTime();
        if (now - this.atomplus$lastLeafCheck < ATOMPLUS$LEAF_CHECK_INTERVAL)
            return;
        this.atomplus$lastLeafCheck = now;
        LeafDetail.setView(Minecraft.getInstance().getWindow().getHeight(), Minecraft.getInstance().options.fov().get());
        int centerX = (int) Math.floor(camera.x()) >> 4, centerY = (int) Math.floor(camera.y()) >> 4, centerZ = (int) Math.floor(camera.z()) >> 4;
        int radius = LeafDetail.checkRadius();
        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                for (int y = centerY - radius; y <= centerY + radius; y++) {
                    RenderSection section = this.getRenderSection(x, y, z);
                    if (section == null || ChunkUpdateTypes.isRebuild(section.getPendingUpdate()))
                        continue;
                    int detail = ((LeafDetail.Section) section).atomplus$leafDetail();
                    if (detail != LeafDetail.NO_LEAVES && LeafDetail.needsRebuild(section.getSquaredDistance((float) camera.x(), (float) camera.y(), (float) camera.z()), detail)) {
                        this.scheduleRebuild(x, y, z, false);
                    }
                }
            }
        }
    }
}
//?}
