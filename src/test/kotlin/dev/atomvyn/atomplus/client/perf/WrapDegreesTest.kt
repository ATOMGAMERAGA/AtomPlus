package dev.atomvyn.atomplus.client.perf

import java.util.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

class WrapDegreesTest {
    private fun vanilla(angle: Float): Float {
        var r = angle % 360.0f
        if (r >= 180.0f) r -= 360.0f
        if (r < -180.0f) r += 360.0f
        return r
    }

    private fun vanilla(angle: Double): Double {
        var r = angle % 360.0
        if (r >= 180.0) r -= 360.0
        if (r < -180.0) r += 360.0
        return r
    }

    private fun check(angle: Float) {
        if (WrapDegrees.covers(angle)) assertEquals(vanilla(angle).toRawBits(), WrapDegrees.wrap(angle).toRawBits(), "float $angle")
    }

    private fun check(angle: Double) {
        if (WrapDegrees.covers(angle)) assertEquals(vanilla(angle).toRawBits(), WrapDegrees.wrap(angle).toRawBits(), "double $angle")
    }

    @Test
    fun `same bits as vanilla around every boundary`() {
        for (turn in -8..8) {
            val f = turn * 180.0f
            var up = f
            var down = f
            repeat(50) {
                check(up); check(down)
                up = Math.nextUp(up); down = Math.nextDown(down)
            }
            var dup = turn * 180.0
            var ddown = dup
            repeat(50) {
                check(dup); check(ddown)
                dup = Math.nextUp(dup); ddown = Math.nextDown(ddown)
            }
        }
        for (f in floatArrayOf(-0.0f, 0.0f, Float.MIN_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY)) check(f)
        for (d in doubleArrayOf(-0.0, 0.0, Double.MIN_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)) check(d)
    }

    @Test
    fun `leaves unusual angles to vanilla`() {
        for (angle in doubleArrayOf(-360.0, 540.0, 1e9, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)) {
            assertFalse(WrapDegrees.covers(angle))
            assertFalse(WrapDegrees.covers(angle.toFloat()))
        }
    }

    @Test
    fun `same bits as vanilla for random angles`() {
        val random = Random(1)
        repeat(2_000_000) {
            check((random.nextFloat() - 0.5f) * 1500.0f)
            check((random.nextDouble() - 0.5) * 1500.0)
            check(Float.fromBits(random.nextInt()))
        }
    }
}
