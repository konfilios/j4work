package org.j4work.collections.verification.lincheck.chm;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.table.TableTuning;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * The j4work map with a table policy that moves every threshold to the smallest value its rules allow, held to the
 * same test as the default one. The first table has two slots and the table doubles at half full, so the six keys the
 * test uses make the table grow, and a chain of two nodes asks for a tree (in a table shorter than the minimum treeify
 * capacity of 8 the table grows instead); the resize claims one bucket at a time, so threads that meet in it share the
 * work as finely as they can. The untreeify threshold goes below the treeify threshold first, as the policy's rules
 * require when both go down.
 *
 * <p>With the keys 1 to 6 the table never has two keys in one bucket once it has 8 slots, so a tree bucket itself
 * does not occur in this test; the tree paths are covered by the differential and concurrency tests of
 * {@code j4work-collections}.
 */
public class J4workPolicyConcurrentHashMapLincheckTest extends ConcurrentHashMapLincheckTest {

    private static final TablePolicy SMALLEST_THRESHOLDS = TableTuning.withTransferStride(
            TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 2, 1, 8).withGrowthLoadFactor(0.5f), 1);

    @Override
    protected ConcurrentMap<Integer, Integer> newMap() {
        // capacity 1 at the JDK density 0.75 asks for a table of 2 slots
        return new ViewlessConcurrentHashMap<>(1, 0.75f, 1, SMALLEST_THRESHOLDS);
    }
}
