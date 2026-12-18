package org.j4work.collections.primitive.stream;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ObjIntConsumer;
import java.util.function.ObjLongConsumer;
import java.util.function.Supplier;
import java.util.stream.BaseStream;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * The three {@link PrimitiveStreamKit}s, one per primitive type, written out with the types of that primitive.
 */
class PrimitiveStreamKits {

    private PrimitiveStreamKits() {
    }

    /**
     * Returns the kits of int, long and double, in that order.
     */
    static List<PrimitiveStreamKit> all() {
        return List.of(intKit(), longKit(), doubleKit());
    }

    private static PrimitiveStreamKit intKit() {
        return new PrimitiveStreamKit("int", EnhancedIntStream.class,
                () -> IntStream.of(5, 3, 8, 3, 1, 9, 2), () -> IntStream.rangeClosed(1, 10_000),
                stream -> EnhancedIntStream.of((IntStream) stream), intIntermediates(), intTerminals(),
                stream -> collectIntsThreeArguments((IntStream) stream),
                stream -> ((EnhancedIntStream) stream).collect(intCollector()),
                PrimitiveStreamKits::intParts, intNullPartCalls(),
                stream -> ((EnhancedIntStream) stream).collect((IntCollector<Object>) null),
                () -> EnhancedIntStream.of(null), PrimitiveStreamKits::intConcurrentFlags,
                intNullConcurrentPartCalls(), PrimitiveStreamKits::intCountedCollect);
    }

    private static StreamCase intCase(String name, Class<?> resultType,
            Function<IntStream, BaseStream<?, ?>> operation) {
        return new StreamCase(name, resultType, stream -> operation.apply((IntStream) stream));
    }

    private static TerminalCase intTerminal(String name, Function<IntStream, Object> operation) {
        return new TerminalCase(name, stream -> operation.apply((IntStream) stream));
    }

    private static List<StreamCase> intIntermediates() {
        final Class<?> own = EnhancedIntStream.class;
        return List.of(
                intCase("filter", own, stream -> stream.filter(value -> value > 2)),
                intCase("map", own, stream -> stream.map(value -> value * 2)),
                intCase("flatMap", own, stream -> stream.flatMap(value -> IntStream.of(value, value))),
                intCase("mapMulti", own, stream -> stream.mapMulti((value, sink) -> {
                    sink.accept(value);
                    sink.accept(-value);
                })),
                intCase("distinct", own, stream -> stream.distinct()),
                intCase("sorted", own, stream -> stream.sorted()),
                intCase("peek", own, stream -> stream.peek(value -> { })),
                intCase("limit", own, stream -> stream.limit(3)),
                intCase("skip", own, stream -> stream.skip(2)),
                intCase("takeWhile", own, stream -> stream.takeWhile(value -> value > 1)),
                intCase("dropWhile", own, stream -> stream.dropWhile(value -> value > 1)),
                intCase("sequential", own, stream -> stream.sequential()),
                intCase("parallel", own, stream -> stream.parallel()),
                intCase("unordered", own, stream -> stream.unordered()),
                intCase("onClose", own, stream -> stream.onClose(() -> { })),
                intCase("asLongStream", EnhancedLongStream.class, stream -> stream.asLongStream()),
                intCase("asDoubleStream", EnhancedDoubleStream.class, stream -> stream.asDoubleStream()),
                intCase("mapToLong", EnhancedLongStream.class, stream -> stream.mapToLong(value -> value * 10L)),
                intCase("mapToDouble", EnhancedDoubleStream.class, stream -> stream.mapToDouble(value -> value / 2.0)));
    }

