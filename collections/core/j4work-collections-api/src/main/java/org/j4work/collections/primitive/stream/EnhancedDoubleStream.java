// Generated; do not edit by hand.

package org.j4work.collections.primitive.stream;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoublePredicate;
import java.util.function.DoubleToIntFunction;
import java.util.function.DoubleToLongFunction;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;

/**
 * A {@code java.util.stream.DoubleStream} that also accepts a {@link DoubleCollector}. It is a JDK stream in every
 * other respect: every operation behaves as the JDK's does, and a stream of this type can be passed wherever a
 * {@code DoubleStream} is expected.
 *
 * <p>Every intermediate operation that the JDK declares to return a {@code DoubleStream} returns an
 * {@code EnhancedDoubleStream} here, and so does every operation that turns the stream into a stream of another
 * primitive type, so that {@link #collect(DoubleCollector)} stays available along a whole pipeline. {@code mapToObj}
 * and {@code boxed} return the JDK's {@code Stream}, which has collectors of its own.
 *
 * <p>An instance wraps no element: it forwards every call to the stream it was made from, so its elements are not
 * boxed and no array is made. The collections of this library return one from their stream methods.
 */
public interface EnhancedDoubleStream extends DoubleStream {

    /**
     * Returns the stream as an {@code EnhancedDoubleStream}: the stream itself when it already is one, otherwise a
     * wrapper that forwards to it.
     *
     * @param stream the stream to wrap
     * @return a stream with the elements of the argument
     * @throws NullPointerException if the stream is null
     */
    static EnhancedDoubleStream of(DoubleStream stream) {
        if (stream == null) {
            throw new NullPointerException("stream must not be null");
        }
        if (stream instanceof EnhancedDoubleStream enhanced) {
            return enhanced;
        }
        return new DelegatingDoubleStream(stream);
    }

    /**
     * Performs a mutable reduction of the elements with the three functions of the collector, as
     * {@code collect(collector.supplier(), collector.accumulator(), collector.combiner())} of the JDK stream does. When
     * the collector is {@linkplain DoubleCollector#concurrent() concurrent} and the stream is parallel, the reduction
     * instead makes one container with the supplier, folds every element into it with the accumulator, from several
     * threads at once, and returns it without calling the combiner.
     *
     * @param collector the supplier, accumulator and combiner of the reduction
     * @param <R> the type of the result
     * @return the result of the reduction
     * @throws NullPointerException if the collector is null
     */
    <R> R collect(DoubleCollector<R> collector);

    @Override
    EnhancedDoubleStream filter(DoublePredicate predicate);

    @Override
    EnhancedDoubleStream map(DoubleUnaryOperator mapper);

    @Override
    EnhancedDoubleStream flatMap(DoubleFunction<? extends DoubleStream> mapper);

    @Override
    EnhancedDoubleStream mapMulti(DoubleStream.DoubleMapMultiConsumer mapper);

    @Override
    EnhancedDoubleStream distinct();

    @Override
    EnhancedDoubleStream sorted();

    @Override
    EnhancedDoubleStream peek(DoubleConsumer action);

    @Override
    EnhancedDoubleStream limit(long maxSize);

    @Override
    EnhancedDoubleStream skip(long count);

    @Override
    EnhancedDoubleStream takeWhile(DoublePredicate predicate);

    @Override
    EnhancedDoubleStream dropWhile(DoublePredicate predicate);

    @Override
    EnhancedDoubleStream sequential();

    @Override
    EnhancedDoubleStream parallel();

    @Override
    EnhancedDoubleStream unordered();

    @Override
    EnhancedDoubleStream onClose(Runnable closeHandler);

    @Override
    EnhancedIntStream mapToInt(DoubleToIntFunction mapper);

    @Override
    EnhancedLongStream mapToLong(DoubleToLongFunction mapper);
}
