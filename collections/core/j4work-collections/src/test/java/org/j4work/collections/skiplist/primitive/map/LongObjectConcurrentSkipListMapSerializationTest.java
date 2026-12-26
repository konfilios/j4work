// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

/**
 * The serial form of the skip list map to objects: a round trip through the proxy, the form itself as a hand-built
 * stream, the streams that are refused (keys out of order, a key twice, a null value, a cut stream), a value that is
 * not serializable, a subclass without a serial form of its own, and writing while other threads change the map.
 */
class LongObjectConcurrentSkipListMapSerializationTest {

    private static final int THOUSAND_AND_ONE = 1001;

    private static final int FIXED_HALF = 500;

    private static final int CHURN_FIRST = 1000;

    private static final int CHURN_LAST = 1999;

    private static final int WRITES = 40;

    private static final long TIMEOUT_SECONDS = 60L;

    @Test
    void anEmptyMapRoundTrips() throws IOException, ClassNotFoundException {
        final LongObjectConcurrentSkipListMap<String> empty = new LongObjectConcurrentSkipListMap<>();

        final LongObjectConcurrentSkipListMap<String> copy = roundTrip(empty);

        assertEquals(0, copy.size());
        assertTrue(copy.isEmpty());
    }

    @Test
    void aMapOfOneMappingRoundTrips() throws IOException, ClassNotFoundException {
        final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
        map.put(42, "minus seven");

        final LongObjectConcurrentSkipListMap<String> copy = roundTrip(map);

        assertEquals(LongObjectConcurrentSkipListMap.class, copy.getClass());
        assertArrayEquals(new long[] {42}, copy.keysToArray());
        assertArrayEquals(new String[] {"minus seven"}, copy.valuesToArray(new String[0]));
    }

    @Test
    void aThousandMappingsRoundTripInTheSameOrder() throws IOException, ClassNotFoundException {
        final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
        map.put(Long.MIN_VALUE, "1");
        map.put(0, "2");
        map.put(Long.MAX_VALUE, "3");
        for (long key = -499; key < 500; key += 1) {
            map.put(key * 3, String.valueOf(key * 5));
        }

        final LongObjectConcurrentSkipListMap<String> copy = roundTrip(map);

        assertEquals(THOUSAND_AND_ONE, copy.size());
        assertArrayEquals(map.keysToArray(), copy.keysToArray());
        assertArrayEquals(map.valuesToArray(new String[0]), copy.valuesToArray(new String[0]));
        assertEquals(map, copy);
        assertEquals("3", copy.get(Long.MAX_VALUE));
        assertEquals("1", copy.get(Long.MIN_VALUE));
    }

    @Test
    void theCopyIsIndependentOfTheOriginal() throws IOException, ClassNotFoundException {
        final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
        map.put(1, "10");
        map.put(2, "20");
        final LongObjectConcurrentSkipListMap<String> copy = roundTrip(map);

        copy.put(3, "30");
        copy.put(2, "21");
        map.remove(1);

        assertArrayEquals(new long[] {2}, map.keysToArray());
        assertArrayEquals(new String[] {"20"}, map.valuesToArray(new String[0]));
        assertArrayEquals(new long[] {1, 2, 3}, copy.keysToArray());
        assertArrayEquals(new String[] {"10", "21", "30"}, copy.valuesToArray(new String[0]));
    }

    @Test
    void aHandBuiltFormIsReadIntoTheExpectedMap() throws IOException, ClassNotFoundException {
        final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();

        try (ObjectInputStream stream = streamOfMappings(false, 1, "10", 2, "20", 3, "30")) {
            map.readEntries(stream);
        }

        assertArrayEquals(new long[] {1, 2, 3}, map.keysToArray());
        assertArrayEquals(new String[] {"10", "20", "30"}, map.valuesToArray(new String[0]));
    }

