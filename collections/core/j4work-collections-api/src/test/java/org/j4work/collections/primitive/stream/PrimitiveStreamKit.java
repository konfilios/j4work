package org.j4work.collections.primitive.stream;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.BaseStream;

/**
 * Everything a test needs to treat the int, the long and the double stream alike: fixed data, the wrapper, the
 * operations to apply and the collector of the primitive type, all with the primitive type erased to
 * {@link BaseStream}.
 *
 * @param name the primitive type, for the display name
 * @param enhancedType the enhanced stream type of the primitive
 * @param source a new JDK stream over the fixed data 5, 3, 8, 3, 1, 9, 2
 * @param largeSource a new JDK stream over 1 to 10,000
 * @param enhance {@code Enhanced...Stream.of} of the primitive
 * @param intermediates every intermediate operation with the enhanced type it returns
 * @param terminals terminal operations of each kind
 * @param collectThreeArguments the JDK's three-argument {@code collect} into a list of the boxed elements
 * @param collectWithCollector {@code collect(collector)} into a list of the boxed elements, on an enhanced stream
 * @param collectorParts the three functions handed to {@code of} followed by the three the collector returns
 * @param nullPartCalls calls of {@code of} with one part null, by the name of that part
 * @param collectNull {@code collect((collector) null)} on an enhanced stream
 * @param ofNull {@code of(null)}
 * @param concurrentFlags {@code concurrent()} of a collector made by {@code of} and of one made by
 *     {@code ofConcurrent}, in that order
 * @param nullConcurrentPartCalls calls of {@code ofConcurrent} with one part null, by the name of that part
 * @param countedCollect collects 1 to 10,000 with a queue as the container, plain or concurrent, on a sequential or a
 *     parallel enhanced stream, and returns the number of supplier calls, the number of combiner calls and the sorted
 *     elements of the container
 */
record PrimitiveStreamKit(String name, Class<?> enhancedType, Supplier<BaseStream<?, ?>> source,
        Supplier<BaseStream<?, ?>> largeSource, Function<BaseStream<?, ?>, BaseStream<?, ?>> enhance,
        List<StreamCase> intermediates, List<TerminalCase> terminals,
        Function<BaseStream<?, ?>, Object> collectThreeArguments,
        Function<BaseStream<?, ?>, Object> collectWithCollector, Supplier<List<Object>> collectorParts,
        Map<String, Runnable> nullPartCalls, Function<BaseStream<?, ?>, Object> collectNull, Runnable ofNull,
        Supplier<List<Boolean>> concurrentFlags, Map<String, Runnable> nullConcurrentPartCalls,
        CountedCollect countedCollect) {

    @Override
    public String toString() {
        return name;
    }
}
