package org.j4work.collections.chm.generic.map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/**
 * The text of {@code toString} of both maps with values that are not strings: a single entry is the string the JDK's
 * map gives, several entries are checked by structure (their order is not specified), and a map that holds itself as a
 * value prints {@code (this Map)} for it. A value of another type used to fail with a ClassCastException, because the
 * generic accessor of the node's value was inferred as a String from the other operand of the conditional.
 */
@RunWith(Parameterized.class)
public class ToStringTest {

    @Parameters(name = "{0}")
    public static List<MapSibling> siblings() {
        return List.of(MapSibling.values());
    }

    private final MapSibling sibling;

    public ToStringTest(MapSibling sibling) {
        this.sibling = sibling;
    }

    @Test
    public void aSingleEntryWithAnIntegerValueReadsAsTheJdkMapReadsIt() {
        final AbstractJavaUtilConcurrentHashMap<String, Integer> map = sibling.create();
        map.put("a", 1);
        final Map<String, Integer> jdk = new java.util.concurrent.ConcurrentHashMap<>(Map.of("a", 1));

        assertEquals(jdk.toString(), map.toString());
    }

    @Test
    public void aSingleEntryWithKeyAndValueOfOtherTypesReadsAsTheJdkMapReadsIt() {
        final AbstractJavaUtilConcurrentHashMap<Long, List<Integer>> map = sibling.create();
        map.put(7L, List.of(1, 2));
        final Map<Long, List<Integer>> jdk = new java.util.concurrent.ConcurrentHashMap<>(Map.of(7L, List.of(1, 2)));

        assertEquals(jdk.toString(), map.toString());
    }

    @Test
    public void severalEntriesArePrintedAsBracedCommaSeparatedPairsInAnyOrder() {
        final AbstractJavaUtilConcurrentHashMap<String, Integer> map = sibling.create();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        final String text = map.toString();

        assertTrue(text, text.startsWith("{") && text.endsWith("}"));
        assertEquals(new TreeSet<>(List.of("a=1", "b=2", "c=3")),
                new TreeSet<>(List.of(text.substring(1, text.length() - 1).split(", "))));
    }

    @Test
    public void anEmptyMapIsTwoBraces() {
        assertEquals("{}", sibling.create().toString());
    }

    @Test
    public void aMapThatHoldsItselfAsAValuePrintsThatValueAsThisMap() {
        final AbstractJavaUtilConcurrentHashMap<String, Object> map = sibling.create();
        map.put("self", map);

        assertEquals("{self=(this Map)}", map.toString());
    }
}
