package org.j4work.collections.chm.generic.map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import java.util.List;
import org.jspecify.annotations.NullMarked;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/**
 * The remapping functions of {@code compute}, {@code computeIfPresent} and {@code merge} may return null, and the
 * mapping is then removed (the JDK contract). The class is {@code @NullMarked} so that NullAway checks the lambdas
 * here: a null-returning lambda compiles only if the declared type argument says the result may be null.
 */
@NullMarked
@RunWith(Parameterized.class)
public class RemappingFunctionNullnessTest {

    @Parameters(name = "{0}")
    public static List<MapSibling> siblings() {
        return List.of(MapSibling.values());
    }

    private final MapSibling sibling;

    public RemappingFunctionNullnessTest(MapSibling sibling) {
        this.sibling = sibling;
    }

    @Test
    public void computeRemovesTheMappingWhenTheFunctionReturnsNull() {
        AbstractJavaUtilConcurrentHashMap<String, Integer> map = sibling.create();
        map.put("a", 1);
        assertNull(map.compute("a", (key, value) -> null));
        assertFalse(map.containsKey("a"));
    }

    @Test
    public void computeIfPresentRemovesTheMappingWhenTheFunctionReturnsNull() {
        AbstractJavaUtilConcurrentHashMap<String, Integer> map = sibling.create();
        map.put("a", 1);
        assertNull(map.computeIfPresent("a", (key, value) -> null));
        assertFalse(map.containsKey("a"));
    }

    @Test
    public void mergeRemovesTheMappingWhenTheFunctionReturnsNull() {
        AbstractJavaUtilConcurrentHashMap<String, Integer> map = sibling.create();
        map.put("a", 1);
        assertNull(map.merge("a", 2, (oldValue, newValue) -> null));
        assertFalse(map.containsKey("a"));
    }

    @Test
    public void computeFunctionReceivesNullForAnAbsentKeyAndTheOldValueOtherwise() {
        AbstractJavaUtilConcurrentHashMap<String, Integer> map = sibling.create();
        assertEquals(Integer.valueOf(1), map.compute("a", (key, oldValue) -> oldValue == null ? 1 : oldValue + 1));
        assertEquals(Integer.valueOf(2), map.compute("a", (key, oldValue) -> oldValue == null ? 1 : oldValue + 1));
        assertEquals(Integer.valueOf(2), map.get("a"));
    }

    @Test
    public void computeIfPresentAndMergeNeverPassNullAsTheOldValue() {
        AbstractJavaUtilConcurrentHashMap<String, Integer> map = sibling.create();
        map.put("a", 1);
        assertEquals(Integer.valueOf(2), map.computeIfPresent("a", (key, oldValue) -> oldValue + 1));
        assertEquals(Integer.valueOf(5), map.merge("a", 3, (oldValue, newValue) -> oldValue + newValue));
    }
}
