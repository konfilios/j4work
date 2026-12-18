package org.j4work.collections.chm.fastutil.upstreamtests;

import it.unimi.dsi.fastutil.ints.Int2ObjectMapGenericTest;
import java.util.Collections;
import java.util.EnumSet;
import java.util.function.Supplier;
import org.j4work.collections.chm.fastutil.FastutilInt2ObjectConcurrentHashMap;
import org.junit.runners.Parameterized.Parameters;

/**
 * Runs fastutil's own parameterised test of an int-to-object map against {@link FastutilInt2ObjectConcurrentHashMap}
 * holding {@code Integer} values, with every capability of the base switched on, as fastutil's binder of its open
 * hash map does. The tests are the unmodified copy under {@code upstream/}; this class only names the map.
 */
public class FastutilInt2ObjectConcurrentHashMapUpstreamTest
        extends Int2ObjectMapGenericTest<FastutilInt2ObjectConcurrentHashMap<Integer>> {

    /**
     * The one parameter row: the map supplier and the capabilities the map has.
     *
     * @return the rows of the parameterised run
     */
    @Parameters
    public static Iterable<Object[]> data() {
        final Supplier<FastutilInt2ObjectConcurrentHashMap<Integer>> supplier =
                FastutilInt2ObjectConcurrentHashMap::new;
        return Collections.singletonList(new Object[] {supplier, EnumSet.allOf(Capability.class)});
    }
}