    private static List<TerminalCase> intTerminals() {
        return List.of(
                intTerminal("sum", stream -> String.valueOf(stream.sum())),
                intTerminal("summaryStatistics", stream -> stream.summaryStatistics().toString()),
                intTerminal("toArray", stream -> Arrays.toString(stream.toArray())),
                intTerminal("collect", stream -> collectIntsThreeArguments(stream)),
                intTerminal("boxed", stream -> stream.boxed().toList()),
                intTerminal("reduce", stream -> stream.reduce(0, (left, right) -> left + right)),
                intTerminal("min", stream -> stream.min().toString()),
                intTerminal("average", stream -> stream.average().toString()),
                intTerminal("count", stream -> stream.count()));
    }

    private static List<Integer> collectIntsThreeArguments(IntStream stream) {
        return stream.collect(ArrayList::new, (list, value) -> list.add(value), (left, right) -> left.addAll(right));
    }

    private static IntCollector<List<Integer>> intCollector() {
        return IntCollector.of(ArrayList::new, (list, value) -> list.add(value),
                (left, right) -> left.addAll(right));
    }

    private static List<Object> intParts() {
        final Supplier<List<Integer>> supplier = ArrayList::new;
        final ObjIntConsumer<List<Integer>> accumulator = (list, value) -> list.add(value);
        final BiConsumer<List<Integer>, List<Integer>> combiner = (left, right) -> left.addAll(right);
        final IntCollector<List<Integer>> collector = IntCollector.of(supplier, accumulator, combiner);
        return List.of(supplier, accumulator, combiner, collector.supplier(), collector.accumulator(),
                collector.combiner());
    }

    private static Map<String, Runnable> intNullPartCalls() {
        final Supplier<List<Integer>> supplier = ArrayList::new;
        final ObjIntConsumer<List<Integer>> accumulator = (list, value) -> list.add(value);
        final BiConsumer<List<Integer>, List<Integer>> combiner = (left, right) -> left.addAll(right);
        return Map.of(
                "supplier", () -> IntCollector.of(null, accumulator, combiner),
                "accumulator", () -> IntCollector.of(supplier, null, combiner),
                "combiner", () -> IntCollector.of(supplier, accumulator, null));
    }

    private static List<Boolean> intConcurrentFlags() {
        final Supplier<List<Integer>> supplier = ArrayList::new;
        final ObjIntConsumer<List<Integer>> accumulator = (list, value) -> list.add(value);
        final BiConsumer<List<Integer>, List<Integer>> combiner = (left, right) -> left.addAll(right);
        return List.of(IntCollector.of(supplier, accumulator, combiner).concurrent(),
                IntCollector.ofConcurrent(supplier, accumulator, combiner).concurrent());
    }

    private static Map<String, Runnable> intNullConcurrentPartCalls() {
        final Supplier<List<Integer>> supplier = ArrayList::new;
        final ObjIntConsumer<List<Integer>> accumulator = (list, value) -> list.add(value);
        final BiConsumer<List<Integer>, List<Integer>> combiner = (left, right) -> left.addAll(right);
        return Map.of(
                "supplier", () -> IntCollector.ofConcurrent(null, accumulator, combiner),
                "accumulator", () -> IntCollector.ofConcurrent(supplier, null, combiner),
                "combiner", () -> IntCollector.ofConcurrent(supplier, accumulator, null));
    }

    private static List<Object> intCountedCollect(boolean concurrent, boolean parallel) {
        final AtomicInteger supplierCalls = new AtomicInteger();
        final AtomicInteger combinerCalls = new AtomicInteger();
        final Supplier<Queue<Integer>> supplier = () -> {
            supplierCalls.incrementAndGet();
            return new ConcurrentLinkedQueue<>();
        };
        final ObjIntConsumer<Queue<Integer>> accumulator = (queue, value) -> queue.add(value);
        final BiConsumer<Queue<Integer>, Queue<Integer>> combiner = (left, right) -> {
            combinerCalls.incrementAndGet();
            left.addAll(right);
        };
        final IntCollector<Queue<Integer>> collector = concurrent
                ? IntCollector.ofConcurrent(supplier, accumulator, combiner)
                : IntCollector.of(supplier, accumulator, combiner);
        final EnhancedIntStream stream = EnhancedIntStream.of(IntStream.rangeClosed(1, 10_000));
        final Queue<Integer> container = (parallel ? stream.parallel() : stream).collect(collector);
        return List.of(supplierCalls.get(), combinerCalls.get(), container.stream().sorted().toList());
    }

