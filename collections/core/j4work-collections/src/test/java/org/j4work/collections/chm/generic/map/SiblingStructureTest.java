package org.j4work.collections.chm.generic.map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.j4work.collections.chm.TablePolicy;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import org.openjdk.jol.datamodel.Model64_Lilliput;
import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.layouters.HotSpotLayouter;

/**
 * The shape of the map layer: an abstract base with two siblings, the field the siblings differ by, the instance
 * sizes that field makes, and the serial form, which brings a map back as the sibling that was written.
 */
public class SiblingStructureTest {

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

    // ---- the classes ----

    @Test
    public void theBaseIsAbstractAndCannotBeInstantiatedAndTheSiblingsExtendIt() {
        assertTrue(Modifier.isAbstract(AbstractJavaUtilConcurrentHashMap.class.getModifiers()));
        assertTrue(Modifier.isPublic(AbstractJavaUtilConcurrentHashMap.class.getModifiers()));
        assertThrows(InstantiationException.class,
                () -> AbstractJavaUtilConcurrentHashMap.class.getDeclaredConstructor().newInstance());
        assertSame(AbstractJavaUtilConcurrentHashMap.class, ViewlessConcurrentHashMap.class.getSuperclass());
    }

    @Test
    public void theBaseConstructorsAreProtectedAndTheSiblingConstructorsPublic() {
        for (final var constructor : AbstractJavaUtilConcurrentHashMap.class.getDeclaredConstructors()) {
            assertTrue(constructor.toString(), Modifier.isProtected(constructor.getModifiers()));
        }
        for (final Class<?> sibling : List.of(ViewlessConcurrentHashMap.class)) {
            assertEquals(sibling.getName(), 8, sibling.getConstructors().length);
            for (final var constructor : sibling.getDeclaredConstructors()) {
                assertTrue(constructor.toString(), Modifier.isPublic(constructor.getModifiers()));
            }
        }
    }

    @Test
    public void theBaseAndTheViewlessMapHaveNoViewFields() {
        assertEquals(List.of(), instanceFieldsDeclaredBy(AbstractJavaUtilConcurrentHashMap.class));
        assertEquals(List.of(), instanceFieldsDeclaredBy(ViewlessConcurrentHashMap.class));
    }

    // ---- the instance sizes the views make (JOL, the layouts of the running JVM and of compact headers) ----

    @Test
    public void aViewlessMapInstanceIsFortyEightBytesUnderTheRunningLayout() {
        assertEquals(48, ClassLayout.parseClass(ViewlessConcurrentHashMap.class).instanceSize());
    }

    @Test
    public void aViewlessMapInstanceIsFortyEightBytesUnderCompactHeaders() {
        final HotSpotLayouter compact = new HotSpotLayouter(new Model64_Lilliput(true, 8, false), 21);
        assertEquals(48, ClassLayout.parseClass(ViewlessConcurrentHashMap.class, compact).instanceSize());
    }

    // ---- the serial form ----

    @Test
    public void aMapComesBackAsTheSiblingThatWasWritten() throws Exception {
        for (final MapSibling sibling : MapSibling.values()) {
            final AbstractJavaUtilConcurrentHashMap<Integer, String> map = sibling.create(TablePolicy.SMALL);
            for (int key = 0; key < 50; key++) {
                map.put(key, "v" + key);
            }

            final AbstractJavaUtilConcurrentHashMap<Integer, String> restored = roundTrip(map);

            assertSame(sibling.name(), sibling.type(), restored.getClass());
            assertEquals(sibling.name(), map, restored);
            assertEquals(sibling.name(), TablePolicy.SMALL, restored.policy());
        }
    }

    @Test
    public void anEmptyMapComesBackAsTheSiblingThatWasWritten() throws Exception {
        for (final MapSibling sibling : MapSibling.values()) {
            final AbstractJavaUtilConcurrentHashMap<Integer, String> restored =
                    roundTrip(sibling.<Integer, String>create());
            assertSame(sibling.name(), sibling.type(), restored.getClass());
            assertTrue(sibling.name(), restored.isEmpty());
        }
    }

    @Test
    public void newKeySetOfEachSiblingIsBackedByThatSibling() {
        assertSame(ViewlessConcurrentHashMap.class, ViewlessConcurrentHashMap.newKeySet().getMap().getClass());
        assertSame(ViewlessConcurrentHashMap.class, ViewlessConcurrentHashMap.newKeySet(10).getMap().getClass());
        final ConcurrentHashMapKeySetView<String, Boolean> set = ViewlessConcurrentHashMap.newKeySet();
        assertTrue(set.add("a"));
        assertTrue(set.contains("a"));
    }

    @Test
    public void aRestoredViewlessMapStillBuildsItsViewsPerCall() throws Exception {
        final AbstractJavaUtilConcurrentHashMap<Integer, String> map = MapSibling.VIEWLESS.create();
        map.put(1, "one");

        final AbstractJavaUtilConcurrentHashMap<Integer, String> restored = roundTrip(map);

        assertTrue(restored.keySet() != restored.keySet());
        assertEquals(restored.keySet(), restored.keySet());
    }

    @Test
    public void aKeySetViewOfEachSiblingSurvivesSerializationWithItsMapAsTheSiblingThatWasWritten() throws Exception {
        for (final MapSibling sibling : MapSibling.values()) {
            final AbstractJavaUtilConcurrentHashMap<String, Boolean> map = sibling.create();
            final ConcurrentHashMapKeySetView<String, Boolean> set = map.keySet(Boolean.TRUE);
            set.add("a");

            final ConcurrentHashMapKeySetView<String, Boolean> restored = roundTrip(set);

            assertSame(sibling.name(), sibling.type(), restored.getMap().getClass());
            assertEquals(sibling.name(), set, restored);
        }
    }
}
