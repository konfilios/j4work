package org.j4work.collections.chm.primitive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collector.Characteristics;
import java.util.stream.IntStream;
import org.j4work.collections.primitive.stream.IntCollector;
import org.j4work.collections.primitive.stream.LongCollector;

/**
 * What the tests of {@link PrimitiveCollectors} share: the input of 10,000 elements, the check that a duplicate key
 * is reported with the words of {@code Collectors.toMap} wherever in the cause chain the exception of a parallel
 * collection arrives, the check of the characteristics, and the call of the combiner of a collector directly on two
 * containers that the elements of two lists were accumulated into.
 */
class CollectorChecks {

    /**
     * The number of elements of the stream every collector is tried on.
     */
    static final int SIZE = 10_000;

    /**
     * The elements 0 to {@link #SIZE} exclusive, boxed.
     */
    static final List<Integer> ELEMENTS = IntStream.range(0, SIZE).boxed().toList();

    private CollectorChecks() {
    }

    /**
     * Returns the greater of two strings, the merge function of the object-valued collectors in the tests: unlike a
     * concatenation it gives the same result in whatever order and grouping the values are merged.
     *
     * @param first one value
     * @param second the other value
     * @return the greater of the two
     */
    static String greater(String first, String second) {
        return first.compareTo(second) >= 0 ? first : second;
    }

    /**
     * Asserts that the action, a whole collection, ends with an exception that is or has as its cause an
     * {@code IllegalStateException} whose message holds every fragment.
     *
     * @param collection the collection to run
     * @param fragments the texts the message must contain
     */
    static void assertDuplicateKeyReported(Supplier<?> collection, String... fragments) {
        final RuntimeException thrown = assertThrows(RuntimeException.class, collection::get);
        Throwable cursor = thrown;
        while (cursor != null && !(cursor instanceof IllegalStateException)) {
            cursor = cursor.getCause();
        }
        assertNotNull(cursor, "no IllegalStateException in " + thrown);
        final String message = String.valueOf(cursor.getMessage());
        for (final String fragment : fragments) {
            assertTrue(message.contains(fragment), "message \"" + message + "\" lacks \"" + fragment + "\"");
        }
    }

    /**
     * Asserts that the action ends with a {@code NullPointerException}.
     *
     * @param action the action to run
     */
    static void assertNullPointer(Supplier<?> action) {
        assertThrows(NullPointerException.class, action::get);
    }

    /**
     * Asserts that the collector reports exactly {@code CONCURRENT}, {@code UNORDERED} and {@code IDENTITY_FINISH}.
     *
     * @param collector the collector to look at
     */
    static void assertConcurrentUnorderedIdentityFinish(Collector<?, ?, ?> collector) {
        assertEquals(EnumSet.of(Characteristics.CONCURRENT, Characteristics.UNORDERED, Characteristics.IDENTITY_FINISH),
                collector.characteristics());
    }

    /**
     * Accumulates the first elements into one container of the collector and the second elements into another, calls
     * the combiner on the two and returns the result.
     *
     * @param collector the collector, whose combiner is called directly
     * @param first the elements of the first container
     * @param second the elements of the second container
     * @param <T> the element type
     * @param <R> the result type
     * @return the result of the combiner
     */
    static <T, R> R combineDirectly(Collector<T, ?, R> collector, List<T> first, List<T> second) {
        return combineCaptured(collector, first, second);
    }

    private static <T, A, R> R combineCaptured(Collector<T, A, R> collector, List<T> first, List<T> second) {
        final A target = collector.supplier().get();
        first.forEach(element -> collector.accumulator().accept(target, element));
        final A source = collector.supplier().get();
        second.forEach(element -> collector.accumulator().accept(source, element));
        return collector.finisher().apply(collector.combiner().apply(target, source));
    }

    /**
     * Accumulates the first elements into one container of the collector and the second elements into another, calls
     * the combiner on the two and returns the first container.
     *
     * @param collector the collector, whose combiner is called directly
     * @param first the elements of the first container
     * @param second the elements of the second container
     * @param <R> the result type
     * @return the first container after the combiner
     */
    static <R> R combineDirectly(IntCollector<R> collector, int[] first, int[] second) {
        final R target = collector.supplier().get();
        for (final int element : first) {
            collector.accumulator().accept(target, element);
        }
        final R source = collector.supplier().get();
        for (final int element : second) {
            collector.accumulator().accept(source, element);
        }
        collector.combiner().accept(target, source);
        return target;
    }

    /**
     * Accumulates the first elements into one container of the collector and the second elements into another, calls
     * the combiner on the two and returns the first container.
     *
     * @param collector the collector, whose combiner is called directly
     * @param first the elements of the first container
     * @param second the elements of the second container
     * @param <R> the result type
     * @return the first container after the combiner
     */
    static <R> R combineDirectly(LongCollector<R> collector, long[] first, long[] second) {
        final R target = collector.supplier().get();
        for (final long element : first) {
            collector.accumulator().accept(target, element);
        }
        final R source = collector.supplier().get();
        for (final long element : second) {
            collector.accumulator().accept(source, element);
        }
        collector.combiner().accept(target, source);
        return target;
    }
}
