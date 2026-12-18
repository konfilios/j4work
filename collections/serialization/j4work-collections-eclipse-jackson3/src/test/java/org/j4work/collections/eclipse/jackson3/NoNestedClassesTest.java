package org.j4work.collections.eclipse.jackson3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Gate: no class of the main sources of this module is nested, local or anonymous, so that every type is a file with
 * a name of its own. It walks the compiled classes on disk, so a nested type is found even if nothing references it.
 */
class NoNestedClassesTest {

    @Test
    void noClassOfTheModuleIsNested() {
        final List<Class<?>> classes = MainClasses.all();
        assertFalse(classes.isEmpty(), "no compiled classes were found");

        final List<String> offenders = new ArrayList<>();
        for (final Class<?> type : classes) {
            if (type.getDeclaredClasses().length != 0 || type.isMemberClass() || type.isLocalClass()
                    || type.isAnonymousClass()) {
                offenders.add(type.getName());
            }
        }
        assertEquals(List.of(), offenders, "nested, local or anonymous classes");
    }
}
