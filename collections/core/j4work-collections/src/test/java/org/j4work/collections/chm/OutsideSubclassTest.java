package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.j4work.collections.chm.extension.OutsideGenericMap;
import org.j4work.collections.chm.extension.OutsideIntDoubleMap;
import org.j4work.collections.chm.extension.OutsideIntDoubleSkipListMap;
import org.j4work.collections.chm.extension.OutsideIntIntMap;
import org.j4work.collections.chm.extension.OutsideIntIntSkipListMap;
import org.j4work.collections.chm.extension.OutsideIntLongMap;
import org.j4work.collections.chm.extension.OutsideIntLongSkipListMap;
import org.j4work.collections.chm.extension.OutsideIntObjectMap;
import org.j4work.collections.chm.extension.OutsideIntObjectSkipListMap;
import org.j4work.collections.chm.extension.OutsideIntSet;
import org.j4work.collections.chm.extension.OutsideIntSkipListSet;
import org.j4work.collections.chm.extension.OutsideJavaUtilMap;
import org.j4work.collections.chm.extension.OutsideLongDoubleMap;
import org.j4work.collections.chm.extension.OutsideLongDoubleSkipListMap;
import org.j4work.collections.chm.extension.OutsideLongIntMap;
import org.j4work.collections.chm.extension.OutsideLongIntSkipListMap;
import org.j4work.collections.chm.extension.OutsideLongLongMap;
import org.j4work.collections.chm.extension.OutsideLongLongSkipListMap;
import org.j4work.collections.chm.extension.OutsideLongObjectMap;
import org.j4work.collections.chm.extension.OutsideLongObjectSkipListMap;
import org.j4work.collections.chm.extension.OutsideLongSet;
import org.j4work.collections.chm.extension.OutsideLongSkipListSet;
import org.j4work.collections.chm.extension.OutsideObjectSet;
import org.junit.jupiter.api.Test;

/**
 * Proves that every base can be extended from a package that is not its own, which {@code ExtensionContractTest} does
 * not: a package-private member never shows in its list, but still blocks a subclass. One concrete subclass of each
 * base lives in another package, and the java.util one builds its views with the protected view operations.
 */
class OutsideSubclassTest {

    private static final TablePolicy NON_DEFAULT_POLICY = TablePolicy.DEFAULT.withInitialTableLength(64)
            .withGrowthLoadFactor(0.5f).withShrinkOnClear(true);

    private static final List<Class<?>> SUBCLASSES = List.of(
            OutsideGenericMap.class, OutsideJavaUtilMap.class, OutsideObjectSet.class, OutsideIntObjectMap.class,
            OutsideIntIntMap.class, OutsideIntLongMap.class, OutsideIntDoubleMap.class, OutsideLongObjectMap.class,
            OutsideLongIntMap.class, OutsideLongLongMap.class, OutsideLongDoubleMap.class, OutsideIntSet.class,
            OutsideLongSet.class,
            OutsideIntObjectSkipListMap.class, OutsideIntIntSkipListMap.class, OutsideIntLongSkipListMap.class,
            OutsideIntDoubleSkipListMap.class, OutsideLongObjectSkipListMap.class, OutsideLongIntSkipListMap.class,
            OutsideLongLongSkipListMap.class, OutsideLongDoubleSkipListMap.class,
            OutsideIntSkipListSet.class, OutsideLongSkipListSet.class);

    @Test
    void everyBaseHasAnOutsideSubclass() {
        final Set<Class<?>> superclasses = SUBCLASSES.stream().map(Class::getSuperclass)
                .collect(Collectors.toSet());

        assertEquals(Set.copyOf(PublishedApi.BASES), superclasses, "the bases that have an outside subclass");
        assertEquals(PublishedApi.BASES.size(), SUBCLASSES.size(), "one outside subclass per base");
    }

    @Test
    void probesReadWhatTheyWrote() {
        assertEquals(1, new OutsideGenericMap().probe());
        assertEquals(1, new OutsideJavaUtilMap().probe());
        assertTrue(new OutsideObjectSet().probe());
        assertTrue(new OutsideIntSet().probe());
        assertTrue(new OutsideLongSet().probe());
        assertEquals("one", new OutsideIntObjectMap().probe());
        assertEquals("one", new OutsideLongObjectMap().probe());
        assertEquals(2, new OutsideIntIntMap().probe());
        assertEquals(2L, new OutsideIntLongMap().probe());
        assertEquals(2.5, new OutsideIntDoubleMap().probe());
        assertEquals(2, new OutsideLongIntMap().probe());
        assertEquals(2L, new OutsideLongLongMap().probe());
        assertEquals(2.5, new OutsideLongDoubleMap().probe());
    }

