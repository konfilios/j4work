package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
import org.junit.jupiter.api.Test;

/**
 * Gate: the cells of the j4work column of the feature matrix on the front page that a type check can prove. The
 * object-keyed maps are {@code java.util.concurrent.ConcurrentMap}s and the object set is a {@code java.util.Set}, as
 * the row "Implements ConcurrentMap / Set" says. That no published class uses {@code Unsafe}, the row "No Unsafe", is
 * {@link NoUnsafeTest}.
 */
class ReadmeMatrixTest {

    @Test
    void theObjectKeyedMapsAreConcurrentMaps() {
        assertTrue(ConcurrentMap.class.isAssignableFrom(ViewlessConcurrentHashMap.class));
    }

    @Test
    void theObjectSetIsASet() {
        assertTrue(Set.class.isAssignableFrom(ObjectConcurrentHashSet.class));
    }
}
