package dev.atomvyn.atomplus.client.perf;

//? if >= 26.4 && sodium {
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.compat.Mods;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.phys.AABB;

/**
 * Skips entities and block entities whose boxes are fully behind terrain, using the depth pyramid of {@link OcclusionCuller}.
 * Only active while the level is being extracted, so other callers of the vanilla visibility checks are not affected.
 */
public final class EntityOcclusion {

    private static final boolean AVAILABLE = !Mods.loaded("entityculling");
    private static final int MIN_CANDIDATES = 12;
    private static final long KEEP_NANOS = 2_000_000_000L;
    // View bobbing moves the eye without moving the camera position
    private static final double EYE_SLACK = 0.1;
    // Block entity models stay within one block of their own, as moving pistons and open shulker boxes do
    private static final double BLOCK_MARGIN = 1.0;

    // Models from other mods can be any size, and the gateway draws a beam
    private static final ClassValue<Boolean> TESTABLE = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return type.getName().startsWith("net.minecraft.") && !TheEndGatewayBlockEntity.class.isAssignableFrom(type);
        }
    };

    private static boolean extracting;
    private static boolean ready;
    private static int candidates;
    private static int hidden;
    private static int lastCandidates;
    private static int lastHidden;
    private static long wantedUntil;
    private static float parallax;

    private EntityOcclusion() {
    }

    public static void begin(double cameraX, double cameraY, double cameraZ) {
        extracting = AVAILABLE && AtomPlusToggles.entityOcclusionCulling;
        ready = extracting && OcclusionCuller.canTestBoxes(cameraX, cameraY, cameraZ);
        candidates = 0;
        hidden = 0;

        if (ready)
            parallax = OcclusionCuller.parallax(cameraX, cameraY, cameraZ, EYE_SLACK);
    }

    public static void end() {
        if (extracting && candidates >= MIN_CANDIDATES)
            wantedUntil = System.nanoTime() + KEEP_NANOS;

        lastCandidates = candidates;
        lastHidden = hidden;
        extracting = false;
        ready = false;
    }

    static boolean wanted() {
        return AVAILABLE && AtomPlusToggles.entityOcclusionCulling && wantedUntil - System.nanoTime() > 0L;
    }

    public static boolean hides(Entity entity, AABB box) {
        // Text displays can be set to show through walls
        if (!extracting || entity instanceof Display)
            return false;

        candidates++;

        if (!ready || !OcclusionCuller.isBoxHidden(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, parallax))
            return false;

        // Outlines and name tags show through walls
        if (entity.shouldShowName() || Minecraft.getInstance().shouldEntityAppearGlowing(entity))
            return false;

        hidden++;

        return true;
    }

    public static boolean hides(BlockEntity blockEntity) {
        if (!extracting || !TESTABLE.get(blockEntity.getClass()))
            return false;

        candidates++;

        if (!ready)
            return false;

        BlockPos pos = blockEntity.getBlockPos();
        double x = pos.getX();
        double y = pos.getY();
        double z = pos.getZ();

        if (!OcclusionCuller.isBoxHidden(x - BLOCK_MARGIN, y - BLOCK_MARGIN, z - BLOCK_MARGIN, x + 1.0 + BLOCK_MARGIN, y + 1.0 + BLOCK_MARGIN, z + 1.0 + BLOCK_MARGIN, parallax))
            return false;

        hidden++;

        return true;
    }

    public static int lastCandidates() {
        return lastCandidates;
    }

    public static int lastHidden() {
        return lastHidden;
    }
}
//?}
