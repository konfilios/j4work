package org.j4work.collections.chm.readable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.generic.map.AbstractJavaUtilConcurrentHashMap;
import org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import org.junit.jupiter.api.Test;
import org.openjdk.jol.datamodel.Model64_Lilliput;
import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.layouters.HotSpotLayouter;

/**
 * The plain map beside its viewless sibling: both extend the same abstract base, only the plain map has the three view
 * fields, the instance sizes those fields make, and the serial form, which brings a plain map back as a plain map.
 */
class SiblingStructureTest {

    private static List<String> instanceFieldsDeclaredBy(Class<?> type) {
        final List<String> names = new ArrayList<>();
        for (final Field field : type.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                names.add(field.getName());
            }
        }
        return names;
    }

    @SuppressWarnings("unchecked")
    private static <T> T roundTrip(T original) throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(original);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (T) in.readObject();
        }
    }

    @Test
    void thePlainMapAndTheViewlessMapExtendTheSameBase() {
        assertSame(AbstractJavaUtilConcurrentHashMap.class, ObjectObjectConcurrentHashMap.class.getSuperclass());
        assertSame(AbstractJavaUtilConcurrentHashMap.class, ViewlessConcurrentHashMap.class.getSuperclass());
    }

    @Test
    void theConstructorsOfThePlainMapArePublic() {
        assertEquals(8, ObjectObjectConcurrentHashMap.class.getConstructors().length);
        for (final var constructor : ObjectObjectConcurrentHashMap.class.getDeclaredConstructors()) {
            assertTrue(Modifier.isPublic(constructor.getModifiers()), constructor.toString());
        }
    }

    @Test
    void onlyThePlainMapHasTheThreeViewFields() {
        assertEquals(List.of("keySet", "values", "entrySet"),
                instanceFieldsDeclaredBy(ObjectObjectConcurrentHashMap.class));
        assertEquals(List.of(), instanceFieldsDeclaredBy(ViewlessConcurrentHashMap.class));
    }

    @Test
    void aViewlessMapInstanceIsSixteenBytesSmallerThanAPlainOneUnderTheRunningLayout() {
        assertEquals(64, ClassLayout.parseClass(ObjectObjectConcurrentHashMap.class).instanceSize());
        assertEquals(48, ClassLayout.parseClass(ViewlessConcurrentHashMap.class).instanceSize());
    }

    @Test
    void aViewlessMapInstanceIsEightBytesSmallerUnderCompactHeaders() {
        final HotSpotLayouter compact = new HotSpotLayouter(new Model64_Lilliput(true, 8, false), 21);
        assertEquals(56, ClassLayout.parseClass(ObjectObjectConcurrentHashMap.class, compact).instanceSize());
        assertEquals(48, ClassLayout.parseClass(ViewlessConcurrentHashMap.class, compact).instanceSize());
    }

    @Test
    void aMapComesBackAsAPlainMap() throws Exception {
        final ObjectObjectConcurrentHashMap<Integer, String> map =
                new ObjectObjectConcurrentHashMap<>(TablePolicy.SMALL);
        for (int key = 0; key < 50; key++) {
            map.put(key, "v" + key);
        }

        final AbstractJavaUtilConcurrentHashMap<Integer, String> restored = roundTrip(map);

        assertSame(ObjectObjectConcurrentHashMap.class, restored.getClass());
        assertEquals(map, restored);
        assertEquals(TablePolicy.SMALL, restored.policy());
    }

    @Test
    void anEmptyMapComesBackAsAPlainMap() throws Exception {
        final AbstractJavaUtilConcurrentHashMap<Integer, String> restored =
                roundTrip(new ObjectObjectConcurrentHashMap<Integer, String>());
        assertSame(ObjectObjectConcurrentHashMap.class, restored.getClass());
        assertTrue(restored.isEmpty());
    }

    @Test
    void newKeySetIsBackedByAPlainMap() {
        assertSame(ObjectObjectConcurrentHashMap.class, ObjectObjectConcurrentHashMap.newKeySet().getMap().getClass());
        assertSame(ObjectObjectConcurrentHashMap.class,
                ObjectObjectConcurrentHashMap.newKeySet(10).getMap().getClass());
    }

    @Test
    void aKeySetViewSurvivesSerializationWithItsMapAsAPlainMap() throws Exception {
        final ObjectObjectConcurrentHashMap<String, Boolean> map = new ObjectObjectConcurrentHashMap<>();
        final ConcurrentHashMapKeySetView<String, Boolean> set = map.keySet(Boolean.TRUE);
        set.add("a");

        final ConcurrentHashMapKeySetView<String, Boolean> restored = roundTrip(set);

        assertSame(ObjectObjectConcurrentHashMap.class, restored.getMap().getClass());
        assertEquals(set, restored);
    }

    @Test
    void theRestoredPlainMapKeepsItsViewsAndTheViewlessMapDoesNot() throws Exception {
        final ObjectObjectConcurrentHashMap<Integer, String> plain = new ObjectObjectConcurrentHashMap<>();
        plain.put(1, "one");
        final ObjectObjectConcurrentHashMap<Integer, String> restored = roundTrip(plain);
        assertSame(restored.keySet(), restored.keySet());
        final ViewlessConcurrentHashMap<Integer, String> viewless = new ViewlessConcurrentHashMap<>(restored);
        assertNotSame(viewless.keySet(), viewless.keySet());
    }
}
