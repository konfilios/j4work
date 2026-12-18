package org.j4work.collections.verification.lincheck.chm;

import java.util.HashMap;
import java.util.Map;
import org.j4work.collections.chm.eclipse.generic.set.EclipseObjectConcurrentHashSet;
import org.j4work.collections.verification.jcstress.chm.TaggedKey;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.jetbrains.lincheck.datastructures.Validate;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of {@link EclipseObjectConcurrentHashSet}, the set behind Eclipse's {@code MutableSet} and
 * {@code Pool}, for the methods that map to one operation of the base and that the class documents as atomic per
 * element: {@code add}, {@code remove}, {@code contains} and the three methods of the pool, {@code get}, {@code put}
 * and {@code removeFromPool}. The elements are {@link TaggedKey} values over 6 keys that are equal by key and carry one
 * of 3 tags, so the result of a pool method says which instance the set stored. The sequential specification is
 * {@link Sequential}, a {@link HashMap} from key to the stored tag. 3 threads of 3 operations each; model checking 30
 * iterations of 1000 invocations, stress 50 iterations of 5000, as for the other sets.
 *
 * <p>{@code size()} is not a concurrent operation: it is an estimate while other threads write, as the class
 * documents. It is checked to be exact once the threads have stopped ({@link #sizeIsExactWhenQuiescent()}).
 */
@Param(name = "key", gen = IntGen.class, conf = "1:6")
@Param(name = "tag", gen = IntGen.class, conf = "1:3")
public class EclipseObjectConcurrentHashSetLincheckTest {

    /**
     * The key space: {@code 1..KEYS}, as the {@code key} parameter's generator.
     */
    private static final int KEYS = 6;

    private final EclipseObjectConcurrentHashSet<TaggedKey> set = new EclipseObjectConcurrentHashSet<>();

    @Operation
    public boolean add(@Param(name = "key") int key, @Param(name = "tag") int tag) {
        return set.add(new TaggedKey(key, tag));
    }

    @Operation
    public boolean remove(@Param(name = "key") int key) {
        return set.remove(new TaggedKey(key, TaggedKey.NO_TAG));
    }

    @Operation
    public boolean contains(@Param(name = "key") int key) {
        return set.contains(new TaggedKey(key, TaggedKey.NO_TAG));
    }

    @Operation
    public int get(@Param(name = "key") int key) {
        return TaggedKey.tagOf(set.get(new TaggedKey(key, TaggedKey.NO_TAG)));
    }

    @Operation
    public int put(@Param(name = "key") int key, @Param(name = "tag") int tag) {
        return set.put(new TaggedKey(key, tag)).tag();
    }

    @Operation
    public int removeFromPool(@Param(name = "key") int key) {
        return TaggedKey.tagOf(set.removeFromPool(new TaggedKey(key, TaggedKey.NO_TAG)));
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
                .sequentialSpecification(Sequential.class)
                .check(getClass());
    }

    @Test
    void stress() {
        new StressOptions()
                .iterations(50)
                .invocationsPerIteration(5_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(Sequential.class)
                .check(getClass());
    }

    /**
     * The sequential specification: a plain {@link HashMap} from a key to the tag of the instance the set stores for
     * it. A method that returns an instance returns its tag, and {@link TaggedKey#NO_TAG} for none.
     */
    public static class Sequential {
        private final Map<Integer, Integer> tagByKey = new HashMap<>();

        public boolean add(int key, int tag) {
            return tagByKey.putIfAbsent(key, tag) == null;
        }

        public boolean remove(int key) {
            return tagByKey.remove(key) != null;
        }

        public boolean contains(int key) {
            return tagByKey.containsKey(key);
        }

        public int get(int key) {
            return tagByKey.getOrDefault(key, TaggedKey.NO_TAG);
        }

        public int put(int key, int tag) {
            final Integer stored = tagByKey.putIfAbsent(key, tag);
            if (stored == null) {
                return tag;
            }
            return stored;
        }

        public int removeFromPool(int key) {
            final Integer removed = tagByKey.remove(key);
            if (removed == null) {
                return TaggedKey.NO_TAG;
            }
            return removed;
        }
    }
}
