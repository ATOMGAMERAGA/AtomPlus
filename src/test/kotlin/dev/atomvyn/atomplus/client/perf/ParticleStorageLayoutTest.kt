package dev.atomvyn.atomplus.client.perf

//? if >= 26.1 {
import net.minecraft.client.renderer.state.level.QuadParticleRenderState
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ParticleStorageLayoutTest {
    @Suppress("unused")
    private class StorageWithModData {
        val capacity = 0
        val floatValues = FloatArray(0)
        val intValues = IntArray(0)
        val currentParticleIndex = 0
        val `iris$particleIds` = IntArray(0)
    }

    @Test
    fun `slices are only joined while the storage has no data from another mod`() {
        val vanilla = Class.forName(QuadParticleRenderState::class.java.name + "\$Storage", false, javaClass.classLoader)

        assertTrue(ParticleParallelExtract.hasOnlyVanillaFields(vanilla))
        assertFalse(ParticleParallelExtract.hasOnlyVanillaFields(StorageWithModData::class.java))
    }
}
//?}
