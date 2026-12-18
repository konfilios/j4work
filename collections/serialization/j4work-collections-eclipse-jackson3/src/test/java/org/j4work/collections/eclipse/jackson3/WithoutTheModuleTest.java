package org.j4work.collections.eclipse.jackson3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.eclipse.collections.impl.map.mutable.primitive.IntLongHashMap;
import org.eclipse.collections.impl.map.mutable.primitive.IntObjectHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntLongConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseIntConcurrentHashSet;
import org.junit.jupiter.api.Test;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.exc.MismatchedInputException;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.datatype.eclipsecollections.EclipseCollectionsModule;

/**
 * Documents what Jackson does with the adapter classes WITHOUT this module, on which the design of this module rests:
 * with a plain mapper, and with only Jackson's own Eclipse Collections module, a primitive adapter map is read as an
 * empty map and no error, a primitive adapter set is refused, and with a plain mapper a map is written as
 * {@code {"empty":false}}. Nothing here is a property of this library's code: each assertion is Jackson's behaviour,
 * read from a run.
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
    void aPrimitiveAdapterMapIsReadAsEmptyWithoutAnError() {
        for (final JsonMapper mapper : mappersWithoutThisModule()) {
            final EclipseIntLongConcurrentHashMap read =
                    mapper.readValue(MAP_JSON, EclipseIntLongConcurrentHashMap.class);
            assertEquals(0, read.size());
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
    void aPrimitiveAdapterMapIsWrittenAsAnEmptyFlagWithAPlainMapper() {
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap();
        map.put(1, 10L);
        map.put(2, 20L);
        assertEquals("{\"empty\":false}", plain.writeValueAsString(map));
    }

    @Test
    void eclipsesOwnMapBehavesTheSameWayWithAPlainMapper() {
        final IntLongHashMap map = new IntLongHashMap();
        map.put(1, 10L);
        map.put(2, 20L);
        assertEquals("{\"empty\":false}", plain.writeValueAsString(map));
        assertEquals(0, plain.readValue(MAP_JSON, IntLongHashMap.class).size());
    }

    @Test
    void jacksonsEclipseModuleKeepsTheLastValueOfADuplicateKeyInEclipsesOwnMap() {
        final IntLongHashMap read =
                jacksonsModuleOnly.readValue("{\"1\":10,\"1\":20}", IntLongHashMap.class);
        assertEquals(1, read.size());
        assertEquals(20L, read.get(1));
    }

    @Test
    void jacksonsEclipseModuleStoresANullValueInEclipsesOwnObjectMap() {
        final IntObjectHashMap<String> read = jacksonsModuleOnly.readValue("{\"1\":null}",
                new TypeReference<IntObjectHashMap<String>>() { });
        assertEquals(1, read.size());
        assertTrue(read.containsKey(1));
        assertNull(read.get(1));
    }
}
