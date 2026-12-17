package dev.atomvyn.atomplus.test

import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.phys.AABB
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import dev.atomvyn.atomplus.client.perf.BlockEntityCullBox

class BlockEntityCullBoxTest {
    private class DefaultBounds

    private class OwnBounds {
        @Suppress("unused")
        fun getRenderBoundingBox(blockEntity: BlockEntity): AABB = throw UnsupportedOperationException()
    }

    @Test
    fun `only the default box is fixed`() {
        assertTrue(BlockEntityCullBox.fixedBounds(DefaultBounds::class.java))
        assertFalse(BlockEntityCullBox.fixedBounds(OwnBounds::class.java))
    }

    @Test
    fun `a box does not outlive its reload`() {
        val holder = object : BlockEntityCullBox {
            var box: AABB? = null
            var epoch = 0
            override fun `atomplus$storedCullBox`() = box
            override fun `atomplus$cullBoxEpoch`() = epoch
            override fun `atomplus$setCullBox`(box: AABB?, rendererEpoch: Int) {
                this.box = box
                epoch = rendererEpoch
            }
        }
        val box = AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0)
        assertNull(holder.`atomplus$cullBox`(1))
        holder.`atomplus$setCullBox`(box, 1)
        assertSame(box, holder.`atomplus$cullBox`(1))
        assertNull(holder.`atomplus$cullBox`(2))
    }
}
