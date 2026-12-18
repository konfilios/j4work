package org.j4work.collections.chm;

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
import java.util.List;
import org.j4work.collections.chm.extension.OutsideIntIntMap;
import org.j4work.collections.chm.extension.OutsideIntObjectMap;
import org.j4work.collections.chm.extension.OutsideIntSet;
import org.j4work.collections.chm.extension.PlainIntConcurrentHashSetSubclass;
import org.j4work.collections.chm.extension.PlainIntDoubleConcurrentHashMapSubclass;
import org.j4work.collections.chm.extension.PlainIntIntConcurrentHashMapSubclass;
import org.j4work.collections.chm.extension.PlainIntLongConcurrentHashMapSubclass;
import org.j4work.collections.chm.extension.PlainIntObjectConcurrentHashMapSubclass;
import org.j4work.collections.chm.extension.PlainLongConcurrentHashSetSubclass;
import org.j4work.collections.chm.extension.PlainLongDoubleConcurrentHashMapSubclass;
import org.j4work.collections.chm.extension.PlainLongIntConcurrentHashMapSubclass;
import org.j4work.collections.chm.extension.PlainLongLongConcurrentHashMapSubclass;
import org.j4work.collections.chm.extension.PlainLongObjectConcurrentHashMapSubclass;
import org.j4work.collections.chm.primitive.map.IntDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.j4work.collections.chm.primitive.set.LongConcurrentHashSet;
import org.junit.jupiter.api.Test;

/**
 * The ten primitive maps and sets are serializable through their serial forms: each round trips an empty and a filled
 * collection with a non-default table policy, a plain subclass is refused when it is written, and a subclass in
 * another package that brings its own serial form uses the protected write and read methods of its base.
 */
class PrimitiveSerializationTest {

    private static final TablePolicy POLICY = TablePolicy.DEFAULT.withInitialTableLength(64)
            .withGrowthLoadFactor(0.5f).withShrinkOnClear(true);

    @Test
    void intIntMapRoundTripsEmptyAndFilled() throws IOException, ClassNotFoundException {
        final IntIntConcurrentHashMap empty = roundTrip(new IntIntConcurrentHashMap(POLICY));
        assertEquals(0, empty.size());
        assertEquals(POLICY, empty.policy());

        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap(POLICY);
        map.put(1, 10);
        map.put(2, 20);
        map.put(3, 30);
        final IntIntConcurrentHashMap copy = roundTrip(map);

        assertEquals(IntIntConcurrentHashMap.class, copy.getClass());
        assertEquals(3, copy.size());
        assertEquals(10, copy.getOrDefault(1, -1));
        assertEquals(20, copy.getOrDefault(2, -1));
        assertEquals(30, copy.getOrDefault(3, -1));
        assertEquals(POLICY, copy.policy());
    }

    @Test
    void intLongMapRoundTripsEmptyAndFilled() throws IOException, ClassNotFoundException {
        final IntLongConcurrentHashMap empty = roundTrip(new IntLongConcurrentHashMap(POLICY));
        assertEquals(0, empty.size());
        assertEquals(POLICY, empty.policy());

        final IntLongConcurrentHashMap map = new IntLongConcurrentHashMap(POLICY);
        map.put(1, 10L);
        map.put(2, 20L);
        map.put(3, 30L);
        final IntLongConcurrentHashMap copy = roundTrip(map);

        assertEquals(IntLongConcurrentHashMap.class, copy.getClass());
        assertEquals(3, copy.size());
        assertEquals(10L, copy.getOrDefault(1, -1L));
        assertEquals(20L, copy.getOrDefault(2, -1L));
        assertEquals(30L, copy.getOrDefault(3, -1L));
        assertEquals(POLICY, copy.policy());
    }

    @Test
    void intDoubleMapRoundTripsEmptyAndFilled() throws IOException, ClassNotFoundException {
        final IntDoubleConcurrentHashMap empty = roundTrip(new IntDoubleConcurrentHashMap(POLICY));
        assertEquals(0, empty.size());
        assertEquals(POLICY, empty.policy());

        final IntDoubleConcurrentHashMap map = new IntDoubleConcurrentHashMap(POLICY);
        map.put(1, 10.5);
        map.put(2, 20.5);
        map.put(3, 30.5);
        final IntDoubleConcurrentHashMap copy = roundTrip(map);

        assertEquals(IntDoubleConcurrentHashMap.class, copy.getClass());
        assertEquals(3, copy.size());
        assertEquals(10.5, copy.getOrDefault(1, -1.0));
        assertEquals(20.5, copy.getOrDefault(2, -1.0));
        assertEquals(30.5, copy.getOrDefault(3, -1.0));
        assertEquals(POLICY, copy.policy());
    }

