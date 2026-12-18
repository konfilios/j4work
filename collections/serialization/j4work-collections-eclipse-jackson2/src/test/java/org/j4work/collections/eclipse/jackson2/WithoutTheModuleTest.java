package org.j4work.collections.eclipse.jackson2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import org.eclipse.collections.api.map.primitive.MutableIntLongMap;
import org.eclipse.collections.api.map.primitive.MutableIntObjectMap;
import org.eclipse.collections.impl.map.mutable.primitive.IntLongHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntLongConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseIntConcurrentHashSet;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.eclipsecollections.EclipseCollectionsModule;

/**
 * Documents what Jackson does with the adapter classes WITHOUT this module, on which the design of this module rests:
 * with a plain mapper, and with only Jackson's own Eclipse Collections module, a primitive adapter map is refused
 * because its field names are unknown properties of a bean, a primitive adapter set is refused, and with a plain
 * mapper a map is written as {@code {"empty":false}}. Jackson's own module reads the interfaces of Eclipse
 * Collections, but not its concrete classes. Nothing here is a property of this library's code: each assertion is
 * Jackson's behaviour, read from a run.
 */
class WithoutTheModuleTest {

    private static final String MAP_JSON = "{\"1\":10,\"2\":20}";

    private static final String SET_JSON = "[1,2]";

    private final JsonMapper plain = JsonMapper.builder().build();

    private final JsonMapper jacksonsModuleOnly =
            JsonMapper.builder().addModule(new EclipseCollectionsModule()).build();

    private List<JsonMapper> mappersWithoutThisModule() {
        return List.of(plain, jacksonsModuleOnly);
    }

    @Test
    void aPrimitiveAdapterMapIsRefusedAsUnknownProperties() {
        for (final JsonMapper mapper : mappersWithoutThisModule()) {
            assertThrows(UnrecognizedPropertyException.class,
                    () -> mapper.readValue(MAP_JSON, EclipseIntLongConcurrentHashMap.class));
        }
    }

    @Test
    void aPrimitiveAdapterSetIsRefusedWithAMismatchedInput() {
        for (final JsonMapper mapper : mappersWithoutThisModule()) {
            assertThrows(MismatchedInputException.class,
                    () -> mapper.readValue(SET_JSON, EclipseIntConcurrentHashSet.class));
        }
    }

    @Test
    void aPrimitiveAdapterMapIsWrittenAsAnEmptyFlagWithAPlainMapper() throws IOException {
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap();
        map.put(1, 10L);
        map.put(2, 20L);
        assertEquals("{\"empty\":false}", plain.writeValueAsString(map));
    }

    @Test
    void eclipsesOwnMapBehavesTheSameWayWithAPlainMapper() throws IOException {
        final IntLongHashMap map = new IntLongHashMap();
        map.put(1, 10L);
        map.put(2, 20L);
        assertEquals("{\"empty\":false}", plain.writeValueAsString(map));
        assertThrows(UnrecognizedPropertyException.class, () -> plain.readValue(MAP_JSON, IntLongHashMap.class));
    }

    @Test
    void jacksonsEclipseModuleReadsTheInterfaceButRefusesTheConcreteClass() throws IOException {
        final MutableIntLongMap read = jacksonsModuleOnly.readValue(MAP_JSON, MutableIntLongMap.class);
        assertEquals(2, read.size());
        assertEquals(20L, read.get(2));
        assertThrows(UnrecognizedPropertyException.class,
                () -> jacksonsModuleOnly.readValue(MAP_JSON, IntLongHashMap.class));
    }

    @Test
    void jacksonsEclipseModuleKeepsTheLastValueOfADuplicateKeyInEclipsesOwnMap() throws IOException {
        final MutableIntLongMap read = jacksonsModuleOnly.readValue("{\"1\":10,\"1\":20}", MutableIntLongMap.class);
        assertEquals(1, read.size());
        assertEquals(20L, read.get(1));
    }

    @Test
    void jacksonsEclipseModuleStoresANullValueInEclipsesOwnObjectMap() throws IOException {
        final MutableIntObjectMap<String> read = jacksonsModuleOnly.readValue("{\"1\":null}",
                new TypeReference<MutableIntObjectMap<String>>() { });
        assertEquals(1, read.size());
        assertTrue(read.containsKey(1));
        assertNull(read.get(1));
    }
}
