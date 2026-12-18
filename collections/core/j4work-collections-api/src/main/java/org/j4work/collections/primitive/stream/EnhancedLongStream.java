// Generated; do not edit by hand.

package org.j4work.collections.primitive.stream;

import java.util.function.LongConsumer;
import java.util.function.LongFunction;
import java.util.function.LongPredicate;
import java.util.function.LongToDoubleFunction;
import java.util.function.LongToIntFunction;
import java.util.function.LongUnaryOperator;
import java.util.stream.LongStream;

/**
 * A {@code java.util.stream.LongStream} that also accepts a {@link LongCollector}. It is a JDK stream in every
 * other respect: every operation behaves as the JDK's does, and a stream of this type can be passed wherever a
 * {@code LongStream} is expected.
 *
 * <p>Every intermediate operation that the JDK declares to return a {@code LongStream} returns an
 * {@code EnhancedLongStream} here, and so does every operation that turns the stream into a stream of another
 * primitive type, so that {@link #collect(LongCollector)} stays available along a whole pipeline. {@code mapToObj}
 * and {@code boxed} return the JDK's {@code Stream}, which has collectors of its own.
 *
 * <p>An instance wraps no element: it forwards every call to the stream it was made from, so its elements are not
 * boxed and no array is made. The collections of this library return one from their stream methods.
 */
public interface EnhancedLongStream extends LongStream {

    /**
     * Returns the stream as an {@code EnhancedLongStream}: the stream itself when it already is one, otherwise a
     * wrapper that forwards to it.
     *
     * @param stream the stream to wrap
     * @return a stream with the elements of the argument
     * @throws NullPointerException if the stream is null
     */
    static EnhancedLongStream of(LongStream stream) {
        if (stream == null) {
            throw new NullPointerException("stream must not be null");
        }
        if (stream instanceof EnhancedLongStream enhanced) {
            return enhanced;
        }
        return new DelegatingLongStream(stream);
    }

    /**
     * Performs a mutable reduction of the elements with the three functions of the collector, as
     * {@code collect(collector.supplier(), collector.accumulator(), collector.combiner())} of the JDK stream does. When
     * the collector is {@linkplain LongCollector#concurrent() concurrent} and the stream is parallel, the reduction
     * instead makes one container with the supplier, folds every element into it with the accumulator, from several
     * threads at once, and returns it without calling the combiner.
     *
     * @param collector the supplier, accumulator and combiner of the reduction
     * @param <R> the type of the result
     * @return the result of the reduction
     * @throws NullPointerException if the collector is null
     */
    <R> R collect(LongCollector<R> collector);

    @Override
    EnhancedLongStream filter(LongPredicate predicate);

    @Override
    EnhancedLongStream map(LongUnaryOperator mapper);

    @Override
    EnhancedLongStream flatMap(LongFunction<? extends LongStream> mapper);

    @Override
    EnhancedLongStream mapMulti(LongStream.LongMapMultiConsumer mapper);

    @Override
    EnhancedLongStream distinct();

    @Override
    EnhancedLongStream sorted();

    @Override
    EnhancedLongStream peek(LongConsumer action);

    @Override
    EnhancedLongStream limit(long maxSize);

    @Override
    EnhancedLongStream skip(long count);

    @Override
    EnhancedLongStream takeWhile(LongPredicate predicate);

    @Override
    EnhancedLongStream dropWhile(LongPredicate predicate);

    @Override
    EnhancedLongStream sequential();

    @Override
    EnhancedLongStream parallel();

    @Override
    EnhancedLongStream unordered();

    @Override
    EnhancedLongStream onClose(Runnable closeHandler);

    @Override
    EnhancedDoubleStream asDoubleStream();

    @Override
    EnhancedIntStream mapToInt(LongToIntFunction mapper);

    @Override
    EnhancedDoubleStream mapToDouble(LongToDoubleFunction mapper);
}
