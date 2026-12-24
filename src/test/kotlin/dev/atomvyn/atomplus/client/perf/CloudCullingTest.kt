package dev.atomvyn.atomplus.client.perf

//? if >= 26.2 {
import org.joml.Matrix4f
import org.joml.Vector4f
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.lwjgl.system.MemoryUtil
import java.util.Random

class CloudCullingTest {
    private val radius = 171

    private fun faces(random: Random) = buildList {
        repeat(20_000) {
            val x = random.nextInt(2 * radius + 1) - radius
            val z = random.nextInt(2 * radius + 1) - radius
            val flags = random.nextInt(6) or (random.nextInt(4) shl 4) or ((x and 1) shl 7) or ((z and 1) shl 6)
            add(Triple(x, z, flags))
        }
    }

    private fun onScreen(matrix: Matrix4f, face: Triple<Int, Int, Int>, offset: FloatArray): Boolean {
        for (corner in 0 until 8) {
            val v = matrix.transform(
                Vector4f(
                    (face.first + (corner and 1)) * 12f + offset[0],
                    (corner shr 1 and 1) * 4f + offset[1],
                    (face.second + (corner shr 2)) * 12f + offset[2],
                    1f,
                ),
            )
            if (v.w > 0 && v.x in -v.w..v.w && v.y in -v.w..v.w) return true
        }
        return false
    }

    @Test
    fun `keeps every face on screen in the original order and drops most others`() {
        val random = Random(26)
        val culling = CloudCulling()
        val faces = faces(random)
        val built = culling.scratch(faces.size * 3)
        faces.forEach { (x, z, flags) -> built.put((x shr 1).toByte()).put((z shr 1).toByte()).put(flags.toByte()) }
        culling.accept(built)
        val target = MemoryUtil.memAlloc(faces.size * 3 + 3)
        var kept = 0L

        repeat(60) { view ->
            val projection = Matrix4f().perspective(Math.toRadians(30.0 + random.nextInt(80)).toFloat(), 1.78f, 0.05f, 4000f, true)
            val modelView = Matrix4f().rotateX((random.nextFloat() - 0.5f) * 3).rotateY(random.nextFloat() * 6.28f)
            val offset = floatArrayOf(-random.nextFloat() * 12, random.nextFloat() * 300 - 100, -random.nextFloat() * 12)
            culling.view(projection, modelView, offset[0], offset[1], offset[2])
            target.clear().put(0, 77).position(3)
            culling.write(target)
            assertFalse(culling.missesVisible())

            val written = (1 until target.position() / 3).map { Triple(target.get(it * 3), target.get(it * 3 + 1), target.get(it * 3 + 2)) }
            val matrix = Matrix4f(projection).mul(modelView)
            var at = 0
            for (face in faces) {
                val bytes = Triple((face.first shr 1).toByte(), (face.second shr 1).toByte(), face.third.toByte())
                if (at < written.size && written[at] == bytes) at++
                else assertFalse(onScreen(matrix, face, offset), "view $view dropped $face")
            }
            assertEquals(written.size, at)
            assertEquals(77, target.get(0))
            kept += written.size
        }
        assertTrue(kept < 60L * faces.size * 45 / 100, "kept $kept")

        culling.view(Matrix4f().perspective(1.2f, 1.78f, 0.05f, 4000f, true), Matrix4f(), 0f, 100f, 0f)
        target.clear()
        culling.write(target)
        culling.view(Matrix4f().perspective(1.2f, 1.78f, 0.05f, 4000f, true), Matrix4f().rotateY(3.1f), 0f, 100f, 0f)
        assertTrue(culling.missesVisible())
        MemoryUtil.memFree(target)
        culling.close()
    }
}
//?}
