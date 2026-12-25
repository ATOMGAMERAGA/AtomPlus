package dev.atomvyn.atomplus.client.perf

//? if >= 26.2 && sodium {
import org.joml.Matrix4f
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.Random
import kotlin.math.sqrt

class EntityOcclusionTest {
    private fun field(name: String) = OcclusionCuller::class.java.getDeclaredField(name).apply { isAccessible = true }

    private val matrix = field("TESTED_MATRIX").get(null) as FloatArray
    private val depth = field("TESTED_DEPTH").get(null) as FloatArray
    private val buildPyramid = OcclusionCuller::class.java.getDeclaredMethod("buildPyramid").apply { isAccessible = true }

    private class Wall(val minX: Double, val maxX: Double, val minY: Double, val maxY: Double, val distance: Double)

    private fun draw(wall: Wall) {
        val plane = ((-matrix[10] * wall.distance + matrix[14]) / (-matrix[11] * wall.distance + matrix[15])).toFloat()

        for (row in 0 until OcclusionDepth.HEIGHT) for (column in 0 until OcclusionDepth.WIDTH) {
            // The capture keeps the farthest depth of each pixel, so a partly covered pixel stays open
            val covered = (0..1).all { dx ->
                (0..1).all { dy ->
                    val x = ((column + dx) * 2.0 / OcclusionDepth.WIDTH - 1.0) / matrix[0] * wall.distance
                    val y = ((row + dy) * 2.0 / OcclusionDepth.HEIGHT - 1.0) / matrix[5] * wall.distance
                    x in wall.minX..wall.maxX && y in wall.minY..wall.maxY
                }
            }
            depth[row * OcclusionDepth.WIDTH + column] = if (covered) plane else 0f
        }
    }

    private fun hiddenFrom(eye: DoubleArray, box: DoubleArray, wall: Wall) = (0 until 8).all { corner ->
        val x = box[if (corner and 1 == 0) 0 else 3]
        val y = box[if (corner and 2 == 0) 1 else 4]
        val z = box[if (corner and 4 == 0) 2 else 5]
        val along = (-wall.distance - eye[2]) / (z - eye[2])
        val hitX = eye[0] + (x - eye[0]) * along
        val hitY = eye[1] + (y - eye[1]) * along
        along in 0.0..1.0 && hitX in wall.minX..wall.maxX && hitY in wall.minY..wall.maxY
    }

    @Test
    fun `a box reported hidden stays behind the wall for every eye position the test allows`() {
        Matrix4f().perspective(Math.toRadians(70.0).toFloat(), 16f / 9f, 0.05f, 1000f, true).get(matrix)
        for (column in 0 until 16 step 4) matrix[column + 2] = matrix[column + 3] - matrix[column + 2]

        val random = Random(26)
        var hidden = 0
        var trulyHidden = 0

        repeat(60) {
            val distance = 1.5 + random.nextDouble() * 12
            val wall = Wall(-distance * random.nextDouble() * 1.2, distance * random.nextDouble() * 1.2, -distance * random.nextDouble() * 0.7, distance * random.nextDouble() * 0.7, distance)
            draw(wall)
            buildPyramid.invoke(null)

            repeat(400) {
                val move = DoubleArray(3) { random.nextGaussian() }
                val scale = random.nextDouble() * 0.4 / sqrt(move.sumOf { it * it })
                val camera = DoubleArray(3) { move[it] * scale }
                // Bobbing: the real eye can be up to the slack away from the camera position
                val bob = DoubleArray(3) { random.nextGaussian() }
                val bobScale = OcclusionCuller.EYE_SLACK / sqrt(bob.sumOf { it * it })
                val eye = DoubleArray(3) { camera[it] + bob[it] * bobScale }
                val z = -distance - 0.6 - random.nextDouble() * 40
                val x = (random.nextDouble() - 0.5) * -z * 1.6
                val y = (random.nextDouble() - 0.5) * -z
                val box = doubleArrayOf(x - 0.8, y - 0.5, z - 0.8, x + 0.8, y + 2.3, z + 0.5)

                if (hiddenFrom(eye, box, wall)) trulyHidden++

                if (OcclusionCuller.canTestBoxes(camera[0], camera[1], camera[2]) &&
                    OcclusionCuller.isBoxHidden(box[0], box[1], box[2], box[3], box[4], box[5], OcclusionCuller.parallax(camera[0], camera[1], camera[2], 0.1))
                ) {
                    hidden++
                    assertTrue(hiddenFrom(eye, box, wall), "box at $x,$y,$z reported hidden but visible past the wall at $distance")
                }
            }
        }

        assertTrue(hidden > 200, "only $hidden of $trulyHidden hidden boxes found")
        println("hidden $hidden of $trulyHidden")
    }

    @Test
    fun `a section reported hidden stays behind the wall until the next test`() {
        Matrix4f().perspective(Math.toRadians(70.0).toFloat(), 16f / 9f, 0.05f, 1000f, true).get(matrix)
        for (column in 0 until 16 step 4) matrix[column + 2] = matrix[column + 3] - matrix[column + 2]

        val isBoxOccluded = OcclusionCuller::class.java.getDeclaredMethod(
            "isBoxOccluded", Float::class.java, Float::class.java, Float::class.java, Int::class.java
        ).apply { isAccessible = true }
        val random = Random(27)
        var hidden = 0

        repeat(80) {
            val distance = 1.5 + random.nextDouble() * 20
            val wall = Wall(-distance * random.nextDouble() * 1.2, distance * random.nextDouble() * 1.2, -distance * random.nextDouble() * 0.7, distance * random.nextDouble() * 0.7, distance)
            draw(wall)
            (field("CORNER_SIZES").get(null) as IntArray).fill(0)
            field("movedTolerance").setDouble(null, 0.03 + random.nextDouble() * 0.47)
            buildPyramid.invoke(null)
            val reach = OcclusionCuller::class.java.getDeclaredMethod("stepReach").apply { isAccessible = true }.invoke(null) as Double

            repeat(400) {
                val z = -distance - 17 - random.nextDouble() * 200
                val x = (random.nextDouble() - 0.5) * -z * 2
                val y = (random.nextDouble() - 0.5) * -z
                if (!(isBoxOccluded.invoke(null, x.toFloat(), y.toFloat(), z.toFloat(), SectionBounds.FULL) as Boolean)) return@repeat
                hidden++
                val box = doubleArrayOf(x, y, z, x + 16, y + 16, z + 16)
                repeat(20) {
                    val move = DoubleArray(3) { random.nextGaussian() }
                    val scale = reach / sqrt(move.sumOf { it * it })
                    assertTrue(hiddenFrom(DoubleArray(3) { move[it] * scale }, box, wall), "section at $x,$y,$z comes out from behind the wall at $distance")
                }
            }
        }

        assertTrue(hidden > 200, "only $hidden sections hidden")
    }
}
//?}