    @Test
    void aWrittenMapHasTheFormWithoutACount() throws IOException {
        final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
        map.put(1, "10");
        map.put(2, "20");
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            map.writeEntries(out);
        }
        final ByteArrayOutputStream expected = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(expected)) {
            out.writeBoolean(true);
            out.writeLong(1);
            out.writeObject("10");
            out.writeBoolean(true);
            out.writeLong(2);
            out.writeObject("20");
            out.writeBoolean(false);
        }

        assertArrayEquals(expected.toByteArray(), bytes.toByteArray());
    }

    @Test
    void keysOutOfOrderAreRefused() throws IOException {
        try (ObjectInputStream stream = streamOfMappings(false, 5, "50", 3, "30")) {
            final InvalidObjectException failure = assertThrows(InvalidObjectException.class,
                    () -> new LongObjectConcurrentSkipListMap<String>().readEntries(stream));
            assertEquals("keys must ascend strictly, but 3 follows 5", failure.getMessage());
        }
    }

    @Test
    void aKeyTwiceIsRefused() throws IOException {
        try (ObjectInputStream stream = streamOfMappings(false, 4, "40", 4, "41")) {
            final InvalidObjectException failure = assertThrows(InvalidObjectException.class,
                    () -> new LongObjectConcurrentSkipListMap<String>().readEntries(stream));
            assertEquals("keys must ascend strictly, but 4 follows 4", failure.getMessage());
        }
    }

    @Test
    void aStreamCutBeforeTheTerminatorFailsWithAnEndOfFile() throws IOException {
        try (ObjectInputStream stream = streamOfMappings(true, 1, "10", 2, "20")) {
            assertThrows(EOFException.class, () -> new LongObjectConcurrentSkipListMap<String>().readEntries(stream));
        }
    }

    @Test
    void aNullValueInTheStreamIsRefused() throws IOException {
        try (ObjectInputStream stream = streamOfMappings(false, 1, null)) {
            final InvalidObjectException failure = assertThrows(InvalidObjectException.class,
                    () -> new LongObjectConcurrentSkipListMap<String>().readEntries(stream));
            assertEquals("the value of the key 1 is null, but a map holds no null value", failure.getMessage());
        }
    }

    @Test
    void aValueThatIsNotSerializableFailsTheWriteNamingItsClass() throws IOException {
        final LongObjectConcurrentSkipListMap<Object> map = new LongObjectConcurrentSkipListMap<>();
        map.put(7, new Object());
        try (ObjectOutputStream stream = new ObjectOutputStream(new ByteArrayOutputStream())) {
            final NotSerializableException failure = assertThrows(NotSerializableException.class,
                    () -> stream.writeObject(map));
            assertEquals(Object.class.getName(), failure.getMessage());
        }
    }

    @Test
    void aSubclassWithoutASerialFormFailsAtWriteNamingTheSubclass() throws IOException {
        try (ObjectOutputStream stream = new ObjectOutputStream(new ByteArrayOutputStream())) {
            final NotSerializableException failure = assertThrows(NotSerializableException.class,
                    () -> stream.writeObject(new PlainLongObjectSkipListMapSubclass()));
            assertEquals(PlainLongObjectSkipListMapSubclass.class.getName(), failure.getMessage());
        }
    }

    @Test
    void everyStreamWrittenDuringChangesHoldsTheFixedHalfInOrder() throws Exception {
        final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
        for (long key = 0; key < FIXED_HALF; key++) {
            map.put(key, String.valueOf(key * 2));
        }
        final AtomicBoolean writingDone = new AtomicBoolean();
        final Callable<Integer> churn = () -> {
            int rounds = 0;
            while (!writingDone.get()) {
                for (long key = CHURN_FIRST; key <= CHURN_LAST; key++) {
                    map.put(key, String.valueOf(key));
                }
                for (long key = CHURN_FIRST; key <= CHURN_LAST; key++) {
                    map.remove(key);
                }
                rounds++;
            }
            return rounds;
        };
        final Callable<Integer> writer = () -> {
            for (int write = 0; write < WRITES; write++) {
                assertFixedHalfInOrder(roundTrip(map));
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

    private static void assertFixedHalfInOrder(LongObjectConcurrentSkipListMap<String> copy) {
        final long[] expected = {0};
        copy.forEach((key, value) -> {
            if (key < FIXED_HALF) {
                assertEquals(expected[0], key);
                assertEquals(String.valueOf(key * 2), value);
                expected[0]++;
            }
        });
        assertEquals(FIXED_HALF, expected[0], "the whole fixed half is in the stream");
    }

    private static ObjectInputStream streamOfMappings(boolean cutBeforeTerminator, Object... keysAndValues)
            throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            for (int index = 0; index < keysAndValues.length; index += 2) {
                out.writeBoolean(true);
                out.writeLong(((Number) keysAndValues[index]).longValue());
                out.writeObject(keysAndValues[index + 1]);
            }
            if (!cutBeforeTerminator) {
                out.writeBoolean(false);
            }
        }
        return new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()));
    }

    private static <V> LongObjectConcurrentSkipListMap<V> roundTrip(LongObjectConcurrentSkipListMap<V> original)
            throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(original);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            @SuppressWarnings("unchecked") // The stream was written from a map of the same value type
            final LongObjectConcurrentSkipListMap<V> copy = (LongObjectConcurrentSkipListMap<V>) in.readObject();
            return copy;
        }
    }
}