    private static PrimitiveStreamKit longKit() {
        return new PrimitiveStreamKit("long", EnhancedLongStream.class,
                () -> LongStream.of(5L, 3L, 8L, 3L, 1L, 9L, 2L), () -> LongStream.rangeClosed(1, 10_000),
                stream -> EnhancedLongStream.of((LongStream) stream), longIntermediates(), longTerminals(),
                stream -> collectLongsThreeArguments((LongStream) stream),
                stream -> ((EnhancedLongStream) stream).collect(longCollector()),
                PrimitiveStreamKits::longParts, longNullPartCalls(),
                stream -> ((EnhancedLongStream) stream).collect((LongCollector<Object>) null),
                () -> EnhancedLongStream.of(null), PrimitiveStreamKits::longConcurrentFlags,
                longNullConcurrentPartCalls(), PrimitiveStreamKits::longCountedCollect);
    }

    private static StreamCase longCase(String name, Class<?> resultType,
            Function<LongStream, BaseStream<?, ?>> operation) {
        return new StreamCase(name, resultType, stream -> operation.apply((LongStream) stream));
    }

    private static TerminalCase longTerminal(String name, Function<LongStream, Object> operation) {
        return new TerminalCase(name, stream -> operation.apply((LongStream) stream));
    }

    private static List<StreamCase> longIntermediates() {
        final Class<?> own = EnhancedLongStream.class;
        return List.of(
                longCase("filter", own, stream -> stream.filter(value -> value > 2)),
                longCase("map", own, stream -> stream.map(value -> value * 2)),
                longCase("flatMap", own, stream -> stream.flatMap(value -> LongStream.of(value, value))),
                longCase("mapMulti", own, stream -> stream.mapMulti((value, sink) -> {
                    sink.accept(value);
                    sink.accept(-value);
                })),
                longCase("distinct", own, stream -> stream.distinct()),
                longCase("sorted", own, stream -> stream.sorted()),
                longCase("peek", own, stream -> stream.peek(value -> { })),
                longCase("limit", own, stream -> stream.limit(3)),
                longCase("skip", own, stream -> stream.skip(2)),
                longCase("takeWhile", own, stream -> stream.takeWhile(value -> value > 1)),
                longCase("dropWhile", own, stream -> stream.dropWhile(value -> value > 1)),
                longCase("sequential", own, stream -> stream.sequential()),
                longCase("parallel", own, stream -> stream.parallel()),
                longCase("unordered", own, stream -> stream.unordered()),
                longCase("onClose", own, stream -> stream.onClose(() -> { })),
                longCase("asDoubleStream", EnhancedDoubleStream.class, stream -> stream.asDoubleStream()),
                longCase("mapToInt", EnhancedIntStream.class, stream -> stream.mapToInt(value -> (int) value * 10)),
                longCase("mapToDouble", EnhancedDoubleStream.class,
                        stream -> stream.mapToDouble(value -> value / 2.0)));
    }

    private static List<TerminalCase> longTerminals() {
        return List.of(
                longTerminal("sum", stream -> String.valueOf(stream.sum())),
                longTerminal("summaryStatistics", stream -> stream.summaryStatistics().toString()),
                longTerminal("toArray", stream -> Arrays.toString(stream.toArray())),
                longTerminal("collect", stream -> collectLongsThreeArguments(stream)),
                longTerminal("boxed", stream -> stream.boxed().toList()),
                longTerminal("reduce", stream -> stream.reduce(0, (left, right) -> left + right)),
                longTerminal("min", stream -> stream.min().toString()),
                longTerminal("average", stream -> stream.average().toString()),
                longTerminal("count", stream -> stream.count()));
    }

