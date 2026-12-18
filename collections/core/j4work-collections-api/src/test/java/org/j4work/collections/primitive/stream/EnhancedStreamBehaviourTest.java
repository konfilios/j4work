package org.j4work.collections.primitive.stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.BaseStream;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * An enhanced stream behaves as the JDK stream it wraps: every intermediate operation returns the enhanced type with
 * the elements the JDK gives for the same call, every kind of terminal operation gives the JDK's result, {@code of}
 * returns an enhanced stream as it is and rejects null, closing runs the close handlers, and a parallel stream sums as
 * a sequential one does.
 */
class EnhancedStreamBehaviourTest {

    private static Stream<PrimitiveStreamKit> kits() {
        return PrimitiveStreamKits.all().stream();
    }

    @ParameterizedTest
    @MethodSource("kits")
    void everyIntermediateOperationReturnsTheEnhancedTypeWithTheJdkElements(PrimitiveStreamKit kit) {
        for (final StreamCase streamCase : kit.intermediates()) {
            final BaseStream<?, ?> actual = streamCase.operation().apply(kit.enhance().apply(kit.source().get()));
            final BaseStream<?, ?> expected = streamCase.operation().apply(kit.source().get());
            assertInstanceOf(streamCase.resultType(), actual, kit.name() + " " + streamCase.name());
            assertEquals(elements(expected), elements(actual), kit.name() + " " + streamCase.name());
        }
    }

    @ParameterizedTest
    @MethodSource("kits")
    void everyTerminalOperationGivesTheJdkResult(PrimitiveStreamKit kit) {
        for (final TerminalCase terminalCase : kit.terminals()) {
            final Object actual = terminalCase.operation().apply(kit.enhance().apply(kit.source().get()));
            final Object expected = terminalCase.operation().apply(kit.source().get());
            assertNotNull(expected, kit.name() + " " + terminalCase.name());
            assertEquals(expected, actual, kit.name() + " " + terminalCase.name());
        }
    }

    @ParameterizedTest
    @MethodSource("kits")
    void ofReturnsAnEnhancedStreamAsItIs(PrimitiveStreamKit kit) {
        final BaseStream<?, ?> enhanced = kit.enhance().apply(kit.source().get());
        assertInstanceOf(kit.enhancedType(), enhanced);
        assertSame(enhanced, kit.enhance().apply(enhanced));
    }

    @ParameterizedTest
    @MethodSource("kits")
    void ofRejectsNullNamingTheParameter(PrimitiveStreamKit kit) {
        final NullPointerException failure = assertThrows(NullPointerException.class, kit.ofNull()::run);
        assertTrue(failure.getMessage().contains("stream"), failure.getMessage());
    }

    @ParameterizedTest
    @MethodSource("kits")
    void closeRunsTheCloseHandler(PrimitiveStreamKit kit) {
        final AtomicInteger closed = new AtomicInteger();
        final BaseStream<?, ?> stream = kit.enhance().apply(kit.source().get()).onClose(closed::incrementAndGet);
        assertInstanceOf(kit.enhancedType(), stream);
        stream.close();
        assertEquals(1, closed.get(), kit.name());
    }

    @ParameterizedTest
    @MethodSource("kits")
    void aParallelStreamSumsAsASequentialOneDoes(PrimitiveStreamKit kit) {
        final TerminalCase sum = kit.terminals().get(0);
        assertEquals("sum", sum.name());
        final BaseStream<?, ?> parallel = kit.enhance().apply(kit.largeSource().get()).parallel();
        assertInstanceOf(kit.enhancedType(), parallel);
        assertTrue(parallel.isParallel(), kit.name());
        assertEquals(sum.operation().apply(kit.largeSource().get()), sum.operation().apply(parallel), kit.name());
    }

    private static List<Object> elements(BaseStream<?, ?> stream) {
        final List<Object> elements = new ArrayList<>();
        if (stream instanceof IntStream ints) {
            elements.addAll(ints.boxed().toList());
        } else if (stream instanceof LongStream longs) {
            elements.addAll(longs.boxed().toList());
        } else if (stream instanceof DoubleStream doubles) {
            elements.addAll(doubles.boxed().toList());
        } else {
            throw new AssertionError("not a primitive stream: " + stream);
        }
        return elements;
    }
}
