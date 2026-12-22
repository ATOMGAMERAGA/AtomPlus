package dev.atomvyn.atomplus.test

//? if >= 26.4 {
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.ByteBufferBuilder
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.QuadInstance
import com.mojang.blaze3d.vertex.VertexFormat
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import dev.atomvyn.atomplus.client.perf.CubeMesh
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.builders.UVPair
import net.minecraft.client.resources.model.geometry.BakedQuad
import net.minecraft.core.Direction
import net.minecraft.util.ARGB
import org.joml.Quaternionf
import org.joml.Vector3f
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.lwjgl.system.MemoryUtil
import java.nio.ByteBuffer
import java.util.EnumSet
import java.util.Random

class CubeMeshTest {
    private val random = Random(7)
    private val scratch = CubeMesh.Scratch()

    private fun float(range: Float) = (random.nextFloat() - 0.5f) * 2f * range

    private fun pose(): PoseStack.Pose {
        val stack = PoseStack()
        stack.translate(float(100f), float(100f), float(100f))
        stack.rotate(Quaternionf().rotationZYX(float(4f), float(4f), float(4f)))
        // Uneven scales make the pose normalize its normals
        if (random.nextBoolean()) stack.scale(float(2f), float(2f), float(2f)) else stack.scale(-1f, -1f, 1f)
        return stack.last()
    }

    private fun cube(): ModelPart.Cube {
        val faces = EnumSet.noneOf(Direction::class.java)
        Direction.entries.filterTo(faces) { random.nextInt(5) > 0 }
        fun grow() = if (random.nextBoolean()) 0f else random.nextFloat()
        return ModelPart.Cube(
            random.nextInt(64), random.nextInt(64), float(16f), float(16f), float(16f),
            random.nextInt(12).toFloat(), random.nextInt(12).toFloat(), random.nextInt(12).toFloat(),
            grow(), grow(), grow(), random.nextBoolean(), 64f, 32f, faces
        )
    }

    /** Vanilla's bytes, with the padding after the normal cleared. */
    private fun vanilla(format: VertexFormat, vertices: Int, write: (BufferBuilder) -> Unit): ByteArray {
        ByteBufferBuilder(1 shl 14).use { memory ->
            val builder = BufferBuilder(memory, PrimitiveTopology.QUADS, format)
            write(builder)
            builder.buildOrThrow().use { mesh ->
                val bytes = ByteArray(vertices * format.vertexSize)
                val buffer: ByteBuffer = mesh.vertexBuffer()
                assertEquals(bytes.size, buffer.remaining())
                buffer.get(bytes)
                if (format == DefaultVertexFormat.ENTITY) for (v in 0 until vertices) bytes[v * 36 + 35] = 0
                return bytes
            }
        }
    }

    private fun direct(size: Int, write: (Long) -> Unit): ByteArray {
        val memory = MemoryUtil.memAlloc(size)
        try {
            write(MemoryUtil.memAddress(memory))
            return ByteArray(size).also { memory.get(it) }
        } finally {
            MemoryUtil.memFree(memory)
        }
    }

    /** Only the light emission is read; the sprite and render types need a running client. */
    private fun material(lightEmission: Int): BakedQuad.MaterialInfo =
        BakedQuad.MaterialInfo::class.java.declaredConstructors.single { it.parameterCount == 8 }
            .newInstance(null, null, null, null, null, -1, null, lightEmission) as BakedQuad.MaterialInfo

    @Test
    fun `cubes are written as vanilla writes them`() {
        assertTrue(CubeMesh.SUPPORTED)
        repeat(5_000) {
            val cube = cube()
            val mesh = CubeMesh.of(cube.polygons)
            assertNotNull(mesh)
            if (mesh.vertices() == 0) return@repeat
            val pose = pose()
            val light = random.nextInt()
            val overlay = random.nextInt()
            val color = random.nextInt()
            val expected = vanilla(DefaultVertexFormat.ENTITY, mesh.vertices()) { builder ->
                val v = Vector3f()
                for (polygon in cube.polygons) {
                    val normal = pose.transformNormal(polygon.normal(), Vector3f())
                    for (vertex in polygon.vertices()) {
                        pose.pose().transformPosition(vertex.worldX(), vertex.worldY(), vertex.worldZ(), v)
                        builder.addVertex(v.x, v.y, v.z, color, vertex.u(), vertex.v(), overlay, light, normal.x, normal.y, normal.z)
                    }
                }
            }
            val actual = direct(mesh.vertices() * CubeMesh.ENTITY_STRIDE) { mesh.write(it, pose, light, overlay, color, scratch) }
            assertEquals(expected.toList(), actual.toList())
        }
    }

    @Test
    fun `a mesh is only used for the polygons it was made from`() {
        val cube = ModelPart.Cube(0, 0, 0f, 0f, 0f, 4f, 4f, 4f, 0f, 0f, 0f, false, 64f, 32f, EnumSet.allOf(Direction::class.java))
        val mesh = CubeMesh.of(cube.polygons)
        assertTrue(mesh.matches(cube.polygons))
        val saved = cube.polygons[2]
        cube.polygons[2] = cube.polygons[3]
        assertFalse(mesh.matches(cube.polygons))
        cube.polygons[2] = saved
        assertTrue(mesh.matches(cube.polygons))
        assertFalse(mesh.matches(cube.polygons.copyOf(5).requireNoNulls()))
    }

    @Test
    fun `quads are written as vanilla writes them`() {
        repeat(5_000) {
            val material = material(if (random.nextBoolean()) 0 else random.nextInt(16))
            fun corner() = Vector3f(float(2f), float(2f), float(2f))
            fun uv() = UVPair.pack(random.nextFloat(), random.nextFloat())
            val quad = BakedQuad(corner(), corner(), corner(), corner(), uv(), uv(), uv(), uv(), Direction.entries[random.nextInt(6)], material)
            val instance = QuadInstance()
            instance.setColor(random.nextInt())
            instance.setOverlayCoords(random.nextInt())
            for (v in 0 until 4) {
                instance.setBrightness(v, random.nextInt(256).toShort())
                instance.setLightCoords(v, random.nextInt(16) shl 4 or (random.nextInt(16) shl 20))
            }
            val pose = pose()
            for (format in listOf(DefaultVertexFormat.ENTITY, DefaultVertexFormat.BLOCK)) {
                val expected = vanilla(format, 4) { builder ->
                    val normal = pose.transformNormal(quad.direction().unitVec3f, Vector3f())
                    for (v in 0 until 4) {
                        val color = ARGB.scaleRGB(instance.color, instance.getBrightness(v).toInt())
                        val light = instance.getLightCoordsWithEmission(v, material.lightEmission())
                        val p = pose.pose().transformPosition(quad.position(v), Vector3f())
                        builder.addVertex(p.x, p.y, p.z, color, UVPair.unpackU(quad.packedUV(v)), UVPair.unpackV(quad.packedUV(v)), instance.overlayCoords(), light, normal.x, normal.y, normal.z)
                    }
                }
                val actual = direct(4 * format.vertexSize) { CubeMesh.writeQuad(it, format == DefaultVertexFormat.ENTITY, pose, quad, instance, scratch) }
                assertEquals(expected.toList(), actual.toList())
            }
        }
    }
}
//?}
