package dev.atomvyn.atomplus.client.perf;

//? if >= 26.4 {
import com.mojang.renderpearl.backend.vulkan.Destroyable;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanUtils;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkDescriptorPoolCreateInfo;
import org.lwjgl.vulkan.VkDescriptorPoolSize;
import org.lwjgl.vulkan.VkDescriptorSetAllocateInfo;

import java.nio.LongBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Hands a pipeline the descriptor sets it used in finished submits, to be written again. Vanilla allocates every set anew
 * and resets the whole pool afterwards, which makes the driver build and take apart hundreds of sets per frame.
 */
public final class DescriptorSetRecycler {
    /** A pipeline's sets that no submit uses any more. Each pipeline has its own set layout, so sets never move between them. */
    public static final class FreeSets {
        // pairs of set and the pool it came from
        private final LongArrayList sets = new LongArrayList();
        private DescriptorSetRecycler recycler;
        private boolean closed;

        /** Frees the sets with the pipeline; those still in use follow when their submit completes. */
        public void close() {
            this.closed = true;
            for (int i = 0; i < this.sets.size(); i += 2) {
                this.recycler.free(this.sets.getLong(i), this.sets.getLong(i + 1));
            }
            this.sets.clear();
        }
    }

    public interface Owner {
        FreeSets atomplus$freeSets();
    }

    private static final int SETS_PER_POOL = 1024;

    private final VulkanDevice device;
    private final LongArrayList pools = new LongArrayList();
    private final ArrayDeque<Used> spare = new ArrayDeque<>();
    private Used used = new Used();
    private boolean destroyed;

    public DescriptorSetRecycler(VulkanDevice device) {
        this.device = device;
    }

    public long acquire(FreeSets owner, long layout) {
        LongArrayList free = owner.sets;
        long set, pool;
        if (free.isEmpty()) {
            pool = this.pools.isEmpty() ? 0L : this.pools.getLong(this.pools.size() - 1);
            set = pool == 0L ? 0L : this.allocate(pool, layout);
            // Pools get sets back only when a pipeline closes, so an older one having room again is rare but worth a look.
            for (int i = this.pools.size() - 2; set == 0L && i >= 0; i--) {
                set = this.allocate(pool = this.pools.getLong(i), layout);
            }
            if (set == 0L) {
                this.pools.add(pool = this.createPool());
                set = this.allocate(pool, layout);
                if (set == 0L)
                    throw new IllegalStateException("Failed to allocate descriptor set from new pool");
            }
        } else {
            pool = free.popLong();
            set = free.popLong();
        }
        owner.recycler = this;
        this.used.owners.add(owner);
        this.used.sets.add(set);
        this.used.sets.add(pool);
        return set;
    }

    /** What to destroy once the current submit completes, which only returns its sets, or null if it used none. */
    public Destroyable endSubmit() {
        Used ended = this.used;
        if (ended.owners.isEmpty())
            return null;
        Used next = this.spare.poll();
        this.used = next == null ? new Used() : next;
        return ended;
    }

    /** Takes every set with it, whichever pipeline still has some. */
    public void destroy() {
        this.destroyed = true;
        for (int i = 0; i < this.pools.size(); i++) {
            VK10.vkDestroyDescriptorPool(this.device.vkDevice(), this.pools.getLong(i), null);
        }
        this.pools.clear();
    }

    private final class Used implements Destroyable {
        final List<FreeSets> owners = new ArrayList<>();
        final LongArrayList sets = new LongArrayList();

        @Override
        public void destroy() {
            for (int i = 0; i < this.owners.size(); i++) {
                FreeSets owner = this.owners.get(i);
                long set = this.sets.getLong(i * 2), pool = this.sets.getLong(i * 2 + 1);
                if (owner.closed) {
                    DescriptorSetRecycler.this.free(set, pool);
                } else {
                    owner.sets.add(set);
                    owner.sets.add(pool);
                }
            }
            this.owners.clear();
            this.sets.clear();
            DescriptorSetRecycler.this.spare.add(this);
        }
    }

    private void free(long set, long pool) {
        if (!this.destroyed) {
            VK10.vkFreeDescriptorSets(this.device.vkDevice(), pool, set);
        }
    }

    private long allocate(long pool, long layout) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkDescriptorSetAllocateInfo info = VkDescriptorSetAllocateInfo.calloc(stack).sType$Default().descriptorPool(pool).pSetLayouts(stack.longs(layout));
            LongBuffer set = stack.callocLong(1);
            int result = VK10.vkAllocateDescriptorSets(this.device.vkDevice(), info, set);
            // VK_ERROR_FRAGMENTED_POOL and VK_ERROR_OUT_OF_POOL_MEMORY
            if (result == VK10.VK_ERROR_FRAGMENTED_POOL || result == -1000069000)
                return 0L;
            VulkanUtils.crashIfFailure(this.device, result, "Failed to allocate descriptor set");
            return set.get(0);
        }
    }

    private long createPool() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkDescriptorPoolSize.Buffer sizes = VkDescriptorPoolSize.calloc(4, stack);
            sizes.get(0).type(VK10.VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER).descriptorCount(4 * SETS_PER_POOL);
            sizes.get(1).type(VK10.VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).descriptorCount(4 * SETS_PER_POOL);
            sizes.get(2).type(VK10.VK_DESCRIPTOR_TYPE_UNIFORM_TEXEL_BUFFER).descriptorCount(SETS_PER_POOL);
            sizes.get(3).type(VK10.VK_DESCRIPTOR_TYPE_INPUT_ATTACHMENT).descriptorCount(SETS_PER_POOL / 4);
            VkDescriptorPoolCreateInfo info = VkDescriptorPoolCreateInfo.calloc(stack).sType$Default()
                    .flags(VK10.VK_DESCRIPTOR_POOL_CREATE_FREE_DESCRIPTOR_SET_BIT).maxSets(SETS_PER_POOL).pPoolSizes(sizes);
            LongBuffer pool = stack.callocLong(1);
            VulkanUtils.crashIfFailure(this.device, VK10.vkCreateDescriptorPool(this.device.vkDevice(), info, null, pool), "Failed to create descriptor pool");
            return pool.get(0);
        }
    }
}
//?}
