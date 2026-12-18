package org.j4work.collections.eclipse.jackson3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Gate: no class of the main sources of this module is {@link Serializable}. The module therefore needs no
 * serialization metadata for a native image, and this test fails when a serializable class appears, as the signal that
 * the metadata of the other published modules has to be written for this one too.
 */
class NoSerializableClassesTest {

    @Test
    void noClassOfTheModuleIsSerializable() {
        final List<Class<?>> classes = MainClasses.all();
        assertFalse(classes.isEmpty(), "no compiled classes were found");

        final List<String> offenders = new ArrayList<>();
        for (final Class<?> type : classes) {
            if (Serializable.class.isAssignableFrom(type)) {
                offenders.add(type.getName());
            }
        }
        assertEquals(List.of(), offenders,
                "serializable classes, which need serialization metadata for a native image");
    }
}
