package org.j4work.collections.reference.chm;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.info.FieldLayout;

/**
 * Guards the {@code contended-padding} local modification (see LOCAL-MODIFICATIONS.md): outside {@code java.base} the
 * JVM ignores {@code @Contended}, so {@code CounterCell} carries explicit padding. If the padding is removed, or the
 * JVM reorders the fields so that {@code value} lands near an object edge, this test fails.
 */
public class CounterCellLayoutTest {

    private static final int CACHE_LINE = 64;

    @Test
    public void counterCellValueHasAFullCacheLineOfPaddingOnEachSide() {
        ClassLayout layout = ClassLayout.parseClass(ConcurrentHashMap.CounterCell.class);
        FieldLayout value = null;
        for (FieldLayout field : layout.fields()) {
            if (field.name().equals("value")) {
                value = field;
            }
        }
        assertNotNull("CounterCell.value not found in " + layout.toPrintable(), value);

        long instanceSize = layout.instanceSize();
        assertTrue("instance too small to be padded: " + layout.toPrintable(), instanceSize >= 2 * CACHE_LINE);
        assertTrue("value is within the first " + CACHE_LINE + " bytes: " + layout.toPrintable(),
                value.offset() >= CACHE_LINE);
        assertTrue("value is within the last " + CACHE_LINE + " bytes: " + layout.toPrintable(),
                value.offset() + value.size() <= instanceSize - CACHE_LINE);
    }
}
