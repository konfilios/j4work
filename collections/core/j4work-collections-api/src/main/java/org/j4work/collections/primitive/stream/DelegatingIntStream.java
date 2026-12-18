// Generated; do not edit by hand.

package org.j4work.collections.primitive.stream;

import java.util.IntSummaryStatistics;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.function.BiConsumer;
import java.util.function.ObjIntConsumer;
import java.util.function.IntBinaryOperator;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntToDoubleFunction;
import java.util.function.IntToLongFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * An {@link EnhancedIntStream} that holds one {@code IntStream} and forwards every call to it.
 *
 * <p>Kind: element class. An intermediate operation wraps the result of the delegate in a new instance, and an
 * operation that turns the stream into one of another primitive type hands the result to that type's
 * {@code Enhanced...Stream.of}. A terminal operation returns what the delegate returns, so a result is the JDK's own
 * and no element is boxed on the way. The instance keeps no state besides the delegate: whether it is parallel, ordered
 * or closed is the delegate's.
 */
class DelegatingIntStream implements EnhancedIntStream {

    private final IntStream delegate;

    /**
     * Creates a stream that forwards to the delegate.
     *
     * @param delegate the stream every call is forwarded to
     */
    DelegatingIntStream(IntStream delegate) {
        this.delegate = delegate;
    }

    @Override
    public <R> R collect(IntCollector<R> collector) {
        if (collector == null) {
            throw new NullPointerException("collector must not be null");
        }
        if (collector.concurrent() && delegate.isParallel()) {
            // The three-argument collect gives every split a container of its own and then merges every entry of
            // the containers; a concurrent container takes all the elements directly, which is the cheaper way.
            final R container = collector.supplier().get();
            final ObjIntConsumer<R> accumulator = collector.accumulator();
            delegate.forEach(value -> accumulator.accept(container, value));
            return container;
        }
        return delegate.collect(collector.supplier(), collector.accumulator(), collector.combiner());
    }

    @Override
    public EnhancedIntStream filter(IntPredicate predicate) {
        return new DelegatingIntStream(delegate.filter(predicate));
    }

    @Override
    public EnhancedIntStream map(IntUnaryOperator mapper) {
        return new DelegatingIntStream(delegate.map(mapper));
    }

    @Override
    public <U> Stream<U> mapToObj(IntFunction<? extends U> mapper) {
        return delegate.mapToObj(mapper);
    }

    @Override
    public EnhancedIntStream flatMap(IntFunction<? extends IntStream> mapper) {
        return new DelegatingIntStream(delegate.flatMap(mapper));
    }

    @Override
    public EnhancedIntStream mapMulti(IntStream.IntMapMultiConsumer mapper) {
        return new DelegatingIntStream(delegate.mapMulti(mapper));
    }

    @Override
    public EnhancedIntStream distinct() {
        return new DelegatingIntStream(delegate.distinct());
    }

    @Override
    public EnhancedIntStream sorted() {
        return new DelegatingIntStream(delegate.sorted());
    }

    @Override
    public EnhancedIntStream peek(IntConsumer action) {
        return new DelegatingIntStream(delegate.peek(action));
    }

    @Override
    public EnhancedIntStream limit(long maxSize) {
        return new DelegatingIntStream(delegate.limit(maxSize));
    }

    @Override
    public EnhancedIntStream skip(long count) {
        return new DelegatingIntStream(delegate.skip(count));
    }

    @Override
    public EnhancedIntStream takeWhile(IntPredicate predicate) {
        return new DelegatingIntStream(delegate.takeWhile(predicate));
    }

    @Override
    public EnhancedIntStream dropWhile(IntPredicate predicate) {
        return new DelegatingIntStream(delegate.dropWhile(predicate));
    }

    @Override
    public EnhancedIntStream sequential() {
        return new DelegatingIntStream(delegate.sequential());
    }

    @Override
    public EnhancedIntStream parallel() {
        return new DelegatingIntStream(delegate.parallel());
    }

    @Override
    public EnhancedIntStream unordered() {
        return new DelegatingIntStream(delegate.unordered());
    }

    @Override
    public EnhancedIntStream onClose(Runnable closeHandler) {
        return new DelegatingIntStream(delegate.onClose(closeHandler));
    }

    @Override
    public EnhancedLongStream asLongStream() {
        return EnhancedLongStream.of(delegate.asLongStream());
    }

    @Override
    public EnhancedDoubleStream asDoubleStream() {
        return EnhancedDoubleStream.of(delegate.asDoubleStream());
    }

    @Override
    public EnhancedLongStream mapToLong(IntToLongFunction mapper) {
        return EnhancedLongStream.of(delegate.mapToLong(mapper));
    }

    @Override
    public EnhancedDoubleStream mapToDouble(IntToDoubleFunction mapper) {
        return EnhancedDoubleStream.of(delegate.mapToDouble(mapper));
    }

    @Override
    public Stream<Integer> boxed() {
        return delegate.boxed();
    }

    @Override
    public void forEach(IntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public void forEachOrdered(IntConsumer action) {
        delegate.forEachOrdered(action);
    }

    @Override
    public int[] toArray() {
        return delegate.toArray();
    }

    @Override
    public int reduce(int identity, IntBinaryOperator operator) {
        return delegate.reduce(identity, operator);
    }

    @Override
    public OptionalInt reduce(IntBinaryOperator operator) {
        return delegate.reduce(operator);
    }

    @Override
    public <R> R collect(Supplier<R> supplier, ObjIntConsumer<R> accumulator, BiConsumer<R, R> combiner) {
        return delegate.collect(supplier, accumulator, combiner);
    }

    @Override
    public int sum() {
        return delegate.sum();
    }

    @Override
    public OptionalInt min() {
        return delegate.min();
    }

    @Override
    public OptionalInt max() {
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
    public IntSummaryStatistics summaryStatistics() {
        return delegate.summaryStatistics();
    }

    @Override
    public boolean anyMatch(IntPredicate predicate) {
        return delegate.anyMatch(predicate);
    }

    @Override
    public boolean allMatch(IntPredicate predicate) {
        return delegate.allMatch(predicate);
    }

    @Override
    public boolean noneMatch(IntPredicate predicate) {
        return delegate.noneMatch(predicate);
    }

    @Override
    public OptionalInt findFirst() {
        return delegate.findFirst();
    }

    @Override
    public OptionalInt findAny() {
        return delegate.findAny();
    }

    @Override
    public PrimitiveIterator.OfInt iterator() {
        return delegate.iterator();
    }

    @Override
    public Spliterator.OfInt spliterator() {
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
