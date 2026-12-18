package org.j4work.collections.benchmarks.subject;

import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongObjectConcurrentHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import org.jctools.maps.NonBlockingHashMapLong;

/**
 * One arm of the int-keyed map comparison, as three functions over a map it owns (get, put, size) and the map
 * itself ({@code root}, for the footprint report).
 *
 * <p>The six built-in arms: {@code primitive} (the generated int map), {@code primitiveLong} and {@code jdkLong} (the
 * generated long map and its boxed reference, driven with widened int keys), {@code jdk} (the JDK
 * {@code ConcurrentHashMap<Integer, Integer>}; the key is boxed at every call, which is what its user pays),
 * {@code fastutil} (Int2ObjectOpenHashMap, not concurrent: one thread only, the floor) and {@code jctools}
 * (NonBlockingHashMapLong, concurrent, long keys). Every arm stores the same pre-boxed {@code Integer} values.
 *
 * <p>Another module on the class path may add arms through an {@link IntMapArmProvider}; a name that is not built in
 * is looked up there.
 */
public record IntMapArm(IntFunction<Integer> lookup, IntPut store, IntSupplier count, Object root) {

    /**
     * The names that {@link #create} builds itself; a provider may not supply one of them.
     */
    static final Set<String> BUILT_IN_NAMES = Set.of(
            "primitive", "primitiveLong", "jdkLong", "jdk", "fastutil", "jctools");

    public static IntMapArm create(String impl, int initialCapacity) {
        return switch (impl) {
            case "primitive" -> primitive(initialCapacity);
            case "primitiveLong" -> primitiveLong(initialCapacity);
            case "jdkLong" -> jdkLong(initialCapacity);
            case "jdk" -> jdk(initialCapacity);
            case "fastutil" -> fastutil(initialCapacity);
            case "jctools" -> jctools(initialCapacity);
            default -> fromProvider(impl, initialCapacity);
        };
    }

    private static IntMapArm fromProvider(String impl, int initialCapacity) {
        final Optional<IntFunction<IntMapArm>> factory = IntMapArmProviders.factory(impl);
        if (factory.isEmpty()) {
            throw new IllegalArgumentException("unknown impl: " + impl);
        }
        return factory.get().apply(initialCapacity);
    }

    private static IntMapArm primitive(int initialCapacity) {
        final IntObjectConcurrentHashMap<Integer> map = new IntObjectConcurrentHashMap<>(initialCapacity);
        return new IntMapArm(map::get, map::put, map::size, map);
    }

    /**
     * The generated long-keyed map, driven with int keys widened to long (small non-negative keys hash as the int).
     */
    private static IntMapArm primitiveLong(int initialCapacity) {
        final LongObjectConcurrentHashMap<Integer> map = new LongObjectConcurrentHashMap<>(initialCapacity);
        return new IntMapArm(key -> map.get(key), (key, value) -> map.put(key, value), map::size, map);
    }

    /**
     * The boxed JDK map keyed by Long, the reference of {@code primitiveLong}.
     */
    private static IntMapArm jdkLong(int initialCapacity) {
        final ConcurrentHashMap<Long, Integer> map = new ConcurrentHashMap<>(initialCapacity);
        return new IntMapArm(key -> map.get((long) key), (key, value) -> map.put((long) key, value), map::size, map);
    }

    private static IntMapArm jdk(int initialCapacity) {
        final ConcurrentHashMap<Integer, Integer> map = new ConcurrentHashMap<>(initialCapacity);
        return new IntMapArm(key -> map.get(key), (key, value) -> map.put(key, value), map::size, map);
    }

    private static IntMapArm fastutil(int initialCapacity) {
        final Int2ObjectOpenHashMap<Integer> map = new Int2ObjectOpenHashMap<>(initialCapacity);
        return new IntMapArm(map::get, map::put, map::size, map);
    }

    private static IntMapArm jctools(int initialCapacity) {
        final NonBlockingHashMapLong<Integer> map = new NonBlockingHashMapLong<>(initialCapacity);
        return new IntMapArm(map::get, map::put, map::size, map);
    }
}
