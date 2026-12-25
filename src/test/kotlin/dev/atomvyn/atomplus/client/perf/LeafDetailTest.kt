package dev.atomvyn.atomplus.client.perf

//? if >= 26.2 {
import net.minecraft.core.BlockPos
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class LeafDetailTest {
    private fun rebuilds(distance: Float, current: Int) = LeafDetail.needsRebuild(distance * distance, current)

    @AfterEach
    fun reset() = LeafDetail.setView(1080, 70)

    @Test
    fun `sections change detail at different distances going out and coming in`() {
        LeafDetail.setView(1080, 70)
        assertFalse(rebuilds(56f, LeafDetail.NEAR))
        assertTrue(rebuilds(65f, LeafDetail.NEAR))
        assertFalse(rebuilds(56f, LeafDetail.FAR))
        assertTrue(rebuilds(47f, LeafDetail.FAR))
        assertFalse(rebuilds(500f, LeafDetail.NO_LEAVES))
    }

    @Test
    fun `higher windows keep near leaves further out`() {
        LeafDetail.setView(2160, 70)
        assertFalse(rebuilds(111f, LeafDetail.NEAR))
        assertTrue(rebuilds(113f, LeafDetail.NEAR))
        LeafDetail.setView(240, 70)
        assertTrue(rebuilds(65f, LeafDetail.NEAR))
        assertFalse(rebuilds(63f, LeafDetail.NEAR))
    }

    @Test
    fun `a narrow field of view keeps near leaves further out`() {
        LeafDetail.setView(1080, 45)
        assertFalse(rebuilds(90f, LeafDetail.NEAR))
        LeafDetail.setView(1080, 30)
        assertFalse(rebuilds(127f, LeafDetail.NEAR))
        assertTrue(rebuilds(129f, LeafDetail.NEAR))
        LeafDetail.setView(1080, 110)
        assertTrue(rebuilds(65f, LeafDetail.NEAR))
        assertFalse(rebuilds(63f, LeafDetail.NEAR))
    }

    @Test
    fun `every section that can still change is checked`() {
        for (height in listOf(0, 720, 1080, 1440, 2160, 8000)) {
            LeafDetail.setView(height, 70)
            // centre of the first section beyond the radius, with the camera at the near edge of its own
            val nearest = LeafDetail.checkRadius() * 16 + 8f
            assertTrue(LeafDetail.far(nearest * nearest, LeafDetail.NEAR))
        }
    }

    @Test
    fun `faces on a section border stay`() {
        assertTrue(LeafDetail.sameSection(BlockPos(-2, 5, 5), BlockPos(-1, 5, 5)))
        assertFalse(LeafDetail.sameSection(BlockPos(-1, 5, 5), BlockPos(0, 5, 5)))
        assertFalse(LeafDetail.sameSection(BlockPos(5, 15, 5), BlockPos(5, 16, 5)))
    }
}
//?}
