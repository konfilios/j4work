package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.j4work.collections.chm.extension.NegativeCountIntIntMap;
import org.j4work.collections.chm.extension.NegativeCountIntSet;
import org.j4work.collections.chm.extension.NegativeCountJavaUtilMap;
import org.j4work.collections.chm.extension.NegativeCountObjectSet;
import org.j4work.collections.chm.extension.OutsideIntIntMap;
import org.j4work.collections.chm.extension.OutsideIntSet;
import org.j4work.collections.chm.extension.OutsideJavaUtilMap;
import org.j4work.collections.chm.extension.OutsideObjectSet;
import org.junit.jupiter.api.Test;

/**
 * The count of a table can be transiently negative while writers are in flight. A collection written at such a moment
 * must still produce a stream that can be read, so each base writes its count clamped at zero. The subclasses of this
 * test report minus one as the count, which makes the moment deterministic.
 */
class NegativeCountSerializationTest {

    @Test
    void anObjectSetWithANegativeCountIsReadBack() throws IOException, ClassNotFoundException {
        final NegativeCountObjectSet set = new NegativeCountObjectSet();
        set.add("one");
        set.add("two");

        final OutsideObjectSet copy = roundTrip(set, OutsideObjectSet.class);

        final OutsideObjectSet expected = new OutsideObjectSet();
        expected.add("one");
        expected.add("two");
        assertEquals(expected, copy);
    }

    @Test
    void aJavaUtilMapWithANegativeCountIsReadBack() throws IOException, ClassNotFoundException {
        final NegativeCountJavaUtilMap map = new NegativeCountJavaUtilMap();
        map.put("one", 1);
        map.put("two", 2);

        final OutsideJavaUtilMap copy = roundTrip(map, OutsideJavaUtilMap.class);

        assertEquals(1, copy.get("one"));
        assertEquals(2, copy.get("two"));
    }

    @Test
    void anIntIntMapWithANegativeCountIsReadBack() throws IOException, ClassNotFoundException {
        final NegativeCountIntIntMap map = new NegativeCountIntIntMap();
        map.put(1, 10);
        map.put(2, 20);

        final OutsideIntIntMap copy = roundTrip(map, OutsideIntIntMap.class);

        assertEquals(10, copy.get(1, -1));
        assertEquals(20, copy.get(2, -1));
    }

    @Test
    void anIntSetWithANegativeCountIsReadBack() throws IOException, ClassNotFoundException {
        final NegativeCountIntSet set = new NegativeCountIntSet();
        set.add(1);
        set.add(2);

        final OutsideIntSet copy = roundTrip(set, OutsideIntSet.class);

        assertTrue(copy.contains(1) && copy.contains(2));
    }

    private static <T> T roundTrip(final Object original, final Class<T> type)
            throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream stream = new ObjectOutputStream(bytes)) {
            stream.writeObject(original);
        }
        try (ObjectInputStream stream = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return type.cast(stream.readObject());
        }
    }
}