    private static List<Long> collectLongsThreeArguments(LongStream stream) {
        return stream.collect(ArrayList::new, (list, value) -> list.add(value), (left, right) -> left.addAll(right));
    }

    private static LongCollector<List<Long>> longCollector() {
        return LongCollector.of(ArrayList::new, (list, value) -> list.add(value),
                (left, right) -> left.addAll(right));
    }

    private static List<Object> longParts() {
        final Supplier<List<Long>> supplier = ArrayList::new;
        final ObjLongConsumer<List<Long>> accumulator = (list, value) -> list.add(value);
        final BiConsumer<List<Long>, List<Long>> combiner = (left, right) -> left.addAll(right);
        final LongCollector<List<Long>> collector = LongCollector.of(supplier, accumulator, combiner);
        return List.of(supplier, accumulator, combiner, collector.supplier(), collector.accumulator(),
                collector.combiner());
    }

    private static Map<String, Runnable> longNullPartCalls() {
        final Supplier<List<Long>> supplier = ArrayList::new;
        final ObjLongConsumer<List<Long>> accumulator = (list, value) -> list.add(value);
        final BiConsumer<List<Long>, List<Long>> combiner = (left, right) -> left.addAll(right);
        return Map.of(
                "supplier", () -> LongCollector.of(null, accumulator, combiner),
                "accumulator", () -> LongCollector.of(supplier, null, combiner),
                "combiner", () -> LongCollector.of(supplier, accumulator, null));
    }

    private static List<Boolean> longConcurrentFlags() {
        final Supplier<List<Long>> supplier = ArrayList::new;
        final ObjLongConsumer<List<Long>> accumulator = (list, value) -> list.add(value);
        final BiConsumer<List<Long>, List<Long>> combiner = (left, right) -> left.addAll(right);
        return List.of(LongCollector.of(supplier, accumulator, combiner).concurrent(),
                LongCollector.ofConcurrent(supplier, accumulator, combiner).concurrent());
    }

    private static Map<String, Runnable> longNullConcurrentPartCalls() {
        final Supplier<List<Long>> supplier = ArrayList::new;
        final ObjLongConsumer<List<Long>> accumulator = (list, value) -> list.add(value);
        final BiConsumer<List<Long>, List<Long>> combiner = (left, right) -> left.addAll(right);
        return Map.of(
                "supplier", () -> LongCollector.ofConcurrent(null, accumulator, combiner),
                "accumulator", () -> LongCollector.ofConcurrent(supplier, null, combiner),
                "combiner", () -> LongCollector.ofConcurrent(supplier, accumulator, null));
    }

    private static List<Object> longCountedCollect(boolean concurrent, boolean parallel) {
        final AtomicInteger supplierCalls = new AtomicInteger();
        final AtomicInteger combinerCalls = new AtomicInteger();
        final Supplier<Queue<Long>> supplier = () -> {
            supplierCalls.incrementAndGet();
            return new ConcurrentLinkedQueue<>();
        };
        final ObjLongConsumer<Queue<Long>> accumulator = (queue, value) -> queue.add(value);
        final BiConsumer<Queue<Long>, Queue<Long>> combiner = (left, right) -> {
            combinerCalls.incrementAndGet();
            left.addAll(right);
        };
        final LongCollector<Queue<Long>> collector = concurrent
                ? LongCollector.ofConcurrent(supplier, accumulator, combiner)
                : LongCollector.of(supplier, accumulator, combiner);
        final EnhancedLongStream stream = EnhancedLongStream.of(LongStream.rangeClosed(1, 10_000));
        final Queue<Long> container = (parallel ? stream.parallel() : stream).collect(collector);
        return List.of(supplierCalls.get(), combinerCalls.get(), container.stream().sorted().toList());
    }

