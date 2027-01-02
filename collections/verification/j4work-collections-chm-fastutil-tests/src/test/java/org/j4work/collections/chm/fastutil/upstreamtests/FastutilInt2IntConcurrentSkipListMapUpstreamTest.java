package org.j4work.collections.chm.fastutil.upstreamtests;

import it.unimi.dsi.fastutil.ints.Int2IntMapGenericTest;
import java.util.Collections;
import java.util.EnumSet;
import java.util.function.Supplier;
import org.j4work.collections.skiplist.fastutil.FastutilInt2IntConcurrentSkipListMap;
import org.junit.runners.Parameterized.Parameters;

/**
 * Runs fastutil's own parameterised test of an int-to-int map against
 * {@link FastutilInt2IntConcurrentSkipListMap}, with every capability of the base switched on, as the
 * binder of the hash map adapter does. The tests are the unmodified copy under {@code upstream/}; this class only
 * names the map.
 */
public class FastutilInt2IntConcurrentSkipListMapUpstreamTest
        extends Int2IntMapGenericTest<FastutilInt2IntConcurrentSkipListMap> {

    /**
     * The one parameter row: the map supplier and the capabilities the map has.
     *
     * @return the rows of the parameterised run
     */
    @Parameters
    public static Iterable<Object[]> data() {
        final Supplier<FastutilInt2IntConcurrentSkipListMap> supplier = FastutilInt2IntConcurrentSkipListMap::new;
        return Collections.singletonList(new Object[] {supplier, EnumSet.allOf(Capability.class)});
    }
}
