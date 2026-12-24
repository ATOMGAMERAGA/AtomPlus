package dev.atomvyn.atomplus.client.perf

import net.minecraft.core.BlockPos
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class ParticleSliceTest {
    // Any vanilla class will do, the slice only looks at the name
    private val particles = Array<Any?>(10) { BlockPos(it, 0, 0) }

    @Test
    fun `slices cover every particle once and in order`() {
        val seen = ArrayList<Any?>()
        for (start in 0 until 10 step 3) {
            val slice = ParticleSlice()
            slice.set(particles, start, minOf(start + 3, 10))
            seen.addAll(slice)
        }
        assertEquals(particles.toList(), seen)
    }

    @Test
    fun `empty slice`() {
        val slice = ParticleSlice()
        slice.set(particles, 10, 10)
        assertEquals(0, slice.size)
        assertEquals(false, slice.iterator().hasNext())
    }

    @Test
    fun `another mod's class is refused before anything is handed out`() {
        particles[5] = this
        val slice = ParticleSlice()
        slice.set(particles, 3, 8)
        assertThrows(ParticleSlice.ForeignParticle::class.java) { slice.iterator() }
        slice.set(particles, 6, 10)
        assertEquals(4, slice.toList().size)
    }
}