    @Test
    void intObjectMapRoundTripsEmptyAndFilled() throws IOException, ClassNotFoundException {
        final IntObjectConcurrentHashMap<String> empty = roundTrip(new IntObjectConcurrentHashMap<>(POLICY));
        assertEquals(0, empty.size());
        assertEquals(POLICY, empty.policy());

        final IntObjectConcurrentHashMap<String> map = new IntObjectConcurrentHashMap<>(POLICY);
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        final IntObjectConcurrentHashMap<String> copy = roundTrip(map);

        assertEquals(IntObjectConcurrentHashMap.class, copy.getClass());
        assertEquals(3, copy.size());
        assertEquals("one", copy.getOrDefault(1, "absent"));
        assertEquals("two", copy.getOrDefault(2, "absent"));
        assertEquals("three", copy.getOrDefault(3, "absent"));
        assertEquals(POLICY, copy.policy());
    }

    @Test
    void intSetRoundTripsEmptyAndFilled() throws IOException, ClassNotFoundException {
        final IntConcurrentHashSet empty = roundTrip(new IntConcurrentHashSet(POLICY));
        assertEquals(0, empty.size());
        assertEquals(POLICY, empty.policy());

        final IntConcurrentHashSet set = new IntConcurrentHashSet(POLICY);
        set.add(1);
        set.add(2);
        set.add(3);
        final IntConcurrentHashSet copy = roundTrip(set);

        assertEquals(IntConcurrentHashSet.class, copy.getClass());
        assertEquals(3, copy.size());
        assertTrue(copy.contains(1) && copy.contains(2) && copy.contains(3));
        assertEquals(POLICY, copy.policy());
    }

    @Test
    void longIntMapRoundTripsEmptyAndFilled() throws IOException, ClassNotFoundException {
        final LongIntConcurrentHashMap empty = roundTrip(new LongIntConcurrentHashMap(POLICY));
        assertEquals(0, empty.size());
        assertEquals(POLICY, empty.policy());

        final LongIntConcurrentHashMap map = new LongIntConcurrentHashMap(POLICY);
        map.put(1L, 10);
        map.put(2L, 20);
        map.put(3L, 30);
        final LongIntConcurrentHashMap copy = roundTrip(map);

        assertEquals(LongIntConcurrentHashMap.class, copy.getClass());
        assertEquals(3, copy.size());
        assertEquals(10, copy.getOrDefault(1L, -1));
        assertEquals(20, copy.getOrDefault(2L, -1));
        assertEquals(30, copy.getOrDefault(3L, -1));
        assertEquals(POLICY, copy.policy());
    }

    @Test
    void longLongMapRoundTripsEmptyAndFilled() throws IOException, ClassNotFoundException {
        final LongLongConcurrentHashMap empty = roundTrip(new LongLongConcurrentHashMap(POLICY));
        assertEquals(0, empty.size());
        assertEquals(POLICY, empty.policy());

        final LongLongConcurrentHashMap map = new LongLongConcurrentHashMap(POLICY);
        map.put(1L, 10L);
        map.put(2L, 20L);
        map.put(3L, 30L);
        final LongLongConcurrentHashMap copy = roundTrip(map);

        assertEquals(LongLongConcurrentHashMap.class, copy.getClass());
        assertEquals(3, copy.size());
        assertEquals(10L, copy.getOrDefault(1L, -1L));
        assertEquals(20L, copy.getOrDefault(2L, -1L));
        assertEquals(30L, copy.getOrDefault(3L, -1L));
        assertEquals(POLICY, copy.policy());
    }

    @Test
    void longDoubleMapRoundTripsEmptyAndFilled() throws IOException, ClassNotFoundException {
        final LongDoubleConcurrentHashMap empty = roundTrip(new LongDoubleConcurrentHashMap(POLICY));
        assertEquals(0, empty.size());
        assertEquals(POLICY, empty.policy());

        final LongDoubleConcurrentHashMap map = new LongDoubleConcurrentHashMap(POLICY);
        map.put(1L, 10.5);
        map.put(2L, 20.5);
        map.put(3L, 30.5);
        final LongDoubleConcurrentHashMap copy = roundTrip(map);

        assertEquals(LongDoubleConcurrentHashMap.class, copy.getClass());
        assertEquals(3, copy.size());
        assertEquals(10.5, copy.getOrDefault(1L, -1.0));
        assertEquals(20.5, copy.getOrDefault(2L, -1.0));
        assertEquals(30.5, copy.getOrDefault(3L, -1.0));
        assertEquals(POLICY, copy.policy());
    }

    @Test
    void longObjectMapRoundTripsEmptyAndFilled() throws IOException, ClassNotFoundException {
        final LongObjectConcurrentHashMap<String> empty = roundTrip(new LongObjectConcurrentHashMap<>(POLICY));
        assertEquals(0, empty.size());
        assertEquals(POLICY, empty.policy());

        final LongObjectConcurrentHashMap<String> map = new LongObjectConcurrentHashMap<>(POLICY);
        map.put(1L, "one");
        map.put(2L, "two");
        map.put(3L, "three");
        final LongObjectConcurrentHashMap<String> copy = roundTrip(map);

        assertEquals(LongObjectConcurrentHashMap.class, copy.getClass());
        assertEquals(3, copy.size());
        assertEquals("one", copy.getOrDefault(1L, "absent"));
        assertEquals("two", copy.getOrDefault(2L, "absent"));
        assertEquals("three", copy.getOrDefault(3L, "absent"));
        assertEquals(POLICY, copy.policy());
    }