    @Test
    void probesOfTheSkipListSubclassesReadWhatTheyWrote() {
        assertTrue(new OutsideIntSkipListSet().probe());
        assertTrue(new OutsideLongSkipListSet().probe());
        assertEquals("one", new OutsideIntObjectSkipListMap().probe());
        assertEquals(2, new OutsideIntIntSkipListMap().probe());
        assertEquals(2L, new OutsideIntLongSkipListMap().probe());
        assertEquals(2.5, new OutsideIntDoubleSkipListMap().probe());
        assertEquals("one", new OutsideLongObjectSkipListMap().probe());
        assertEquals(2, new OutsideLongIntSkipListMap().probe());
        assertEquals(2L, new OutsideLongLongSkipListMap().probe());
        assertEquals(2.5, new OutsideLongDoubleSkipListMap().probe());
    }

    @Test
    void cursorsOfTheSkipListSubclassesStepForwardAndBack() {
        assertEquals(2, new OutsideIntSkipListSet().cursorProbe());
        assertEquals(2L, new OutsideLongSkipListSet().cursorProbe());
        assertEquals(2, new OutsideIntObjectSkipListMap().cursorProbe());
        assertEquals(2, new OutsideIntIntSkipListMap().cursorProbe());
        assertEquals(2, new OutsideIntLongSkipListMap().cursorProbe());
        assertEquals(2, new OutsideIntDoubleSkipListMap().cursorProbe());
        assertEquals(2L, new OutsideLongObjectSkipListMap().cursorProbe());
        assertEquals(2L, new OutsideLongIntSkipListMap().cursorProbe());
        assertEquals(2L, new OutsideLongLongSkipListMap().cursorProbe());
        assertEquals(2L, new OutsideLongDoubleSkipListMap().cursorProbe());
    }

    @Test
    void javaUtilViewsShowTheEntry() {
        final OutsideJavaUtilMap map = new OutsideJavaUtilMap();
        map.put("one", 1);

        assertTrue(map.keySet().contains("one"));
        assertTrue(map.values().contains(1));
        assertTrue(map.entrySet().contains(Map.entry("one", 1)));
    }

    @Test
    void removalThroughTheKeyViewRemovesTheEntry() {
        final OutsideJavaUtilMap map = new OutsideJavaUtilMap();
        map.put("one", 1);

        assertTrue(map.keySet().remove("one"));
        assertFalse(map.containsKey("one"));
    }

    @Test
    void removalThroughTheValuesViewRemovesTheEntry() {
        final OutsideJavaUtilMap map = new OutsideJavaUtilMap();
        map.put("one", 1);

        assertTrue(map.values().remove(1));
        assertFalse(map.containsKey("one"));
    }

    @Test
    void removalThroughTheEntryViewRemovesTheEntry() {
        final OutsideJavaUtilMap map = new OutsideJavaUtilMap();
        map.put("one", 1);

        assertTrue(map.entrySet().removeIf(entry -> entry.getKey().equals("one")));
        assertFalse(map.containsKey("one"));
    }

    @Test
    void anOutsideMapRoundTripsThroughItsOwnSerialForm() throws IOException, ClassNotFoundException {
        final OutsideJavaUtilMap map = new OutsideJavaUtilMap(NON_DEFAULT_POLICY);
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        final OutsideJavaUtilMap copy = roundTrip(map);

        assertEquals(OutsideJavaUtilMap.class, copy.getClass());
        assertEquals(map, copy);
        assertEquals(NON_DEFAULT_POLICY, copy.policy());
    }

    @Test
    void anOutsideSetRoundTripsThroughItsOwnSerialForm() throws IOException, ClassNotFoundException {
        final OutsideObjectSet set = new OutsideObjectSet(NON_DEFAULT_POLICY);
        set.add("one");
        set.add("two");
        set.add("three");

        final OutsideObjectSet copy = roundTrip(set);

        assertEquals(OutsideObjectSet.class, copy.getClass());
        assertEquals(set, copy);
        assertEquals(NON_DEFAULT_POLICY, copy.policy());
    }

    @Test
    void readMappingsRefusesAMapThatIsNotEmpty() throws IOException {
        final OutsideJavaUtilMap map = new OutsideJavaUtilMap();
        map.put("one", 1);

        try (ObjectInputStream stream = emptyStream()) {
            assertThrows(IllegalStateException.class, () -> map.readSerialForm(stream));
        }
    }

    @Test
    void readElementsRefusesASetThatIsNotEmpty() throws IOException {
        final OutsideObjectSet set = new OutsideObjectSet();
        set.add("one");

        try (ObjectInputStream stream = emptyStream()) {
            assertThrows(IllegalStateException.class, () -> set.readSerialForm(stream));
        }
    }

    private static ObjectInputStream emptyStream() throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new ObjectOutputStream(bytes).close();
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
