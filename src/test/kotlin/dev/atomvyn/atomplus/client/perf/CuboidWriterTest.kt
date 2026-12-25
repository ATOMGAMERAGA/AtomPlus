package dev.atomvyn.atomplus.client.perf

//? if >= 26.2 && sodium {
import com.mojang.blaze3d.vertex.PoseStack
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter
import net.caffeinemc.mods.sodium.client.render.immediate.model.EntityRenderer
import net.caffeinemc.mods.sodium.client.render.immediate.model.ModelCuboid
import net.minecraft.core.Direction
import org.joml.Matrix4f
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.lwjgl.system.MemoryUtil
import java.lang.reflect.Proxy
import java.util.EnumSet
import java.util.Random

class CuboidWriterTest {
    private var captured = ByteArray(0)

    /** Stands in for Sodium's target buffer and keeps the bytes it is given. */
    private val target = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(VertexBufferWriter::class.java)) { _, method, args ->
        if (method.name.endsWith("push")) {
            captured = ByteArray(args[2] as Int * 36)
            MemoryUtil.memByteBuffer(args[1] as Long, captured.size).get(captured)
            null
        } else true
    } as VertexBufferWriter

    @Test
    fun `writes the same bytes as Sodium`() {
        assertTrue(CuboidWriter.AVAILABLE)
        val random = Random(7)
        val pointer = MemoryUtil.nmemAlloc(36L * 24)
        val directions = Direction.entries
        repeat(20_000) { round ->
            val faces = EnumSet.noneOf(Direction::class.java)
            directions.filterTo(faces) { round % 3 == 0 || random.nextInt(4) > 0 }
            if (faces.isEmpty()) faces.add(Direction.UP)
            fun f() = random.nextFloat() * 32 - 16
            val box = ModelCuboid(random.nextInt(64), random.nextInt(64), f(), f(), f(), f(), f(), f(), random.nextFloat(), random.nextFloat(), random.nextFloat(),
                random.nextBoolean(), 64f, 32f, faces)
            val stack = PoseStack()
            stack.translate(f(), f(), f())
            if (random.nextInt(4) > 0) stack.mulPose(Matrix4f().rotationXYZ(f(), f(), f()))
            when (random.nextInt(4)) {
                0 -> stack.scale(-1f, -1f, 1f)
                1 -> stack.scale(random.nextFloat() + 0.1f, random.nextFloat() + 0.1f, random.nextFloat() + 0.1f)
                2 -> stack.scale(0.9f, 0.9f, 0.9f)
            }
            val light = random.nextInt()
            val overlay = random.nextInt()
            val color = random.nextInt()

            EntityRenderer.renderCuboid(stack.last(), target, box, light, overlay, color)
            val end = CuboidWriter.write(pointer, box, stack.last(), light, overlay, color)

            assertEquals(captured.size.toLong(), end - pointer)
            val written = ByteArray(captured.size)
            MemoryUtil.memByteBuffer(pointer, written.size).get(written)
            assertArrayEquals(captured, written)
        }
        MemoryUtil.nmemFree(pointer)
    }
}
//?}