    @Test
    void longSetRoundTripsEmptyAndFilled() throws IOException, ClassNotFoundException {
        final LongConcurrentHashSet empty = roundTrip(new LongConcurrentHashSet(POLICY));
        assertEquals(0, empty.size());
        assertEquals(POLICY, empty.policy());

        final LongConcurrentHashSet set = new LongConcurrentHashSet(POLICY);
        set.add(1L);
        set.add(2L);
        set.add(3L);
        final LongConcurrentHashSet copy = roundTrip(set);

        assertEquals(LongConcurrentHashSet.class, copy.getClass());
        assertEquals(3, copy.size());
        assertTrue(copy.contains(1L) && copy.contains(2L) && copy.contains(3L));
        assertEquals(POLICY, copy.policy());
    }

    @Test
    void aPlainSubclassOfEachPrimitiveClassFailsAtWrite() throws IOException {
        final List<Object> subclasses = List.of(
            new PlainIntIntConcurrentHashMapSubclass(),
            new PlainIntLongConcurrentHashMapSubclass(),
            new PlainIntDoubleConcurrentHashMapSubclass(),
            new PlainIntObjectConcurrentHashMapSubclass(),
            new PlainLongIntConcurrentHashMapSubclass(),
            new PlainLongLongConcurrentHashMapSubclass(),
            new PlainLongDoubleConcurrentHashMapSubclass(),
            new PlainLongObjectConcurrentHashMapSubclass(),
            new PlainIntConcurrentHashSetSubclass(),
            new PlainLongConcurrentHashSetSubclass());

        assertEquals(10, subclasses.size());
        for (final Object subclass : subclasses) {
            try (ObjectOutputStream stream = new ObjectOutputStream(new ByteArrayOutputStream())) {
                final NotSerializableException failure =
                        assertThrows(NotSerializableException.class, () -> stream.writeObject(subclass));
                assertEquals(subclass.getClass().getName(), failure.getMessage());
            }
        }
    }

    @Test
    void anOutsideIntIntMapRoundTripsThroughItsOwnSerialForm() throws IOException, ClassNotFoundException {
        final OutsideIntIntMap map = new OutsideIntIntMap(POLICY);
        map.put(1, 10);
        map.put(2, 20);
        map.put(3, 30);

        final OutsideIntIntMap copy = roundTrip(map);

        assertEquals(OutsideIntIntMap.class, copy.getClass());
        assertEquals(3L, copy.entryTotal());
        assertEquals(20, copy.get(2, -1));
        assertEquals(POLICY, copy.policy());
    }

    @Test
    void anOutsideIntSetRoundTripsThroughItsOwnSerialForm() throws IOException, ClassNotFoundException {
        final OutsideIntSet set = new OutsideIntSet(POLICY);
        set.add(1);
        set.add(2);
        set.add(3);

        final OutsideIntSet copy = roundTrip(set);

        assertEquals(OutsideIntSet.class, copy.getClass());
        assertEquals(3L, copy.elementTotal());
        assertTrue(copy.contains(1) && copy.contains(2) && copy.contains(3));
        assertEquals(POLICY, copy.policy());
    }

    @Test
    void readEntriesRefusesAMapThatIsNotEmpty() throws IOException {
        final OutsideIntIntMap map = new OutsideIntIntMap();
        map.put(1, 10);

        try (ObjectInputStream stream = streamOf(new OutsideIntIntMap())) {
            assertThrows(IllegalStateException.class, () -> map.readSerialForm(stream));
        }
    }

    @Test
    void readElementsRefusesASetThatIsNotEmpty() throws IOException {
        final OutsideIntSet set = new OutsideIntSet();
        set.add(1);

        try (ObjectInputStream stream = streamOf(new OutsideIntSet())) {
            assertThrows(IllegalStateException.class, () -> set.readSerialForm(stream));
        }
    }

    @Test
    void aStreamCutAfterTheTrueOfAnEntryFailsWithAnEndOfFile() throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeLong(2L);
            out.writeBoolean(true);
        }
        final OutsideIntIntMap map = new OutsideIntIntMap();

        try (ObjectInputStream stream = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            assertThrows(EOFException.class, () -> map.readSerialForm(stream));
        }
    }

    @Test
    void anObjectValuedStreamWithANullValueIsRefused() throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeLong(1L);
            out.writeBoolean(true);
            out.writeInt(1);
            out.writeObject(null);
            out.writeBoolean(false);
        }
        final OutsideIntObjectMap map = new OutsideIntObjectMap();

        try (ObjectInputStream stream = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            assertThrows(InvalidObjectException.class, () -> map.readSerialForm(stream));
        }
    }

    private static ObjectInputStream streamOf(final Object original) throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(original);
        }
        return new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()));
    }

    private static <T> T roundTrip(final T original) throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream stream = new ObjectOutputStream(bytes)) {
            stream.writeObject(original);
        }
        try (ObjectInputStream stream = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            @SuppressWarnings("unchecked") final T copy = (T) stream.readObject();
            return copy;
        }
    }
}
