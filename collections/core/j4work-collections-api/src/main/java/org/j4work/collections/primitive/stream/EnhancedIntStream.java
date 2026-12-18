// Generated; do not edit by hand.

package org.j4work.collections.primitive.stream;

import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntToDoubleFunction;
import java.util.function.IntToLongFunction;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * A {@code java.util.stream.IntStream} that also accepts a {@link IntCollector}. It is a JDK stream in every
 * other respect: every operation behaves as the JDK's does, and a stream of this type can be passed wherever a
 * {@code IntStream} is expected.
 *
 * <p>Every intermediate operation that the JDK declares to return a {@code IntStream} returns an
 * {@code EnhancedIntStream} here, and so does every operation that turns the stream into a stream of another
 * primitive type, so that {@link #collect(IntCollector)} stays available along a whole pipeline. {@code mapToObj}
 * and {@code boxed} return the JDK's {@code Stream}, which has collectors of its own.
 *
 * <p>An instance wraps no element: it forwards every call to the stream it was made from, so its elements are not
 * boxed and no array is made. The collections of this library return one from their stream methods.
 */
public interface EnhancedIntStream extends IntStream {

    /**
     * Returns the stream as an {@code EnhancedIntStream}: the stream itself when it already is one, otherwise a
     * wrapper that forwards to it.
     *
     * @param stream the stream to wrap
     * @return a stream with the elements of the argument
     * @throws NullPointerException if the stream is null
     */
    static EnhancedIntStream of(IntStream stream) {
        if (stream == null) {
            throw new NullPointerException("stream must not be null");
        }
        if (stream instanceof EnhancedIntStream enhanced) {
            return enhanced;
        }
        return new DelegatingIntStream(stream);
    }

    /**
     * Performs a mutable reduction of the elements with the three functions of the collector, as
     * {@code collect(collector.supplier(), collector.accumulator(), collector.combiner())} of the JDK stream does. When
     * the collector is {@linkplain IntCollector#concurrent() concurrent} and the stream is parallel, the reduction
     * instead makes one container with the supplier, folds every element into it with the accumulator, from several
     * threads at once, and returns it without calling the combiner.
     *
     * @param collector the supplier, accumulator and combiner of the reduction
     * @param <R> the type of the result
     * @return the result of the reduction
     * @throws NullPointerException if the collector is null
     */
    <R> R collect(IntCollector<R> collector);

    @Override
    EnhancedIntStream filter(IntPredicate predicate);

    @Override
    EnhancedIntStream map(IntUnaryOperator mapper);

    @Override
    EnhancedIntStream flatMap(IntFunction<? extends IntStream> mapper);

    @Override
    EnhancedIntStream mapMulti(IntStream.IntMapMultiConsumer mapper);

    @Override
    EnhancedIntStream distinct();

    @Override
    EnhancedIntStream sorted();

    @Override
    EnhancedIntStream peek(IntConsumer action);

    @Override
    EnhancedIntStream limit(long maxSize);

    @Override
    EnhancedIntStream skip(long count);

    @Override
    EnhancedIntStream takeWhile(IntPredicate predicate);

    @Override
    EnhancedIntStream dropWhile(IntPredicate predicate);

    @Override
    EnhancedIntStream sequential();

    @Override
    EnhancedIntStream parallel();

    @Override
    EnhancedIntStream unordered();

    @Override
    EnhancedIntStream onClose(Runnable closeHandler);

    @Override
    EnhancedLongStream asLongStream();

    @Override
    EnhancedDoubleStream asDoubleStream();

    @Override
    EnhancedLongStream mapToLong(IntToLongFunction mapper);

    @Override
    EnhancedDoubleStream mapToDouble(IntToDoubleFunction mapper);
}
