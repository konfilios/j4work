package org.j4work.collections.verification.lincheck.chm;

import org.j4work.collections.verification.jcstress.chm.StoredInstanceSet;
import org.j4work.collections.verification.jcstress.chm.TaggedKey;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.jetbrains.lincheck.datastructures.Validate;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of the three stored-instance operations of the set base, {@code findElement}, {@code addElementOrGet}
 * and {@code removeElementAndGet}, raced against the plain {@code add} and {@code remove}. The elements are
 * {@link TaggedKey} values over 6 keys that are equal by key and carry one of 3 tags, so the result of an operation
 * says which instance the set stored. The sequential specification is {@link StoredInstanceSequentialMap}, a
 * {@code HashMap} from key to the stored tag. Model checking runs 30 iterations of 1000 invocations; stress testing
 * runs 50 iterations of 5000 invocations, by 3 threads of 3 operations each, as for the set of plain elements.
 *
 * <p>As there, {@code size()} is not a concurrent operation; it is checked to be exact once the threads have stopped
 * ({@link #sizeIsExactWhenQuiescent()}).
 */
@Param(name = "key", gen = IntGen.class, conf = "1:6")
@Param(name = "tag", gen = IntGen.class, conf = "1:3")
public class ObjectConcurrentHashSetStoredInstanceLincheckTest {

    /**
     * The key space: {@code 1..KEYS}, as the {@code key} parameter's generator.
     */
    private static final int KEYS = 6;

    private final StoredInstanceSet set = new StoredInstanceSet();

    @Operation
    public boolean add(@Param(name = "key") int key, @Param(name = "tag") int tag) {
        return set.add(new TaggedKey(key, tag));
    }

    @Operation
    public boolean remove(@Param(name = "key") int key) {
        return set.remove(new TaggedKey(key, TaggedKey.NO_TAG));
    }

    @Operation
    public int addElementOrGet(@Param(name = "key") int key, @Param(name = "tag") int tag) {
        return set.addElementOrGet(new TaggedKey(key, tag)).tag();
    }

    @Operation
    public int findElement(@Param(name = "key") int key) {
        return TaggedKey.tagOf(set.findElement(new TaggedKey(key, TaggedKey.NO_TAG)));
    }

    @Operation
    public int removeElementAndGet(@Param(name = "key") int key) {
        return TaggedKey.tagOf(set.removeElementAndGet(new TaggedKey(key, TaggedKey.NO_TAG)));
    }

    /**
     * Quiescent consistency of the count: after the parallel part, size() equals the number of elements.
     */
    @Validate
    public void sizeIsExactWhenQuiescent() {
        int contained = 0;
        for (int key = 1; key <= KEYS; key++) {
            if (set.contains(new TaggedKey(key, TaggedKey.NO_TAG))) {
                contained++;
            }
        }
        if (set.size() != contained) {
            throw new IllegalStateException("size() is " + set.size() + " but " + contained
                    + " elements are in the set");
        }
    }

    @Test
    void modelChecking() {
        new ModelCheckingOptions()
                .iterations(30)
                .invocationsPerIteration(1_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(StoredInstanceSequentialMap.class)
                .check(getClass());
    }

    @Test
    void stress() {
        new StressOptions()
                .iterations(50)
                .invocationsPerIteration(5_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(StoredInstanceSequentialMap.class)
                .check(getClass());
    }
}
