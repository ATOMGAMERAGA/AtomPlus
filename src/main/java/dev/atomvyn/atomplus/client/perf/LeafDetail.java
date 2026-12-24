package dev.atomvyn.atomplus.client.perf;

//? if >= 26.2 {
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import net.minecraft.core.BlockPos;

/**
 * Leaves have most of their faces between each other, seen only through the holes in the texture. Far away, where those
 * holes are smaller than a pixel, leaves are drawn without holes and without the faces between them.
 */
public final class LeafDetail {
    /** A mesh without leaves looks the same either way. */
    public static final int NO_LEAVES = 0;
    public static final int NEAR = 1;
    public static final int FAR = 2;

    /** Where one of a block's 16 texels is about as large as a pixel, with the default field of view on 1080 lines. */
    private static final float DISTANCE_AT_1080 = 48.0F;
    private static final float MAX_DISTANCE = 112.0F;
    /** Sections only change to far leaves this much further out, so walking back and forth does not mesh them each time. */
    private static final float MARGIN = 16.0F;

    /** Written on the render thread, read by the meshing threads. */
    private static volatile float distance = DISTANCE_AT_1080;

    /** What a section was last meshed with. */
    public interface Section {
        int atomplus$leafDetail();

        void atomplus$setLeafDetail(int detail);
    }

    /** The block mesher, which reports whether it met leaves since the last call to begin. */
    public interface Mesher {
        void atomplus$beginLeaves(boolean far);

        int atomplus$endLeaves();

        /** Called for each block of leaves; whether to draw it without holes. */
        boolean atomplus$solidLeaves();
    }

    private LeafDetail() {
    }

    /** A narrow field of view magnifies the holes just as a tall window does. */
    public static void setView(int height, int fieldOfView) {
        double zoom = Math.tan(Math.toRadians(35.0)) / Math.tan(Math.toRadians(fieldOfView * 0.5));
        distance = Math.clamp((float) (DISTANCE_AT_1080 * height / 1080.0F * zoom), DISTANCE_AT_1080, MAX_DISTANCE);
    }

    /** How many sections from the camera a section can still have to change. */
    public static int checkRadius() {
        return (int) Math.ceil((distance + MARGIN) / 16.0F) + 1;
    }

    /** Whether a section at this squared distance is meshed with far leaves, given what it has now. */
    public static boolean far(float squaredDistance, int current) {
        if (!AtomPlusToggles.distantLeaves)
            return false;
        float limit = current == FAR ? distance : distance + MARGIN;
        return squaredDistance > limit * limit;
    }

    public static boolean needsRebuild(float squaredDistance, int current) {
        return current != NO_LEAVES && far(squaredDistance, current) != (current == FAR);
    }

    /** Faces on a section border stay, since the section behind them may have leaves with holes. */
    public static boolean sameSection(BlockPos pos, BlockPos neighborPos) {
        return pos.getX() >> 4 == neighborPos.getX() >> 4 && pos.getY() >> 4 == neighborPos.getY() >> 4 && pos.getZ() >> 4 == neighborPos.getZ() >> 4;
    }
}
//?}