    private static PrimitiveStreamKit doubleKit() {
        return new PrimitiveStreamKit("double", EnhancedDoubleStream.class,
                () -> DoubleStream.of(5, 3, 8, 3, 1, 9, 2), () -> IntStream.rangeClosed(1, 10_000).asDoubleStream(),
                stream -> EnhancedDoubleStream.of((DoubleStream) stream), doubleIntermediates(), doubleTerminals(),
                stream -> collectDoublesThreeArguments((DoubleStream) stream),
                stream -> ((EnhancedDoubleStream) stream).collect(doubleCollector()),
                PrimitiveStreamKits::doubleParts, doubleNullPartCalls(),
                stream -> ((EnhancedDoubleStream) stream).collect((DoubleCollector<Object>) null),
                () -> EnhancedDoubleStream.of(null), PrimitiveStreamKits::doubleConcurrentFlags,
                doubleNullConcurrentPartCalls(), PrimitiveStreamKits::doubleCountedCollect);
    }

    private static StreamCase doubleCase(String name, Class<?> resultType,
            Function<DoubleStream, BaseStream<?, ?>> operation) {
        return new StreamCase(name, resultType, stream -> operation.apply((DoubleStream) stream));
    }

    private static TerminalCase doubleTerminal(String name, Function<DoubleStream, Object> operation) {
        return new TerminalCase(name, stream -> operation.apply((DoubleStream) stream));
    }

    private static List<StreamCase> doubleIntermediates() {
        final Class<?> own = EnhancedDoubleStream.class;
        return List.of(
                doubleCase("filter", own, stream -> stream.filter(value -> value > 2)),
                doubleCase("map", own, stream -> stream.map(value -> value * 2)),
                doubleCase("flatMap", own, stream -> stream.flatMap(value -> DoubleStream.of(value, value))),
                doubleCase("mapMulti", own, stream -> stream.mapMulti((value, sink) -> {
                    sink.accept(value);
                    sink.accept(-value);
                })),
                doubleCase("distinct", own, stream -> stream.distinct()),
                doubleCase("sorted", own, stream -> stream.sorted()),
                doubleCase("peek", own, stream -> stream.peek(value -> { })),
                doubleCase("limit", own, stream -> stream.limit(3)),
                doubleCase("skip", own, stream -> stream.skip(2)),
                doubleCase("takeWhile", own, stream -> stream.takeWhile(value -> value > 1)),
                doubleCase("dropWhile", own, stream -> stream.dropWhile(value -> value > 1)),
                doubleCase("sequential", own, stream -> stream.sequential()),
                doubleCase("parallel", own, stream -> stream.parallel()),
                doubleCase("unordered", own, stream -> stream.unordered()),
                doubleCase("onClose", own, stream -> stream.onClose(() -> { })),
                doubleCase("mapToInt", EnhancedIntStream.class, stream -> stream.mapToInt(value -> (int) value * 10)),
                doubleCase("mapToLong", EnhancedLongStream.class,
                        stream -> stream.mapToLong(value -> (long) value * 10)));
    }

    private static List<TerminalCase> doubleTerminals() {
        return List.of(
                doubleTerminal("sum", stream -> String.valueOf(stream.sum())),
                doubleTerminal("summaryStatistics", stream -> stream.summaryStatistics().toString()),
                doubleTerminal("toArray", stream -> Arrays.toString(stream.toArray())),
                doubleTerminal("collect", stream -> collectDoublesThreeArguments(stream)),
                doubleTerminal("boxed", stream -> stream.boxed().toList()),
                doubleTerminal("reduce", stream -> stream.reduce(0, (left, right) -> left + right)),
                doubleTerminal("min", stream -> stream.min().toString()),
                doubleTerminal("average", stream -> stream.average().toString()),
                doubleTerminal("count", stream -> stream.count()));
    }

