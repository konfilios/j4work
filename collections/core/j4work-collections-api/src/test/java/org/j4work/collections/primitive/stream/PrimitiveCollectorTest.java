package org.j4work.collections.primitive.stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.stream.BaseStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The collectors of int, long and double: {@code of} keeps the three functions it was given and reports a missing one
 * by name, and {@code collect(collector)} gives what the JDK's three-argument {@code collect} gives, sequentially and
 * in parallel, and rejects a null collector.
 */
class PrimitiveCollectorTest {

    private static Stream<PrimitiveStreamKit> kits() {
        return PrimitiveStreamKits.all().stream();
    }

    @ParameterizedTest
    @MethodSource("kits")
    void ofReturnsTheThreePartsItWasGiven(PrimitiveStreamKit kit) {
        final List<Object> parts = kit.collectorParts().get();
        assertSame(parts.get(0), parts.get(3), kit.name() + " supplier");
        assertSame(parts.get(1), parts.get(4), kit.name() + " accumulator");
        assertSame(parts.get(2), parts.get(5), kit.name() + " combiner");
    }

    @ParameterizedTest
    @MethodSource("kits")
    void aNullPartIsReportedByName(PrimitiveStreamKit kit) {
        for (final Map.Entry<String, Runnable> call : kit.nullPartCalls().entrySet()) {
            final NullPointerException failure = assertThrows(NullPointerException.class, call.getValue()::run);
            assertTrue(failure.getMessage().contains(call.getKey()),
                    kit.name() + ": the message of a null " + call.getKey() + " is " + failure.getMessage());
        }
    }

    @ParameterizedTest
    @MethodSource("kits")
    void collectWithACollectorEqualsTheThreeArgumentCollect(PrimitiveStreamKit kit) {
        final Object expected = kit.collectThreeArguments().apply(kit.largeSource().get());
        assertEquals(expected, kit.collectWithCollector().apply(kit.enhance().apply(kit.largeSource().get())),
                kit.name() + " sequential");
    }

    @ParameterizedTest
    @MethodSource("kits")
    void collectWithACollectorEqualsTheThreeArgumentCollectInParallel(PrimitiveStreamKit kit) {
        final BaseStream<?, ?> jdkParallel = kit.largeSource().get().parallel();
        final Object expected = kit.collectThreeArguments().apply(jdkParallel);
        final BaseStream<?, ?> enhancedParallel = kit.enhance().apply(kit.largeSource().get()).parallel();
        assertEquals(expected, kit.collectWithCollector().apply(enhancedParallel), kit.name() + " parallel");
    }

    @ParameterizedTest
    @MethodSource("kits")
    void aNullCollectorIsRejectedNamingTheParameter(PrimitiveStreamKit kit) {
        final BaseStream<?, ?> stream = kit.enhance().apply(kit.source().get());
        final NullPointerException failure =
                assertThrows(NullPointerException.class, () -> kit.collectNull().apply(stream));
        assertTrue(failure.getMessage().contains("collector"), failure.getMessage());
    }

    @ParameterizedTest
    @MethodSource("kits")
    void ofIsPlainAndOfConcurrentIsConcurrent(PrimitiveStreamKit kit) {
        assertEquals(List.of(false, true), kit.concurrentFlags().get(), kit.name());
    }

    @ParameterizedTest
    @MethodSource("kits")
    void aNullPartOfAConcurrentCollectorIsReportedByName(PrimitiveStreamKit kit) {
        for (final Map.Entry<String, Runnable> call : kit.nullConcurrentPartCalls().entrySet()) {
            final NullPointerException failure = assertThrows(NullPointerException.class, call.getValue()::run);
            assertTrue(failure.getMessage().contains(call.getKey()),
                    kit.name() + ": the message of a null " + call.getKey() + " is " + failure.getMessage());
        }
    }

    @ParameterizedTest
    @MethodSource("kits")
    void aParallelStreamWithAConcurrentCollectorUsesOneContainerAndNoCombiner(PrimitiveStreamKit kit) {
        final List<Object> counted = kit.countedCollect().collect(true, true);
        assertEquals(1, counted.get(0), kit.name() + " supplier calls");
        assertEquals(0, counted.get(1), kit.name() + " combiner calls");
        assertEquals(kit.collectThreeArguments().apply(kit.largeSource().get()), counted.get(2),
                kit.name() + " elements");
    }

    @ParameterizedTest
    @MethodSource("kits")
    void aParallelStreamWithAPlainCollectorStillMergesThroughTheCombiner(PrimitiveStreamKit kit) {
        final List<Object> counted = kit.countedCollect().collect(false, true);
        final int supplierCalls = (Integer) counted.get(0);
        final int combinerCalls = (Integer) counted.get(1);
        assertEquals(supplierCalls - 1, combinerCalls, kit.name() + " every container but one is merged");
        assertEquals(kit.collectThreeArguments().apply(kit.largeSource().get()), counted.get(2),
                kit.name() + " elements");
    }

    @ParameterizedTest
    @MethodSource("kits")
    void aSequentialStreamWithAConcurrentCollectorGivesTheSameElements(PrimitiveStreamKit kit) {
        final List<Object> counted = kit.countedCollect().collect(true, false);
        assertEquals(1, counted.get(0), kit.name() + " supplier calls");
        assertEquals(0, counted.get(1), kit.name() + " combiner calls");
        assertEquals(kit.collectThreeArguments().apply(kit.largeSource().get()), counted.get(2),
                kit.name() + " elements");
    }
}
