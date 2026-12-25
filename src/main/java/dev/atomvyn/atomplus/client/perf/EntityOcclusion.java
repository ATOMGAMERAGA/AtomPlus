package dev.atomvyn.atomplus.client.perf;

//? if >= 26.2 && sodium {
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.compat.Mods;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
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
            parallax = OcclusionCuller.parallax(cameraX, cameraY, cameraZ, OcclusionCuller.EYE_SLACK);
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
        // Text displays can be set to show through walls, and a hook out of sight still has its line in view
        if (!extracting || entity instanceof Display || entity instanceof FishingHook)
            return false;

        candidates++;

        if (!ready)
            return false;

        // Between two ticks an entity is drawn on its way from the last position
        double backX = entity.xOld - entity.getX();
        double backY = entity.yOld - entity.getY();
        double backZ = entity.zOld - entity.getZ();

        if (!OcclusionCuller.isBoxHidden(box.minX + Math.min(backX, 0.0), box.minY + Math.min(backY, 0.0), box.minZ + Math.min(backZ, 0.0), box.maxX + Math.max(backX, 0.0), box.maxY + Math.max(backY, 0.0), box.maxZ + Math.max(backZ, 0.0), parallax))
            return false;

        // Outlines and name tags show through walls
        if (entity.shouldShowName() || Minecraft.getInstance().shouldEntityAppearGlowing(entity) || showsCustomModel(entity))
            return false;

        hidden++;

        return true;
    }

    // Resource packs give items models of any size, which servers use for furniture, hats and whole vehicles
    private static boolean showsCustomModel(Entity entity) {
        if (entity instanceof ItemFrame frame)
            return hasCustomModel(frame.getItem());

        if (entity instanceof ItemEntity item)
            return hasCustomModel(item.getItem());

        return entity instanceof LivingEntity living && (hasCustomModel(living.getItemBySlot(EquipmentSlot.HEAD)) || hasCustomModel(living.getMainHandItem()) || hasCustomModel(living.getOffhandItem()));
    }

    static boolean hasCustomModel(ItemStack stack) {
        return stack.hasNonDefault(DataComponents.CUSTOM_MODEL_DATA) || stack.hasNonDefault(DataComponents.ITEM_MODEL);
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
