package org.j4work.collections.benchmarks.subject;

import org.j4work.collections.measurement.format.UnsupportedOperations;
import org.j4work.collections.chm.primitive.map.IntIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongLongConcurrentHashMap;
import org.j4work.function.IntIntToIntFunction;
import org.j4work.function.LongLongToLongFunction;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import java.util.function.IntBinaryOperator;
import java.util.function.IntSupplier;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import org.eclipse.collections.api.block.function.primitive.IntToIntFunction;
import org.eclipse.collections.impl.map.mutable.primitive.IntIntHashMap;
import org.jctools.maps.NonBlockingHashMapLong;

/**
 * One arm of the primitive-valued map comparison, as four functions over a map it owns: {@code lookup} (the value, or
 * {@link #ABSENT}), {@code store} (put, returning the previous value or {@link #ABSENT}), {@code increment} (the
 * counter: add one to the value of the key, creating it, returning the new value) and {@code count}.
 *
 * <p>Five more functions are the steady-state operations on a present key, each the same logical work in every arm:
 * {@code removeThenPut} (remove the key, put the same key and value back; returns the removed value),
 * {@code replace} (unconditional replace; returns the previous value), {@code replaceIfEqual} (replace the value
 * {@code expected} by a new one, reporting whether it did), {@code compute} (compute a new value from the old one, the
 * old value plus one; returns it) and {@code merge} (merge the value 1 with the sum; returns the new value). A function
 * is {@code null} when the arm's library has no such operation with the same meaning and an unboxed method for it:
 * the arm does not run that operation, and {@link UnsupportedOperations#MAP} says which. A library
 * whose user holds boxes (the JDK, JCTools) has the operations over boxes and is driven through them.
 *
 * <p>In every arm {@code removeThenPut} puts back through the same method as {@code store}. The benchmark fills the
 * map through {@code store}, so the JIT compiles that method during the fill and afterwards calls that copy from the
 * measured loop without inlining it; a put that the fill never ran would be compiled into the measured loop afresh,
 * and an arm that measured one would be ahead of the others for that reason alone.
 *
 * <p>Every arm is driven with primitives. The arms whose user holds boxes (the JDK, JCTools) box the key and the value
 * at every call, which is what their user pays; the primitive maps take the primitives. The arms:
 * {@code jdk} ({@code ConcurrentHashMap<Integer, Integer>}), {@code j4work} ({@link IntIntConcurrentHashMap}),
 * {@code fastutil} ({@code Int2IntOpenHashMap}) and {@code eclipse} ({@code IntIntHashMap}), neither of which is
 * thread-safe: one thread only, the floor; {@code jdkLong} ({@code ConcurrentHashMap<Long, Long>}), {@code j4workLong}
 * ({@link LongLongConcurrentHashMap}) and {@code jctoolsLong} ({@code NonBlockingHashMapLong<Long>}: long keys, boxed
 * values, the one concurrent third-party arm). The int-keyed arms take the int key; the long-keyed arms take the same
 * keys widened to long, as the int-keyed map suite does.
 *
 * <p>Another module on the class path may add arms through a {@link PrimitiveMapArmProvider}; a name that is not built
 * in is looked up there.
 */
