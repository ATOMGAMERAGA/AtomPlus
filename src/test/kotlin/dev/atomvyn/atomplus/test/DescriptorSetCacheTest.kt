package dev.atomvyn.atomplus.test

import dev.atomvyn.atomplus.client.perf.DescriptorSetCache
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.Random

class DescriptorSetCacheTest {
    private fun DescriptorSetCache.key(layout: Long, vararg values: Long) {
        begin(layout)
        for (i in values.indices step 3) add(values[i], values[i + 1], values[i + 2])
    }

    @Test
    fun `finds sets by layout and every bound value`() {
        val cache = DescriptorSetCache()
        cache.key(1, 10, 0, 256, 20, 30, 0)
        assertEquals(0, cache.find())
        cache.store(100)
        cache.key(1, 10, 0, 256, 20, 30, 0)
        assertEquals(100, cache.find())

        val misses = listOf(
            { cache.key(2, 10, 0, 256, 20, 30, 0) },
            { cache.key(1, 10, 256, 256, 20, 30, 0) },
            { cache.key(1, 10, 0, 256, 20, 31, 0) },
            { cache.key(1, 10, 0, 256) },
            { cache.key(1, 10, 0, 256, 20, 30, 0, 0, 0, 0) },
        )
        for (miss in misses) {
            miss()
            assertEquals(0, cache.find())
        }
    }

    @Test
    fun `clear forgets every set`() {
        val cache = DescriptorSetCache()
        cache.key(1, 1, 2, 3)
        cache.find()
        cache.store(5)
        cache.clear()
        cache.key(1, 1, 2, 3)
        assertEquals(0, cache.find())
        cache.store(6)
        cache.key(1, 1, 2, 3)
        assertEquals(6, cache.find())
    }

    @Test
    fun `matches a map across growth, clears and the size limit`() {
        val random = Random(7)
        val cache = DescriptorSetCache()
        var nextSet = 1L
        repeat(4) {
            val expected = HashMap<List<Long>, Long>()
            repeat(20_000) {
                val values = LongArray(3 * (1 + random.nextInt(4))) { random.nextInt(9).toLong() }
                val layout = 1L + random.nextInt(3)
                val key = listOf(layout) + values.toList()
                cache.key(layout, *values)
                val found = cache.find()
                assertEquals(expected[key] ?: 0L, found)
                if (found == 0L) {
                    val set = nextSet++
                    cache.store(set)
                    if (expected.size < 4096) expected[key] = set
                }
            }
            cache.clear()
        }
    }
}
