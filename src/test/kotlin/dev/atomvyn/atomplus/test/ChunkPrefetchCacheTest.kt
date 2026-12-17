package dev.atomvyn.atomplus.test

import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import dev.atomvyn.atomplus.client.perf.ChunkPrefetchCache

class ChunkPrefetchCacheTest {
    private class Chunk : ChunkPrefetchCache {
        var list: Array<Any>? = null
        var generation = 0
        override fun `atomplus$storedPrefetch`() = list
        override fun `atomplus$prefetchGeneration`() = generation
        override fun `atomplus$setPrefetch`(cullables: Array<Any>?, generation: Int) {
            list = cullables
            this.generation = generation
        }
    }

    @Test
    fun `a list only survives while its chunk and generation are unchanged`() {
        val chunk = Chunk()
        val list = arrayOf<Any>("chest")
        assertNull(chunk.`atomplus$prefetch`(1))
        chunk.`atomplus$setPrefetch`(list, 1)
        assertSame(list, chunk.`atomplus$prefetch`(1))
        assertNull(chunk.`atomplus$prefetch`(2))
        chunk.`atomplus$invalidatePrefetch`()
        assertNull(chunk.`atomplus$prefetch`(1))
    }
}
