package org.j4work.collections.benchmarks.jmh.map;

import java.util.Iterator;
import java.util.PrimitiveIterator;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import org.j4work.collections.chm.primitive.map.IntDoubleConcurrentHashMap;
import org.j4work.function.IntDoubleConsumer;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/**
 * What it costs to add up every element of an int set, and every key and every value of an int-to-double map, through
 * the seven ways of visiting them: the primitive iterator in a {@code while (hasNext)} loop ({@code iterator}), the
 * {@code forEach} of the class adding into a field of this state ({@code forEach}), the spliterator that the set
 * itself hands out, traversed directly ({@code directSpliterator}), the spliterator of the stream of the collection
 * traversed directly ({@code spliterator}), the stream with a {@code forEach} and no summation stage
 * ({@code streamForEach}), the enhanced primitive stream summed ({@code stream}) and the same stream made parallel
 * ({@code parallelStream}). The method {@link #jdkSetSum} does the same for the key set of the JDK's
 * {@code ConcurrentHashMap} of boxed integers, as the measure of what the JDK's own collection pays for its stream.
 * Each benchmark method branches on a field set from {@code impl}, and nothing stands between the method and the
 * call. Only the set exposes its spliterator without a stream here (through {@link SpliteratorExposingIntSet}), so on
 * the maps and on the JDK's key set {@code directSpliterator} does what {@code spliterator} does. The
 * {@code spliterator} arm relies on a stream with no intermediate operation handing out the spliterator of its
 * source, so that the spliterator it traverses is the one the stream arms traverse. The contents are filled at
 * set-up and not modified during the run; the keys are the multiples of {@link #KEY_STEP}, and the value of the key of
 * index {@code i} is {@code i}, so that every sum is exact in a {@code double} whatever the order of the additions.
 *
 * <p>The {@code forEach} arm needs a place to add into: the fields {@link #total} and {@link #doubleTotal}, reset at
 * the start of the method and written by actions that capture only this state. They are not safe for several threads,
 * so the {@code forEach} arm is meant for one benchmark thread.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class PrimitiveStreamBenchmark {

    /**
     * Distance between two consecutive keys; odd, so that the keys are distinct and not consecutive even where the
     * product wraps around in an {@code int}.
     */
    static final int KEY_STEP = 7_919;

    private static final int ITERATOR = 0;
    private static final int FOR_EACH = 1;
    private static final int SPLITERATOR = 2;
    private static final int STREAM_FOR_EACH = 3;
    private static final int STREAM = 4;
    private static final int PARALLEL_STREAM = 5;
    private static final int DIRECT_SPLITERATOR = 6;

    @Param({"iterator", "forEach", "directSpliterator", "spliterator", "streamForEach", "stream", "parallelStream"})
    public String impl;

    @Param({"10000", "1000000"})
    public int size;

    SpliteratorExposingIntSet set;
    Set<Integer> jdkSet;
    IntDoubleConcurrentHashMap map;
    int arm;
    long total;
    double doubleTotal;
    IntConsumer addToTotal;
    IntDoubleConsumer addKeyToTotal;
    IntDoubleConsumer addValueToDoubleTotal;
    DoubleConsumer addDoubleToDoubleTotal;
    Consumer<Integer> addBoxedToTotal;

    @Setup
    public void setUp() {
        arm = switch (impl) {
            case "iterator" -> ITERATOR;
            case "forEach" -> FOR_EACH;
            case "spliterator" -> SPLITERATOR;
            case "streamForEach" -> STREAM_FOR_EACH;
            case "stream" -> STREAM;
            case "parallelStream" -> PARALLEL_STREAM;
            case "directSpliterator" -> DIRECT_SPLITERATOR;
            default -> throw new IllegalArgumentException("impl is " + impl
                    + ", expected iterator, forEach, directSpliterator, spliterator, streamForEach, stream or"
                    + " parallelStream");
        };
        set = new SpliteratorExposingIntSet(size);
        jdkSet = ConcurrentHashMap.newKeySet(size);
        map = new IntDoubleConcurrentHashMap(size);
        for (int index = 0; index < size; index++) {
            final int key = index * KEY_STEP;
            set.add(key);
            jdkSet.add(key);
            map.put(key, index);
        }
        addToTotal = element -> {
            total += element;
        };
        addKeyToTotal = (key, value) -> {
            total += key;
        };
        addValueToDoubleTotal = (key, value) -> {
            doubleTotal += value;
        };
        addDoubleToDoubleTotal = value -> {
            doubleTotal += value;
        };
        addBoxedToTotal = element -> {
            total += element;
        };
    }

    @Benchmark
    public long setSum() {
        if (arm == ITERATOR) {
            final PrimitiveIterator.OfInt iterator = set.iterator();
            long sum = 0;
            while (iterator.hasNext()) {
                sum += iterator.nextInt();
            }
            return sum;
        }
        if (arm == FOR_EACH) {
            total = 0;
            set.forEach(addToTotal);
            return total;
        }
        if (arm == DIRECT_SPLITERATOR) {
            total = 0;
            set.elementSpliterator().forEachRemaining(addToTotal);
            return total;
        }
        if (arm == SPLITERATOR) {
            total = 0;
            set.stream().spliterator().forEachRemaining(addToTotal);
            return total;
        }
        if (arm == STREAM_FOR_EACH) {
            total = 0;
            set.stream().forEach(addToTotal);
            return total;
        }
        if (arm == STREAM) {
            return set.stream().asLongStream().sum();
        }
        return set.stream().parallel().asLongStream().sum();
    }

    @Benchmark
    public long mapKeySum() {
        if (arm == ITERATOR) {
            final PrimitiveIterator.OfInt iterator = map.keyIterator();
            long sum = 0;
            while (iterator.hasNext()) {
                sum += iterator.nextInt();
            }
            return sum;
        }
        if (arm == FOR_EACH) {
            total = 0;
            map.forEach(addKeyToTotal);
            return total;
        }
        if (arm == SPLITERATOR || arm == DIRECT_SPLITERATOR) {
            total = 0;
            map.keyStream().spliterator().forEachRemaining(addToTotal);
            return total;
        }
        if (arm == STREAM_FOR_EACH) {
            total = 0;
            map.keyStream().forEach(addToTotal);
            return total;
        }
        if (arm == STREAM) {
            return map.keyStream().asLongStream().sum();
        }
        return map.keyStream().parallel().asLongStream().sum();
    }

    @Benchmark
    public double mapValueSum() {
        if (arm == ITERATOR) {
            final PrimitiveIterator.OfDouble iterator = map.valueIterator();
            double sum = 0;
            while (iterator.hasNext()) {
                sum += iterator.nextDouble();
            }
            return sum;
        }
        if (arm == FOR_EACH) {
            doubleTotal = 0;
            map.forEach(addValueToDoubleTotal);
            return doubleTotal;
        }
        if (arm == SPLITERATOR || arm == DIRECT_SPLITERATOR) {
            doubleTotal = 0;
            map.valueStream().spliterator().forEachRemaining(addDoubleToDoubleTotal);
            return doubleTotal;
        }
        if (arm == STREAM_FOR_EACH) {
            doubleTotal = 0;
            map.valueStream().forEach(addDoubleToDoubleTotal);
            return doubleTotal;
        }
        if (arm == STREAM) {
            return map.valueStream().sum();
        }
        return map.valueStream().parallel().sum();
    }

    @Benchmark
    public long jdkSetSum() {
        if (arm == ITERATOR) {
            final Iterator<Integer> iterator = jdkSet.iterator();
            long sum = 0;
            while (iterator.hasNext()) {
                sum += iterator.next();
            }
            return sum;
        }
        if (arm == FOR_EACH) {
            total = 0;
            jdkSet.forEach(addBoxedToTotal);
            return total;
        }
        if (arm == SPLITERATOR || arm == DIRECT_SPLITERATOR) {
            total = 0;
            jdkSet.spliterator().forEachRemaining(addBoxedToTotal);
            return total;
        }
        if (arm == STREAM_FOR_EACH) {
            total = 0;
            jdkSet.stream().forEach(addBoxedToTotal);
            return total;
        }
        if (arm == STREAM) {
            return jdkSet.stream().mapToLong(Integer::longValue).sum();
        }
        return jdkSet.parallelStream().mapToLong(Integer::longValue).sum();
    }
}