    private static List<Double> collectDoublesThreeArguments(DoubleStream stream) {
        return stream.collect(ArrayList::new, (list, value) -> list.add(value), (left, right) -> left.addAll(right));
    }

    private static DoubleCollector<List<Double>> doubleCollector() {
        return DoubleCollector.of(ArrayList::new, (list, value) -> list.add(value),
                (left, right) -> left.addAll(right));
    }

    private static List<Object> doubleParts() {
        final Supplier<List<Double>> supplier = ArrayList::new;
        final ObjDoubleConsumer<List<Double>> accumulator = (list, value) -> list.add(value);
        final BiConsumer<List<Double>, List<Double>> combiner = (left, right) -> left.addAll(right);
        final DoubleCollector<List<Double>> collector = DoubleCollector.of(supplier, accumulator, combiner);
        return List.of(supplier, accumulator, combiner, collector.supplier(), collector.accumulator(),
                collector.combiner());
    }

    private static Map<String, Runnable> doubleNullPartCalls() {
        final Supplier<List<Double>> supplier = ArrayList::new;
        final ObjDoubleConsumer<List<Double>> accumulator = (list, value) -> list.add(value);
        final BiConsumer<List<Double>, List<Double>> combiner = (left, right) -> left.addAll(right);
        return Map.of(
                "supplier", () -> DoubleCollector.of(null, accumulator, combiner),
                "accumulator", () -> DoubleCollector.of(supplier, null, combiner),
                "combiner", () -> DoubleCollector.of(supplier, accumulator, null));
    }

    private static List<Boolean> doubleConcurrentFlags() {
        final Supplier<List<Double>> supplier = ArrayList::new;
        final ObjDoubleConsumer<List<Double>> accumulator = (list, value) -> list.add(value);
        final BiConsumer<List<Double>, List<Double>> combiner = (left, right) -> left.addAll(right);
        return List.of(DoubleCollector.of(supplier, accumulator, combiner).concurrent(),
                DoubleCollector.ofConcurrent(supplier, accumulator, combiner).concurrent());
    }

    private static Map<String, Runnable> doubleNullConcurrentPartCalls() {
        final Supplier<List<Double>> supplier = ArrayList::new;
        final ObjDoubleConsumer<List<Double>> accumulator = (list, value) -> list.add(value);
        final BiConsumer<List<Double>, List<Double>> combiner = (left, right) -> left.addAll(right);
        return Map.of(
                "supplier", () -> DoubleCollector.ofConcurrent(null, accumulator, combiner),
                "accumulator", () -> DoubleCollector.ofConcurrent(supplier, null, combiner),
                "combiner", () -> DoubleCollector.ofConcurrent(supplier, accumulator, null));
    }

    private static List<Object> doubleCountedCollect(boolean concurrent, boolean parallel) {
        final AtomicInteger supplierCalls = new AtomicInteger();
        final AtomicInteger combinerCalls = new AtomicInteger();
        final Supplier<Queue<Double>> supplier = () -> {
            supplierCalls.incrementAndGet();
            return new ConcurrentLinkedQueue<>();
        };
        final ObjDoubleConsumer<Queue<Double>> accumulator = (queue, value) -> queue.add(value);
        final BiConsumer<Queue<Double>, Queue<Double>> combiner = (left, right) -> {
            combinerCalls.incrementAndGet();
            left.addAll(right);
        };
        final DoubleCollector<Queue<Double>> collector = concurrent
                ? DoubleCollector.ofConcurrent(supplier, accumulator, combiner)
                : DoubleCollector.of(supplier, accumulator, combiner);
        final EnhancedDoubleStream stream = EnhancedDoubleStream.of(IntStream.rangeClosed(1, 10_000).asDoubleStream());
        final Queue<Double> container = (parallel ? stream.parallel() : stream).collect(collector);
        return List.of(supplierCalls.get(), combinerCalls.get(), container.stream().sorted().toList());
    }
}
