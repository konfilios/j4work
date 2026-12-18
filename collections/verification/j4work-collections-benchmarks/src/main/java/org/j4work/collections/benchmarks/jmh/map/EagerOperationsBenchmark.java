package org.j4work.collections.benchmarks.jmh.map;

import org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.concurrent.TimeUnit;
import org.eclipse.collections.api.block.predicate.Predicate;
import org.eclipse.collections.api.block.procedure.Procedure;
import org.eclipse.collections.impl.utility.Iterate;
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
 * The same six operations on the same collections written four ways: {@code stream} ({@code c.stream().op}),
 * {@code loop} (an enhanced {@code for} over the {@link Collection}), {@code indexed} (a {@code get(i)} loop) and
 * {@code eclipse} (Eclipse Collections {@code Iterate}). The question is whether the stream pipeline, spliterator and
 * sink cost allocation or time that a plain loop does not, or whether escape analysis removes them. Single-threaded.
 *
 * <p>The form {@code indexed} is valid for {@code ArrayList} only; setup throws for any other collection. A sweep is
 * therefore run as two invocations: {@code -p form=stream,loop,eclipse} (all collections, all sizes) and
 * {@code -p form=indexed -p collection=ArrayList} (all sizes).
 *
 * <p>The numbers belong to a quiet host and are not kept in any page of this repository.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class EagerOperationsBenchmark {

    private static final int STREAM = 0;
    private static final int LOOP = 1;
    private static final int INDEXED = 2;
    private static final int ECLIPSE = 3;

    @Param({"ArrayList", "LinkedList", "HashSet", "jdk ConcurrentHashMap keySet",
            "j4work ObjectObjectConcurrentHashMap keySet",
            "j4work ObjectObjectConcurrentHashMap values"})
    public String collection;

    @Param({"0", "1", "4", "16", "256", "65536"})
    public int size;

    @Param({"stream", "loop", "indexed", "eclipse"})
    public String form;

    private final Predicate<Integer> never = x -> x < 0;
    private final Predicate<Integer> always = x -> true;
    private final Predicate<Integer> nonNegative = x -> x >= 0;
    private final Predicate<Integer> even = x -> (x & 1) == 0;
    private final Predicate<Integer> isLast = x -> x == size - 1;
    private final long[] accumulator = new long[1];
    private final Procedure<Integer> adder = x -> accumulator[0] += x;

    private Collection<Integer> elements;
    private ArrayList<Integer> list;
    private int formCode;

    /**
     * Builds the collection once; rejects {@code indexed} on anything but an {@code ArrayList}.
     */
    @Setup
    public void setUp() {
        formCode = switch (form) {
            case "stream" -> STREAM;
            case "loop" -> LOOP;
            case "indexed" -> INDEXED;
            case "eclipse" -> ECLIPSE;
            default -> throw new IllegalArgumentException("unknown form: " + form);
        };
        if (formCode == INDEXED && !"ArrayList".equals(collection)) {
            throw new IllegalArgumentException("form " + form + " is valid for collection ArrayList only, got "
                    + collection);
        }
        elements = switch (collection) {
            case "ArrayList" -> filled(new ArrayList<>());
            case "LinkedList" -> filled(new LinkedList<>());
            case "HashSet" -> filled(new HashSet<>());
            case "jdk ConcurrentHashMap keySet" -> jdkMap().keySet();
            case "j4work ObjectObjectConcurrentHashMap keySet" -> j4workMap().keySet();
            case "j4work ObjectObjectConcurrentHashMap values" -> j4workMap().values();
            default -> throw new IllegalArgumentException("unknown collection: " + collection);
        };
        list = elements instanceof ArrayList<Integer> arrayList ? arrayList : null;
    }

    private Collection<Integer> filled(Collection<Integer> target) {
        for (int i = 0; i < size; i++) {
            target.add(i);
        }
        return target;
    }

    private java.util.concurrent.ConcurrentHashMap<Integer, Integer> jdkMap() {
        final java.util.concurrent.ConcurrentHashMap<Integer, Integer> map =
                new java.util.concurrent.ConcurrentHashMap<>();
        for (int i = 0; i < size; i++) {
            map.put(i, i);
        }
        return map;
    }

    private ObjectObjectConcurrentHashMap<Integer, Integer> j4workMap() {
        final ObjectObjectConcurrentHashMap<Integer, Integer> map = new ObjectObjectConcurrentHashMap<>();
        for (int i = 0; i < size; i++) {
            map.put(i, i);
        }
        return map;
    }

    /**
     * True if some element satisfies {@code predicate}, whichever form is selected.
     */
    private boolean any(Predicate<Integer> predicate) {
        switch (formCode) {
            case STREAM:
                return elements.stream().anyMatch(predicate);
            case LOOP:
                for (Integer element : elements) {
                    if (predicate.test(element)) {
                        return true;
                    }
                }
                return false;
            case INDEXED:
                for (int i = 0; i < list.size(); i++) {
                    if (predicate.test(list.get(i))) {
                        return true;
                    }
                }
                return false;
            default:
                return Iterate.anySatisfy(elements, predicate);
        }
    }

    /**
     * The full scan: no element is negative, so every element is tested.
     */
    @Benchmark
    public boolean anyMatchMiss() {
        return any(never);
    }

    /**
     * Every element matches, so the scan stops at the first (for size 0 it is a miss).
     */
    @Benchmark
    public boolean anyMatchFirst() {
        return any(always);
    }

    /**
     * Every element is non-negative: the full scan.
     */
    @Benchmark
    public boolean allMatch() {
        switch (formCode) {
            case STREAM:
                return elements.stream().allMatch(nonNegative);
            case LOOP:
                for (Integer element : elements) {
                    if (!nonNegative.test(element)) {
                        return false;
                    }
                }
                return true;
            case INDEXED:
                for (int i = 0; i < list.size(); i++) {
                    if (!nonNegative.test(list.get(i))) {
                        return false;
                    }
                }
                return true;
            default:
                return Iterate.allSatisfy(elements, nonNegative);
        }
    }

    /**
     * Counts the even elements.
     */
    @Benchmark
    public long count() {
        switch (formCode) {
            case STREAM:
                return elements.stream().filter(even).count();
            case LOOP:
                long counted = 0;
                for (Integer element : elements) {
                    if (even.test(element)) {
                        counted++;
                    }
                }
                return counted;
            case INDEXED:
                long countedByIndex = 0;
                for (int i = 0; i < list.size(); i++) {
                    if (even.test(list.get(i))) {
                        countedByIndex++;
                    }
                }
                return countedByIndex;
            default:
                return Iterate.count(elements, even);
        }
    }

    /**
     * The first element equal to {@code size - 1} in iteration order, or null.
     */
    @Benchmark
    public Integer findFirst() {
        switch (formCode) {
            case STREAM:
                return elements.stream().filter(isLast).findFirst().orElse(null);
            case LOOP:
                for (Integer element : elements) {
                    if (isLast.test(element)) {
                        return element;
                    }
                }
                return null;
            case INDEXED:
                for (int i = 0; i < list.size(); i++) {
                    final Integer element = list.get(i);
                    if (isLast.test(element)) {
                        return element;
                    }
                }
                return null;
            default:
                return Iterate.detect(elements, isLast);
        }
    }

    /**
     * Adds every element into a long.
     */
    @Benchmark
    public long forEachSum() {
        switch (formCode) {
            case STREAM:
                accumulator[0] = 0;
                elements.stream().forEach(adder);
                return accumulator[0];
            case LOOP:
                long sum = 0;
                for (Integer element : elements) {
                    sum += element;
                }
                return sum;
            case INDEXED:
                long sumByIndex = 0;
                for (int i = 0; i < list.size(); i++) {
                    sumByIndex += list.get(i);
                }
                return sumByIndex;
            default:
                accumulator[0] = 0;
                Iterate.forEach(elements, adder);
                return accumulator[0];
        }
    }
}
