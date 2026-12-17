package dev.atomvyn.atomplus.client.perf;

public interface ChunkPrefetchCache {
    Object[] atomplus$storedPrefetch();

    int atomplus$prefetchGeneration();

    void atomplus$setPrefetch(Object[] cullables, int generation);

    default Object[] atomplus$prefetch(int generation) {
        return generation == this.atomplus$prefetchGeneration() ? this.atomplus$storedPrefetch() : null;
    }

    default void atomplus$invalidatePrefetch() {
        this.atomplus$setPrefetch(null, 0);
    }
}
