// Generated; do not edit by hand.

package org.j4work.collections.primitive.stream;

import java.util.LongSummaryStatistics;
import java.util.OptionalDouble;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.function.BiConsumer;
import java.util.function.ObjLongConsumer;
import java.util.function.LongBinaryOperator;
import java.util.function.LongConsumer;
import java.util.function.LongFunction;
import java.util.function.LongPredicate;
import java.util.function.LongToDoubleFunction;
import java.util.function.LongToIntFunction;
import java.util.function.LongUnaryOperator;
import java.util.function.Supplier;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/**
 * An {@link EnhancedLongStream} that holds one {@code LongStream} and forwards every call to it.
 *
 * <p>Kind: element class. An intermediate operation wraps the result of the delegate in a new instance, and an
 * operation that turns the stream into one of another primitive type hands the result to that type's
 * {@code Enhanced...Stream.of}. A terminal operation returns what the delegate returns, so a result is the JDK's own
 * and no element is boxed on the way. The instance keeps no state besides the delegate: whether it is parallel, ordered
 * or closed is the delegate's.
 */
class DelegatingLongStream implements EnhancedLongStream {

    private final LongStream delegate;

    /**
     * Creates a stream that forwards to the delegate.
     *
     * @param delegate the stream every call is forwarded to
     */
    DelegatingLongStream(LongStream delegate) {
        this.delegate = delegate;
    }

    @Override
    public <R> R collect(LongCollector<R> collector) {
        if (collector == null) {
            throw new NullPointerException("collector must not be null");
        }
        if (collector.concurrent() && delegate.isParallel()) {
            // The three-argument collect gives every split a container of its own and then merges every entry of
            // the containers; a concurrent container takes all the elements directly, which is the cheaper way.
            final R container = collector.supplier().get();
            final ObjLongConsumer<R> accumulator = collector.accumulator();
            delegate.forEach(value -> accumulator.accept(container, value));
            return container;
        }
        return delegate.collect(collector.supplier(), collector.accumulator(), collector.combiner());
    }

    @Override
    public EnhancedLongStream filter(LongPredicate predicate) {
        return new DelegatingLongStream(delegate.filter(predicate));
    }

    @Override
    public EnhancedLongStream map(LongUnaryOperator mapper) {
        return new DelegatingLongStream(delegate.map(mapper));
    }

    @Override
    public <U> Stream<U> mapToObj(LongFunction<? extends U> mapper) {
        return delegate.mapToObj(mapper);
    }

    @Override
    public EnhancedLongStream flatMap(LongFunction<? extends LongStream> mapper) {
        return new DelegatingLongStream(delegate.flatMap(mapper));
    }

    @Override
    public EnhancedLongStream mapMulti(LongStream.LongMapMultiConsumer mapper) {
        return new DelegatingLongStream(delegate.mapMulti(mapper));
    }

    @Override
    public EnhancedLongStream distinct() {
        return new DelegatingLongStream(delegate.distinct());
    }

    @Override
    public EnhancedLongStream sorted() {
        return new DelegatingLongStream(delegate.sorted());
    }

    @Override
    public EnhancedLongStream peek(LongConsumer action) {
        return new DelegatingLongStream(delegate.peek(action));
    }

    @Override
    public EnhancedLongStream limit(long maxSize) {
        return new DelegatingLongStream(delegate.limit(maxSize));
    }

    @Override
    public EnhancedLongStream skip(long count) {
        return new DelegatingLongStream(delegate.skip(count));
    }

    @Override
    public EnhancedLongStream takeWhile(LongPredicate predicate) {
        return new DelegatingLongStream(delegate.takeWhile(predicate));
    }

    @Override
    public EnhancedLongStream dropWhile(LongPredicate predicate) {
        return new DelegatingLongStream(delegate.dropWhile(predicate));
    }

    @Override
    public EnhancedLongStream sequential() {
        return new DelegatingLongStream(delegate.sequential());
    }

    @Override
    public EnhancedLongStream parallel() {
        return new DelegatingLongStream(delegate.parallel());
    }

    @Override
    public EnhancedLongStream unordered() {
        return new DelegatingLongStream(delegate.unordered());
    }

    @Override
    public EnhancedLongStream onClose(Runnable closeHandler) {
        return new DelegatingLongStream(delegate.onClose(closeHandler));
    }

    @Override
    public EnhancedDoubleStream asDoubleStream() {
        return EnhancedDoubleStream.of(delegate.asDoubleStream());
    }

    @Override
    public EnhancedIntStream mapToInt(LongToIntFunction mapper) {
        return EnhancedIntStream.of(delegate.mapToInt(mapper));
    }

    @Override
    public EnhancedDoubleStream mapToDouble(LongToDoubleFunction mapper) {
        return EnhancedDoubleStream.of(delegate.mapToDouble(mapper));
    }

    @Override
    public Stream<Long> boxed() {
        return delegate.boxed();
    }

    @Override
    public void forEach(LongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public void forEachOrdered(LongConsumer action) {
        delegate.forEachOrdered(action);
    }

    @Override
    public long[] toArray() {
        return delegate.toArray();
    }

    @Override
    public long reduce(long identity, LongBinaryOperator operator) {
        return delegate.reduce(identity, operator);
    }

    @Override
    public OptionalLong reduce(LongBinaryOperator operator) {
        return delegate.reduce(operator);
    }

    @Override
    public <R> R collect(Supplier<R> supplier, ObjLongConsumer<R> accumulator, BiConsumer<R, R> combiner) {
        return delegate.collect(supplier, accumulator, combiner);
    }

    @Override
    public long sum() {
        return delegate.sum();
    }

    @Override
    public OptionalLong min() {
        return delegate.min();
    }

    @Override
    public OptionalLong max() {
        return delegate.max();
    }

    @Override
    public long count() {
        return delegate.count();
    }

    @Override
    public OptionalDouble average() {
        return delegate.average();
    }

    @Override
    public LongSummaryStatistics summaryStatistics() {
        return delegate.summaryStatistics();
    }

    @Override
    public boolean anyMatch(LongPredicate predicate) {
        return delegate.anyMatch(predicate);
    }

    @Override
    public boolean allMatch(LongPredicate predicate) {
        return delegate.allMatch(predicate);
    }

    @Override
    public boolean noneMatch(LongPredicate predicate) {
        return delegate.noneMatch(predicate);
    }

    @Override
    public OptionalLong findFirst() {
        return delegate.findFirst();
    }

    @Override
    public OptionalLong findAny() {
        return delegate.findAny();
    }

    @Override
    public PrimitiveIterator.OfLong iterator() {
        return delegate.iterator();
    }

    @Override
    public Spliterator.OfLong spliterator() {
        return delegate.spliterator();
    }

    @Override
    public boolean isParallel() {
        return delegate.isParallel();
    }

    @Override
    public void close() {
        delegate.close();
    }
}