public record PrimitiveMapArm(LongUnaryOperator lookup, LongBinaryOperator store, LongUnaryOperator increment,
        LongBinaryOperator removeThenPut, LongBinaryOperator replace, ConditionalReplace replaceIfEqual,
        LongUnaryOperator compute, LongUnaryOperator merge, IntSupplier count, Object root) {

    /**
     * What a lookup or a put returns when the key is absent: below every stored value (the values are indexes).
     */
    public static final long ABSENT = -1;

    /**
     * The names that {@link #create} builds itself; a provider may not supply one of them.
     */
    static final Set<String> BUILT_IN_NAMES = Set.of(
            "jdk", "j4work", "fastutil", "eclipse", "jdkLong", "j4workLong", "jctoolsLong");

    private static final BiFunction<Integer, Integer, Integer> BOXED_INT_PLUS_ONE = (key, value) -> value + 1;
    private static final BiFunction<Long, Long, Long> BOXED_LONG_PLUS_ONE = (key, value) -> value + 1;
    private static final IntIntToIntFunction INT_PLUS_ONE = (key, value) -> value + 1;
    private static final LongLongToLongFunction LONG_PLUS_ONE = (key, value) -> value + 1;
    private static final IntToIntFunction ECLIPSE_PLUS_ONE = value -> value + 1;
    private static final IntBinaryOperator INT_SUM = Integer::sum;

    /**
     * Whether the arm runs the operation: an operation name of the paired run, such as {@code replace}.
     */
    boolean supports(String operation) {
        return switch (operation) {
            case "removeThenPut" -> removeThenPut != null;
            case "replace" -> replace != null;
            case "replaceIfEqual" -> replaceIfEqual != null;
            case "compute" -> compute != null;
            case "merge" -> merge != null;
            default -> throw new IllegalArgumentException("not a steady-state operation: " + operation);
        };
    }

    public static PrimitiveMapArm create(String impl, int initialCapacity) {
        return switch (impl) {
            case "jdk" -> jdk(initialCapacity);
            case "j4work" -> j4work(initialCapacity);
            case "fastutil" -> fastutil(initialCapacity);
            case "eclipse" -> eclipse(initialCapacity);
            case "jdkLong" -> jdkLong(initialCapacity);
            case "j4workLong" -> j4workLong(initialCapacity);
            case "jctoolsLong" -> jctoolsLong(initialCapacity);
            default -> fromProvider(impl, initialCapacity);
        };
    }

    private static PrimitiveMapArm fromProvider(String impl, int initialCapacity) {
        final Optional<IntFunction<PrimitiveMapArm>> factory = PrimitiveMapArmProviders.factory(impl);
        if (factory.isEmpty()) {
            throw new IllegalArgumentException("unknown impl: " + impl);
        }
        return factory.get().apply(initialCapacity);
    }

    private static PrimitiveMapArm jdk(int initialCapacity) {
        final ConcurrentHashMap<Integer, Integer> map = new ConcurrentHashMap<>(initialCapacity);
        return new PrimitiveMapArm(
                key -> {
                    final Integer found = map.get((int) key);
                    return found == null ? ABSENT : found;
                },
                (key, value) -> {
                    final Integer previous = map.put((int) key, (int) value);
                    return previous == null ? ABSENT : previous;
                },
                key -> map.merge((int) key, 1, Integer::sum),
                (key, value) -> {
                    final Integer removed = map.remove((int) key);
                    map.put((int) key, (int) value);
                    return removed == null ? ABSENT : removed;
                },
                (key, value) -> {
                    final Integer previous = map.replace((int) key, (int) value);
                    return previous == null ? ABSENT : previous;
                },
                (key, expected, replacement) -> map.replace((int) key, (int) expected, (int) replacement),
                key -> map.compute((int) key, BOXED_INT_PLUS_ONE),
                key -> map.merge((int) key, 1, Integer::sum), map::size, map);
    }

    private static PrimitiveMapArm j4work(int initialCapacity) {
        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap(initialCapacity);
        return new PrimitiveMapArm(
                key -> map.getOrDefault((int) key, (int) ABSENT),
                (key, value) -> map.putOrDefault((int) key, (int) value, (int) ABSENT),
                key -> map.addAndGet((int) key, 1),
                (key, value) -> {
                    final int removed = map.removeOrDefault((int) key, (int) ABSENT);
                    map.putOrDefault((int) key, (int) value, (int) ABSENT); // the put of the fill, see the class
                    return removed;
                },
                (key, value) -> map.replaceOrDefault((int) key, (int) value, (int) ABSENT),
                (key, expected, replacement) -> map.replace((int) key, (int) expected, (int) replacement),
                key -> map.compute((int) key, (int) ABSENT, INT_PLUS_ONE),
                key -> map.merge((int) key, 1, Integer::sum), map::size, map);
    }

    private static PrimitiveMapArm fastutil(int initialCapacity) {
        final Int2IntOpenHashMap map = new Int2IntOpenHashMap(initialCapacity);
        map.defaultReturnValue((int) ABSENT);
        return new PrimitiveMapArm(
                key -> map.get((int) key),
                (key, value) -> map.put((int) key, (int) value),
                key -> map.addTo((int) key, 1) + 1,
                (key, value) -> {
                    final int removed = map.remove((int) key);
                    map.put((int) key, (int) value);
                    return removed;
                },
                (key, value) -> map.replace((int) key, (int) value),
                (key, expected, replacement) -> map.replace((int) key, (int) expected, (int) replacement),
                null, // compute: fastutil's compute takes boxed values only
                key -> map.mergeInt((int) key, 1, INT_SUM), map::size, map);
    }

    private static PrimitiveMapArm eclipse(int initialCapacity) {
        final IntIntHashMap map = new IntIntHashMap(initialCapacity);
        return new PrimitiveMapArm(
                key -> map.getIfAbsent((int) key, (int) ABSENT),
                (key, value) -> {
                    final int previous = map.getIfAbsent((int) key, (int) ABSENT);
                    map.put((int) key, (int) value);
                    return previous;
                },
                key -> map.addToValue((int) key, 1),
                (key, value) -> {
                    final int removed = map.removeKeyIfAbsent((int) key, (int) ABSENT);
                    map.put((int) key, (int) value);
                    return removed;
                },
                null, // replace: Eclipse's map has no replace
                null, // replaceIfEqual: no conditional replace either
                key -> map.updateValue((int) key, (int) ABSENT, ECLIPSE_PLUS_ONE),
                null, // merge: no merge
                map::size, map);
    }

    private static PrimitiveMapArm jdkLong(int initialCapacity) {
        final ConcurrentHashMap<Long, Long> map = new ConcurrentHashMap<>(initialCapacity);
        return new PrimitiveMapArm(
                key -> {
                    final Long found = map.get(key);
                    return found == null ? ABSENT : found;
                },
                (key, value) -> {
                    final Long previous = map.put(key, value);
                    return previous == null ? ABSENT : previous;
                },
                key -> map.merge(key, 1L, Long::sum),
                (key, value) -> {
                    final Long removed = map.remove(key);
                    map.put(key, value);
                    return removed == null ? ABSENT : removed;
                },
                (key, value) -> {
                    final Long previous = map.replace(key, value);
                    return previous == null ? ABSENT : previous;
                },
                (key, expected, replacement) -> map.replace(key, expected, replacement),
                key -> map.compute(key, BOXED_LONG_PLUS_ONE),
                key -> map.merge(key, 1L, Long::sum), map::size, map);
    }

    private static PrimitiveMapArm j4workLong(int initialCapacity) {
        final LongLongConcurrentHashMap map = new LongLongConcurrentHashMap(initialCapacity);
        return new PrimitiveMapArm(
                key -> map.getOrDefault(key, ABSENT),
                (key, value) -> map.putOrDefault(key, value, ABSENT),
                key -> map.addAndGet(key, 1),
                (key, value) -> {
                    final long removed = map.removeOrDefault(key, ABSENT);
                    map.putOrDefault(key, value, ABSENT); // the put of the fill, see the class
                    return removed;
                },
                (key, value) -> map.replaceOrDefault(key, value, ABSENT),
                (key, expected, replacement) -> map.replace(key, expected, replacement),
                key -> map.compute(key, ABSENT, LONG_PLUS_ONE),
                key -> map.merge(key, 1, Long::sum), map::size, map);
    }

    private static PrimitiveMapArm jctoolsLong(int initialCapacity) {
        final NonBlockingHashMapLong<Long> map = new NonBlockingHashMapLong<>(initialCapacity);
        return new PrimitiveMapArm(
                key -> {
                    final Long found = map.get(key);
                    return found == null ? ABSENT : found;
                },
                (key, value) -> {
                    final Long previous = map.put(key, Long.valueOf(value));
                    return previous == null ? ABSENT : previous;
                },
                key -> map.merge(key, 1L, Long::sum),
                (key, value) -> {
                    final Long removed = map.remove(key);
                    map.put(key, Long.valueOf(value));
                    return removed == null ? ABSENT : removed;
                },
                (key, value) -> {
                    final Long previous = map.replace(key, Long.valueOf(value));
                    return previous == null ? ABSENT : previous;
                },
                null, // replaceIfEqual: its replace(key, expected, new) compares the expected value by identity, so a
                      // boxed expected value does not match the stored box and the call reports false
                key -> map.compute(key, BOXED_LONG_PLUS_ONE),
                key -> map.merge(key, 1L, Long::sum), map::size, map);
    }
}
