package dev.atomvyn.atomplus.client.perf;

import java.util.AbstractQueue;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * A read-only run of particles inside a shared array, standing in for a particle group's queue.
 * The class check happens in {@link #iterator()}, so the thread that extracts the slice also pays for loading it.
 */
public final class ParticleSlice extends AbstractQueue<Object> {
    /** Thrown when a slice holds a particle that isn't vanilla's, before any particle of the slice was handed out. */
    public static final class ForeignParticle extends RuntimeException {
        static final ForeignParticle INSTANCE = new ForeignParticle();

        private ForeignParticle() {
            super("Particle class from another mod", null, false, false);
        }
    }

    private Object[] array = new Object[0];
    private int from, to;

    public void set(Object[] array, int from, int to) {
        this.array = array;
        this.from = from;
        this.to = to;
    }

    @Override
    public Iterator<Object> iterator() {
        Object[] array = this.array;
        int from = this.from, to = this.to;
        if (from >= to)
            return Collections.emptyIterator();
        Class<?> last = null;
        for (int i = from; i < to; i++) {
            Class<?> type = array[i].getClass();
            if (type != last) {
                if (!ParticleParallelExtract.vanilla(type))
                    throw ForeignParticle.INSTANCE;
                last = type;
            }
        }
        return new Iterator<>() {
            private int next = from;

            @Override
            public boolean hasNext() {
                return this.next < to;
            }

            @Override
            public Object next() {
                if (this.next >= to)
                    throw new NoSuchElementException();
                return array[this.next++];
            }
        };
    }

    @Override
    public int size() {
        return this.to - this.from;
    }

    @Override
    public void clear() {
        this.set(new Object[0], 0, 0);
    }

    @Override
    public Object peek() {
        return this.from < this.to ? this.array[this.from] : null;
    }

    @Override
    public boolean offer(Object particle) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object poll() {
        throw new UnsupportedOperationException();
    }
}
