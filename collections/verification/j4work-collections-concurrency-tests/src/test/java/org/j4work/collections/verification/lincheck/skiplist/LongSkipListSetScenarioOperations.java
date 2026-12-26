package org.j4work.collections.verification.lincheck.skiplist;

import java.util.OptionalLong;
import org.j4work.collections.skiplist.primitive.set.LongConcurrentSkipListSet;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;

/**
 * The operations of the fixed Lincheck scenarios of the primitive long skip list set. A poll returns null if the set
 * was empty.
 */
@Param(name = "element", gen = IntGen.class, conf = "1:9")
public abstract class LongSkipListSetScenarioOperations {
    private final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();

    private static Long boxed(OptionalLong result) {
        return result.isPresent() ? result.getAsLong() : null;
    }

    @Operation
    public boolean add(@Param(name = "element") int element) {
        return set.add(element);
    }

    @Operation
    public boolean remove(@Param(name = "element") int element) {
        return set.remove(element);
    }

    @Operation
    public boolean contains(@Param(name = "element") int element) {
        return set.contains(element);
    }

    @Operation
    public Long pollFirst() {
        return boxed(set.pollFirst());
    }

    @Operation
    public Long pollLast() {
        return boxed(set.pollLast());
    }
}
