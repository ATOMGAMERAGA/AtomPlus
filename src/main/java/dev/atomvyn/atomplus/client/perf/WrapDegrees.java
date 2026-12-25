package dev.atomvyn.atomplus.client.perf;

/**
 * {@code Mth.wrapDegrees} without the remainder for angles less than one turn out of range, which is nearly all of them.
 * The JVM has no instruction for a float remainder and calls into the C library, once per interpolated angle.
 * Every result has the same bits as vanilla's.
 */
public final class WrapDegrees {
    private WrapDegrees() {
    }

    /** Whether {@link #wrap(float)} covers this angle. False for NaN. */
    public static boolean covers(float angle) {
        return angle > -360.0F && angle < 540.0F;
    }

    public static boolean covers(double angle) {
        return angle > -360.0 && angle < 540.0;
    }

    public static float wrap(float angle) {
        return angle < -180.0F ? angle + 360.0F : angle < 180.0F ? angle : angle - 360.0F;
    }

    public static double wrap(double angle) {
        return angle < -180.0 ? angle + 360.0 : angle < 180.0 ? angle : angle - 360.0;
    }
}
