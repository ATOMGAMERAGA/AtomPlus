package dev.atomvyn.atomplus.client.perf;

import java.util.Arrays;

/**
 * Remembers the descriptor sets written since the last submit by what they point at, so a draw whose bindings were already
 * used this submit rebinds the earlier set instead of allocating and writing an identical one.
 * Every handle in a key stays alive until the submit that used it completes, so keys can't go stale before {@link #clear()}.
 */
public final class DescriptorSetCache {
    private static final int MAX_SETS = 4096;
    // open addressing, at most half full
    private static final int TABLE_SIZE = MAX_SETS * 2;
    private static final int MASK = TABLE_SIZE - 1;

    private final int[] table = new int[TABLE_SIZE];
    private final int[] stamps = new int[TABLE_SIZE];
    private int stamp = 1;

    private int count;
    private int[] starts = new int[256];
    private int[] hashes = new int[256];
    private long[] sets = new long[256];
    private long[] keys = new long[4096];
    private int keysEnd;

    private long[] key = new long[64];
    private int keyLength;
    private int hash;

    public void begin(long layout) {
        this.key[0] = layout;
        this.keyLength = 1;
    }

    public void add(long first, long second, long third) {
        int length = this.keyLength;
        if (length + 3 > this.key.length) {
            this.key = Arrays.copyOf(this.key, this.key.length * 2);
        }
        this.key[length] = first;
        this.key[length + 1] = second;
        this.key[length + 2] = third;
        this.keyLength = length + 3;
    }

    /** One of the three values passed to the {@code index}th {@link #add} since {@link #begin}. */
    public long value(int index, int part) {
        return this.key[1 + index * 3 + part];
    }

    /** The set stored for the current key since the last {@link #clear}, or 0. */
    public long find() {
        long mixed = 0L;
        for (int i = 0; i < this.keyLength; i++) {
            mixed = (mixed ^ this.key[i]) * 0x9E3779B97F4A7C15L;
            mixed ^= mixed >>> 32;
        }
        int hash = this.hash = (int) mixed;
        for (int slot = hash & MASK; this.stamps[slot] == this.stamp; slot = slot + 1 & MASK) {
            int entry = this.table[slot];
            if (this.hashes[entry] == hash && this.matches(entry)) {
                return this.sets[entry];
            }
        }
        return 0L;
    }

    /** Stores {@code set} for the key of the {@link #find} that just missed. */
    public void store(long set) {
        int entry = this.count;
        if (entry == MAX_SETS) {
            return;
        }
        if (entry == this.sets.length) {
            int size = entry * 2;
            this.starts = Arrays.copyOf(this.starts, size);
            this.hashes = Arrays.copyOf(this.hashes, size);
            this.sets = Arrays.copyOf(this.sets, size);
        }
        int start = this.keysEnd;
        int end = start + this.keyLength;
        if (end > this.keys.length) {
            this.keys = Arrays.copyOf(this.keys, Math.max(end, this.keys.length * 2));
        }
        System.arraycopy(this.key, 0, this.keys, start, this.keyLength);
        this.keysEnd = end;
        this.starts[entry] = start;
        this.hashes[entry] = this.hash;
        this.sets[entry] = set;
        this.count = entry + 1;

        int slot = this.hash & MASK;
        while (this.stamps[slot] == this.stamp) {
            slot = slot + 1 & MASK;
        }
        this.stamps[slot] = this.stamp;
        this.table[slot] = entry;
    }

    public void clear() {
        if (this.count == 0) {
            return;
        }
        this.count = 0;
        this.keysEnd = 0;
        if (++this.stamp == 0) {
            Arrays.fill(this.stamps, 0);
            this.stamp = 1;
        }
    }

    private boolean matches(int entry) {
        int start = this.starts[entry];
        int end = entry + 1 == this.count ? this.keysEnd : this.starts[entry + 1];
        return Arrays.equals(this.keys, start, end, this.key, 0, this.keyLength);
    }
}
