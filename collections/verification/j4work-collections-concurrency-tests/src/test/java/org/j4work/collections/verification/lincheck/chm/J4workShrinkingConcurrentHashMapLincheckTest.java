package org.j4work.collections.verification.lincheck.chm;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.table.TableTuning;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.jetbrains.lincheck.datastructures.Validate;
import org.junit.jupiter.api.Test;

/**
 * The j4work map with a policy that shrinks on clear and whose first table has ONE slot, so that the table lengths
 * (and with them the values of {@code sizeControl}) come back within a few operations: put grows it, clear returns it
 * to one slot, put grows it again.
 *
 * <p>This test does NOT check linearizability, and so it is not a subclass of {@link ConcurrentHashMapLincheckTest}
 * and its operations return nothing. {@code clear()} is weakly consistent by contract (it empties the buckets one
 * after the other, so a writer that follows it can leave a mapping that a linearization of the clear would have
 * removed, and the reverse), which is why the linearizability tests of the other maps do not call it. What a
 * shrinking clear must keep is a structural invariant, checked once the operations have ended, in {@link #validate()}:
 * the count agrees with what a traversal finds. A resize that is started on a table that has already been replaced
 * publishes an empty table over the live one and breaks exactly that (the count keeps the mappings the table lost).
 *
 * <p>Model checking runs two threads of six operations over four keys, 100 iterations of 1500 invocations: that is the
 * size at which the checker found the lost mappings in a deliberately broken variant, one whose resize start did not
 * read the table again after it won its compare-and-set ({@code size() is 1 but a traversal finds 0}, after about three
 * minutes); with the real code it passes. The stress run is the size of the other maps' tests.
 */
@Param(name = "key", gen = IntGen.class, conf = "1:4")
public class J4workShrinkingConcurrentHashMapLincheckTest {

    private static final TablePolicy SHRINKING_FROM_ONE_SLOT = TableTuning.withTransferStride(
            TablePolicy.DEFAULT.withInitialTableLength(1).withShrinkOnClear(true), 1);

    private final ConcurrentMap<Integer, Integer> map = new ViewlessConcurrentHashMap<>(SHRINKING_FROM_ONE_SLOT);

    @Operation
    public void put(@Param(name = "key") int key) {
        map.put(key, key);
    }

    @Operation
    public void remove(@Param(name = "key") int key) {
        map.remove(key);
    }

    @Operation
    public void get(@Param(name = "key") int key) {
        map.get(key);
    }

    @Operation
    public void clear() {
        map.clear();
    }

    /**
     * Runs once the operations of an execution have ended: the count, the traversal and the key lookups agree.
     */
    @Validate
    public void validate() {
        int found = 0;
        for (Integer key : map.keySet()) {
            found++;
            if (map.get(key) == null) {
                throw new IllegalStateException("key " + key + " is iterated but cannot be found");
            }
        }
        if (found != map.size()) {
            throw new IllegalStateException("size() is " + map.size() + " but a traversal finds " + found);
        }
        int present = 0;
        for (int key = 1; key <= 4; key++) {
            if (map.containsKey(key)) {
                present++;
            }
        }
        if (present != found) {
            throw new IllegalStateException("lookups find " + present + " keys but a traversal finds " + found);
        }
    }

    @Test
    void modelChecking() {
        new ModelCheckingOptions()
                .iterations(100)
                .invocationsPerIteration(1_500)
                .threads(2)
                .actorsPerThread(6)
                .check(getClass());
    }

    @Test
    void stress() {
        new StressOptions()
                .iterations(50)
                .invocationsPerIteration(5_000)
                .threads(3)
                .actorsPerThread(5)
                .check(getClass());
    }
}
