package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The shape of a map: a primitive value kind goes only with a primitive key kind, and the ids keep the names the pages
 * carry today for the object-valued shapes.
 */
class MapShapeTest {

    @Test
    void aShapeWithObjectKeysAndIntValuesIsRefusedAndTheMessageNamesBothKinds() {
        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> new MapShape(KeyKind.OBJECT, ValueKind.INT));
        assertTrue(refused.getMessage().contains("object keys"), refused.getMessage());
        assertTrue(refused.getMessage().contains("int values"), refused.getMessage());
    }

    @Test
    void everyPrimitiveValueKindIsRefusedWithObjectKeysAndEnumKeysAndAllowedWithIntAndLongKeys() {
        for (final ValueKind valueKind : ValueKind.values()) {
            final boolean objectValued = !valueKind.hasPrimitiveForm();
            assertEquals(objectValued, MapShape.isAllowed(KeyKind.OBJECT, valueKind), valueKind.name());
            assertEquals(objectValued, MapShape.isAllowed(KeyKind.ENUM, valueKind), valueKind.name());
            assertTrue(MapShape.isAllowed(KeyKind.INT, valueKind), valueKind.name());
            assertTrue(MapShape.isAllowed(KeyKind.LONG, valueKind), valueKind.name());
        }
    }

    @Test
    void theObjectValuedShapesKeepTheIdsOfTheCommittedPages() {
        assertEquals("object-keys", new MapShape(KeyKind.OBJECT, ValueKind.OBJECT).id());
        assertEquals("int-keys", new MapShape(KeyKind.INT, ValueKind.OBJECT).id());
        assertEquals("long-keys", new MapShape(KeyKind.LONG, ValueKind.OBJECT).id());
    }

    @Test
    void thePrimitiveValuedShapesNameBothKindsAndEveryIdIsUnique() {
        assertEquals("int-keys-double-values", new MapShape(KeyKind.INT, ValueKind.DOUBLE).id());
        assertEquals("long-keys-int-values", new MapShape(KeyKind.LONG, ValueKind.INT).id());
        final Set<String> ids = new HashSet<>();
        for (final KeyKind keyKind : new KeyKind[] {KeyKind.OBJECT, KeyKind.INT, KeyKind.LONG}) {
            for (final ValueKind valueKind : ValueKind.values()) {
                if (MapShape.isAllowed(keyKind, valueKind)) {
                    assertTrue(ids.add(new MapShape(keyKind, valueKind).id()));
                }
            }
        }
        assertEquals(9, ids.size(), "one object-keyed and eight primitive-keyed shapes");
        assertFalse(ids.contains("object-keys-int-values"));
    }
}
