package dev.atomvyn.atomplus.client.perf;

/**
 * {@code Mth.wrapDegrees} without the remainder for angles less than one turn out of range, which is nearly all of them.
 * The JVM has no instruction for a float remainder and calls into the C library, once per interpolated angle.
 * Every result has the same bits as vanilla's.
 */
public final class WrapDegrees {
    private WrapDegrees() {
    }

    public static float wrap(float angle) {
        if (angle >= -180.0F) {
            if (angle < 180.0F)
                return angle;
            if (angle < 540.0F)
                return angle - 360.0F;
        } else if (angle > -360.0F) {
            return angle + 360.0F;
        }

        float wrapped = angle % 360.0F;
        if (wrapped >= 180.0F)
            wrapped -= 360.0F;
        if (wrapped < -180.0F)
            wrapped += 360.0F;
        return wrapped;
    }

    public static double wrap(double angle) {
        if (angle >= -180.0) {
            if (angle < 180.0)
                return angle;
            if (angle < 540.0)
                return angle - 360.0;
        } else if (angle > -360.0) {
            return angle + 360.0;
        }

        double wrapped = angle % 360.0;
        if (wrapped >= 180.0)
            wrapped -= 360.0;
        if (wrapped < -180.0)
            wrapped += 360.0;
        return wrapped;
    }
}
