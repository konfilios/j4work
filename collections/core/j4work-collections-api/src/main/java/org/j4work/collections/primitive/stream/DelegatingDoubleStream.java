// Generated; do not edit by hand.

package org.j4work.collections.primitive.stream;

import java.util.DoubleSummaryStatistics;
import java.util.OptionalDouble;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.function.BiConsumer;
import java.util.function.ObjDoubleConsumer;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoublePredicate;
import java.util.function.DoubleToIntFunction;
import java.util.function.DoubleToLongFunction;
import java.util.function.DoubleUnaryOperator;
import java.util.function.Supplier;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * An {@link EnhancedDoubleStream} that holds one {@code DoubleStream} and forwards every call to it.
 *
 * <p>Kind: element class. An intermediate operation wraps the result of the delegate in a new instance, and an
 * operation that turns the stream into one of another primitive type hands the result to that type's
 * {@code Enhanced...Stream.of}. A terminal operation returns what the delegate returns, so a result is the JDK's own
 * and no element is boxed on the way. The instance keeps no state besides the delegate: whether it is parallel, ordered
 * or closed is the delegate's.
 */
class DelegatingDoubleStream implements EnhancedDoubleStream {

    private final DoubleStream delegate;

    /**
     * Creates a stream that forwards to the delegate.
     *
     * @param delegate the stream every call is forwarded to
     */
    DelegatingDoubleStream(DoubleStream delegate) {
        this.delegate = delegate;
    }

    @Override
    public <R> R collect(DoubleCollector<R> collector) {
        if (collector == null) {
            throw new NullPointerException("collector must not be null");
        }
        if (collector.concurrent() && delegate.isParallel()) {
            // The three-argument collect gives every split a container of its own and then merges every entry of
            // the containers; a concurrent container takes all the elements directly, which is the cheaper way.
            final R container = collector.supplier().get();
            final ObjDoubleConsumer<R> accumulator = collector.accumulator();
            delegate.forEach(value -> accumulator.accept(container, value));
            return container;
        }
        return delegate.collect(collector.supplier(), collector.accumulator(), collector.combiner());
    }

    @Override
    public EnhancedDoubleStream filter(DoublePredicate predicate) {
        return new DelegatingDoubleStream(delegate.filter(predicate));
    }

    @Override
    public EnhancedDoubleStream map(DoubleUnaryOperator mapper) {
        return new DelegatingDoubleStream(delegate.map(mapper));
    }

    @Override
    public <U> Stream<U> mapToObj(DoubleFunction<? extends U> mapper) {
        return delegate.mapToObj(mapper);
    }

    @Override
    public EnhancedDoubleStream flatMap(DoubleFunction<? extends DoubleStream> mapper) {
        return new DelegatingDoubleStream(delegate.flatMap(mapper));
    }

    @Override
    public EnhancedDoubleStream mapMulti(DoubleStream.DoubleMapMultiConsumer mapper) {
        return new DelegatingDoubleStream(delegate.mapMulti(mapper));
    }

    @Override
    public EnhancedDoubleStream distinct() {
        return new DelegatingDoubleStream(delegate.distinct());
    }

    @Override
    public EnhancedDoubleStream sorted() {
        return new DelegatingDoubleStream(delegate.sorted());
    }

    @Override
    public EnhancedDoubleStream peek(DoubleConsumer action) {
        return new DelegatingDoubleStream(delegate.peek(action));
    }

    @Override
    public EnhancedDoubleStream limit(long maxSize) {
        return new DelegatingDoubleStream(delegate.limit(maxSize));
    }

    @Override
    public EnhancedDoubleStream skip(long count) {
        return new DelegatingDoubleStream(delegate.skip(count));
    }

    @Override
    public EnhancedDoubleStream takeWhile(DoublePredicate predicate) {
        return new DelegatingDoubleStream(delegate.takeWhile(predicate));
    }

    @Override
    public EnhancedDoubleStream dropWhile(DoublePredicate predicate) {
        return new DelegatingDoubleStream(delegate.dropWhile(predicate));
    }

    @Override
    public EnhancedDoubleStream sequential() {
        return new DelegatingDoubleStream(delegate.sequential());
    }

    @Override
    public EnhancedDoubleStream parallel() {
        return new DelegatingDoubleStream(delegate.parallel());
    }

    @Override
    public EnhancedDoubleStream unordered() {
        return new DelegatingDoubleStream(delegate.unordered());
    }

    @Override
    public EnhancedDoubleStream onClose(Runnable closeHandler) {
        return new DelegatingDoubleStream(delegate.onClose(closeHandler));
    }

    @Override
    public EnhancedIntStream mapToInt(DoubleToIntFunction mapper) {
        return EnhancedIntStream.of(delegate.mapToInt(mapper));
    }

    @Override
    public EnhancedLongStream mapToLong(DoubleToLongFunction mapper) {
        return EnhancedLongStream.of(delegate.mapToLong(mapper));
    }

    @Override
    public Stream<Double> boxed() {
        return delegate.boxed();
    }

    @Override
    public void forEach(DoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public void forEachOrdered(DoubleConsumer action) {
        delegate.forEachOrdered(action);
    }

    @Override
    public double[] toArray() {
        return delegate.toArray();
    }

    @Override
    public double reduce(double identity, DoubleBinaryOperator operator) {
        return delegate.reduce(identity, operator);
    }

    @Override
    public OptionalDouble reduce(DoubleBinaryOperator operator) {
        return delegate.reduce(operator);
    }

    @Override
    public <R> R collect(Supplier<R> supplier, ObjDoubleConsumer<R> accumulator, BiConsumer<R, R> combiner) {
        return delegate.collect(supplier, accumulator, combiner);
    }

    @Override
    public double sum() {
        return delegate.sum();
    }

    @Override
    public OptionalDouble min() {
        return delegate.min();
    }

    @Override
    public OptionalDouble max() {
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
    public DoubleSummaryStatistics summaryStatistics() {
        return delegate.summaryStatistics();
    }

    @Override
    public boolean anyMatch(DoublePredicate predicate) {
        return delegate.anyMatch(predicate);
    }

    @Override
    public boolean allMatch(DoublePredicate predicate) {
        return delegate.allMatch(predicate);
    }

    @Override
    public boolean noneMatch(DoublePredicate predicate) {
        return delegate.noneMatch(predicate);
    }

    @Override
    public OptionalDouble findFirst() {
        return delegate.findFirst();
    }

    @Override
    public OptionalDouble findAny() {
        return delegate.findAny();
    }

    @Override
    public PrimitiveIterator.OfDouble iterator() {
        return delegate.iterator();
    }

    @Override
    public Spliterator.OfDouble spliterator() {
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
