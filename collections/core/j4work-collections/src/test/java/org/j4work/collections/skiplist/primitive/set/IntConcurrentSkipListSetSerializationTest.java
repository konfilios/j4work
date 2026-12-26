// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

/**
 * The serial form of the skip list set: a round trip through the proxy, the form itself as a hand-built stream, the
 * streams that are refused, a subclass without a serial form of its own, a subclass in another package that brings
 * one, and writing while other threads change the set.
 */
class IntConcurrentSkipListSetSerializationTest {

    private static final int THOUSAND_AND_ONE = 1001;

    private static final int FIXED_HALF = 500;

    private static final int CHURN_FIRST = 1000;

    private static final int CHURN_LAST = 1999;

    private static final int WRITES = 40;

    private static final long TIMEOUT_SECONDS = 60L;

    @Test
    void anEmptySetRoundTrips() throws IOException, ClassNotFoundException {
        final IntConcurrentSkipListSet empty = new IntConcurrentSkipListSet();

        final IntConcurrentSkipListSet copy = roundTrip(empty, IntConcurrentSkipListSet.class);

        assertEquals(0, copy.size());
        assertTrue(copy.isEmpty());
    }

    @Test
    void aSetOfOneElementRoundTrips() throws IOException, ClassNotFoundException {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        set.add(42);

        final IntConcurrentSkipListSet copy = roundTrip(set, IntConcurrentSkipListSet.class);

        assertEquals(IntConcurrentSkipListSet.class, copy.getClass());
        assertArrayEquals(new int[] {42}, copy.toArray());
    }

    @Test
    void aThousandElementsRoundTripInTheSameOrder() throws IOException, ClassNotFoundException {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        set.add(Integer.MIN_VALUE);
        set.add(0);
        set.add(Integer.MAX_VALUE);
        for (int element = -499; element < 500; element += 1) {
            set.add(element * 3);
        }

        final IntConcurrentSkipListSet copy = roundTrip(set, IntConcurrentSkipListSet.class);

        assertEquals(set.size(), copy.size());
        assertEquals(THOUSAND_AND_ONE, copy.size());
        assertArrayEquals(set.toArray(), copy.toArray());
        assertEquals(set, copy);
        assertTrue(copy.contains(Integer.MIN_VALUE) && copy.contains(0) && copy.contains(Integer.MAX_VALUE));
    }

    @Test
    void theCopyIsIndependentOfTheOriginal() throws IOException, ClassNotFoundException {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        set.add(1);
        set.add(2);
        final IntConcurrentSkipListSet copy = roundTrip(set, IntConcurrentSkipListSet.class);

        copy.add(3);
        set.remove(1);

        assertArrayEquals(new int[] {2}, set.toArray());
        assertArrayEquals(new int[] {1, 2, 3}, copy.toArray());
    }

    @Test
    void aHandBuiltFormIsReadIntoTheExpectedSet() throws IOException {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();

        try (ObjectInputStream stream = streamOfElements(false, 1, 2, 3)) {
            set.readElements(stream);
        }

        assertArrayEquals(new int[] {1, 2, 3}, set.toArray());
    }

    @Test
    void aWrittenSetHasTheFormWithoutACount() throws IOException {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        set.add(1);
        set.add(2);
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            set.writeElements(out);
        }
        final ByteArrayOutputStream expected = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(expected)) {
            out.writeBoolean(true);
            out.writeInt(1);
            out.writeBoolean(true);
            out.writeInt(2);
            out.writeBoolean(false);
        }

        assertArrayEquals(expected.toByteArray(), bytes.toByteArray());
    }

    @Test
    void elementsOutOfOrderAreRefused() throws IOException {
        try (ObjectInputStream stream = streamOfElements(false, 5, 3)) {
            final InvalidObjectException failure = assertThrows(InvalidObjectException.class,
                    () -> new IntConcurrentSkipListSet().readElements(stream));
            assertEquals("elements must ascend strictly, but 3 follows 5", failure.getMessage());
        }
    }

    @Test
    void anElementTwiceIsRefused() throws IOException {
        try (ObjectInputStream stream = streamOfElements(false, 4, 4)) {
            final InvalidObjectException failure = assertThrows(InvalidObjectException.class,
                    () -> new IntConcurrentSkipListSet().readElements(stream));
            assertEquals("elements must ascend strictly, but 4 follows 4", failure.getMessage());
        }
    }

    @Test
    void aStreamCutBeforeTheTerminatorFailsWithAnEndOfFile() throws IOException {
        try (ObjectInputStream stream = streamOfElements(true, 1, 2)) {
            assertThrows(EOFException.class, () -> new IntConcurrentSkipListSet().readElements(stream));
        }
    }

    @Test
    void aSubclassWithoutASerialFormFailsAtWriteNamingTheSubclass() throws IOException {
        try (ObjectOutputStream stream = new ObjectOutputStream(new ByteArrayOutputStream())) {
            final NotSerializableException failure = assertThrows(NotSerializableException.class,
                    () -> stream.writeObject(new PlainIntSkipListSetSubclass()));
            assertEquals(PlainIntSkipListSetSubclass.class.getName(), failure.getMessage());
        }
    }

    @Test
    void everyStreamWrittenDuringChangesHoldsTheFixedHalfInOrder() throws Exception {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        for (int element = 0; element < FIXED_HALF; element++) {
            set.add(element);
        }
        final AtomicBoolean writingDone = new AtomicBoolean();
        final Callable<Integer> churn = () -> {
            int rounds = 0;
            while (!writingDone.get()) {
                for (int element = CHURN_FIRST; element <= CHURN_LAST; element++) {
                    set.add(element);
                }
                for (int element = CHURN_FIRST; element <= CHURN_LAST; element++) {
                    set.remove(element);
                }
                rounds++;
            }
            return rounds;
        };
        final Callable<Integer> writer = () -> {
            for (int write = 0; write < WRITES; write++) {
                final IntConcurrentSkipListSet copy = roundTrip(set, IntConcurrentSkipListSet.class);
                assertFixedHalfInOrder(copy);
            }
            writingDone.set(true);
            return WRITES;
        };

        final ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            final Future<Integer> churned = executor.submit(churn);
            final Future<Integer> written = executor.submit(writer);
            assertEquals(WRITES, written.get(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            assertTrue(churned.get(TIMEOUT_SECONDS, TimeUnit.SECONDS) >= 0);
        } finally {
            writingDone.set(true);
            executor.shutdownNow();
        }
    }

    private static void assertFixedHalfInOrder(IntConcurrentSkipListSet copy) {
        final List<Integer> found = new ArrayList<>();
        copy.forEach(found::add);
        int expected = 0;
        int previous = -1;
        for (final int element : found) {
            assertTrue(element > previous, "ascending: " + previous + " then " + element);
            previous = element;
            if (element < FIXED_HALF) {
                assertEquals(expected, element);
                expected++;
            }
        }
        assertEquals(FIXED_HALF, expected, "the whole fixed half is in the stream");
        assertFalse(found.isEmpty());
    }

    private static ObjectInputStream streamOfElements(boolean cutBeforeTerminator, int... elements)
            throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            for (final int element : elements) {
                out.writeBoolean(true);
                out.writeInt(element);
            }
            if (!cutBeforeTerminator) {
                out.writeBoolean(false);
            }
        }
        return new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()));
    }

    private static <T> T roundTrip(T original, Class<T> type) throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(original);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return type.cast(in.readObject());
        }
    }
}
