package org.j4work.collections.benchmarks.subject;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import sun.misc.Unsafe;

/**
 * Reads object fields without {@code setAccessible} on them, so that no {@code --add-opens} is ever needed: field
 * offsets and reads go through {@code sun.misc.Unsafe} (module {@code jdk.unsupported}, which is open), the same way
 * JOL itself reads the object graph. Used by the graph walker (all reference fields) and by the slot counters (the
 * table field of a hash container, to count slots).
 */
public final class RawFields {

    private static final Unsafe UNSAFE = loadUnsafe();
    private static final long SECONDARY_SEED_OFFSET = secondarySeedOffset();
    private static final long PRIMARY_SEED_OFFSET = primarySeedOffset();

    private RawFields() {
    }

    private static Unsafe loadUnsafe() {
        try {
            final Field field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            return (Unsafe) field.get(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("sun.misc.Unsafe is required to read object fields, but not available",
                    failure);
        }
    }

    private static long secondarySeedOffset() {
        try {
            return UNSAFE.objectFieldOffset(Thread.class.getDeclaredField("threadLocalRandomSecondarySeed"));
        } catch (NoSuchFieldException failure) {
            throw new IllegalStateException("java.lang.Thread has no threadLocalRandomSecondarySeed field, which "
                    + "this JDK 21 generator uses to make skip-list measurements reproducible", failure);
        }
    }

    private static long primarySeedOffset() {
        try {
            return UNSAFE.objectFieldOffset(Thread.class.getDeclaredField("threadLocalRandomSeed"));
        } catch (NoSuchFieldException failure) {
            throw new IllegalStateException("java.lang.Thread has no threadLocalRandomSeed field, which this JDK 21 "
                    + "generator uses to make primitive skip-list measurements reproducible", failure);
        }
    }

    /**
     * Sets the calling thread's secondary random seed, from which {@code ConcurrentSkipListMap} draws the coin flips
     * that decide its index levels. A fixed seed makes the structure built by a fixed sequence of insertions, and so
     * its measured size, the same on every run.
     */
    public static void pinSecondaryRandomSeed(int seed) {
        UNSAFE.putInt(Thread.currentThread(), SECONDARY_SEED_OFFSET, seed);
    }

    /**
     * Sets the calling thread's primary random seed ({@code Thread.threadLocalRandomSeed}), from which
     * {@code ThreadLocalRandom.current().nextInt()} and {@code nextLong()} draw: the primitive skip lists take the
     * heights of their index towers from that sequence, where {@code ConcurrentSkipListMap} takes them from the
     * secondary seed. A fixed seed makes the structure built by a fixed sequence of insertions, and so its measured
     * size, the same on every run. The thread's generator is initialised first, because its first use would
     * otherwise replace the pinned seed with a random one.
     */
    public static void pinPrimaryRandomSeed(long seed) {
        ThreadLocalRandom.current();
        UNSAFE.putLong(Thread.currentThread(), PRIMARY_SEED_OFFSET, seed);
    }

    /**
     * Offsets of every non-static reference field of the class and its superclasses.
     */
    public static long[] referenceOffsets(Class<?> type) {
        final List<Long> offsets = new ArrayList<>();
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (isInstanceReference(field)) {
                    offsets.add(UNSAFE.objectFieldOffset(field));
                }
            }
        }
        final long[] result = new long[offsets.size()];
        for (int index = 0; index < result.length; index++) {
            result[index] = offsets.get(index);
        }
        return result;
    }

    private static boolean isInstanceReference(Field field) {
        if (Modifier.isStatic(field.getModifiers())) {
            return false;
        }
        return !field.getType().isPrimitive();
    }

    /**
     * The reference stored at the offset of the object.
     */
    public static Object readAt(Object owner, long offset) {
        return UNSAFE.getObject(owner, offset);
    }

    /**
     * The reference held by the named field (searched up the class hierarchy), or null.
     */
    public static Object readField(Object owner, String name) {
        for (Class<?> current = owner.getClass(); current != null; current = current.getSuperclass()) {
            final Object value = readDeclared(owner, current, name);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private static Object readDeclared(Object owner, Class<?> declaring, String name) {
        try {
            final Field field = declaring.getDeclaredField(name);
            return UNSAFE.getObject(owner, UNSAFE.objectFieldOffset(field));
        } catch (NoSuchFieldException absent) {
            return null;
        }
    }
}
