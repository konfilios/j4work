package org.j4work.collections.verification.lincheck.skiplist;

import java.util.OptionalLong;
import org.j4work.collections.primitive.set.ConcurrentSortedLongSet;
import org.j4work.collections.skiplist.primitive.set.LongConcurrentSkipListSet;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of a range view of the primitive long skip list set, together with the set it is a view of, against
 * the sequential specification {@link SequentialLongSetView}.
 *
 * <p>The state is one set and its view {@code range(3, 6)}. The operations on the view are {@code contains},
 * {@code add} (of elements within the bounds only, because the view rejects any other), {@code remove},
 * {@code findFirst}, {@code findLast}, {@code findFloor}, {@code findCeiling} and {@code isEmpty}; those on the set are
 * {@code add}, {@code remove} and {@code contains}. The elements are 1 to 8, so there are two on each side of the view.
 * An absent result is mapped to {@code null}. Parameters and budget are those of the set test: 3 threads of 3
 * operations; model checking 30 iterations of 1000 invocations, stress 50 iterations of 5000.
 *
 * <p>{@code size} is left out: the view counts by walking its elements one at a time, so under concurrent changes no
 * linearization explains the number. The other operations that walk ({@code forEach}, {@code forEachWhile},
 * {@code toArray}, {@code stream}, the iterator, {@code equals}, {@code hashCode}, {@code toString}) are weakly
 * consistent, and {@code clear}, {@code removeIf}, {@code removeAll}, {@code retainAll}, {@code removeRange} and
 * {@code addAll} work element by element and are not atomic as a whole; all of them are left out for that reason.
 *
 * <p>{@code pollFirst} and {@code pollLast} are left out: a poll is not linearizable in general, as the set test says.
 * The polls of a view are gated by the fixed scenarios of {@link LongSkipListSetViewPollScenariosLincheckTest}.
 */
@Param(name = "element", gen = IntGen.class, conf = "1:8")
@Param(name = "inside", gen = IntGen.class, conf = "3:6")
public class LongSkipListSetViewLincheckTest {
    static final int FIRST_ELEMENT = 3;
    static final int LAST_ELEMENT = 6;

    private final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();
    private final ConcurrentSortedLongSet view = set.range(FIRST_ELEMENT, LAST_ELEMENT);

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
    public boolean viewAdd(@Param(name = "inside") int element) {
        return view.add(element);
    }

    @Operation
    public boolean viewRemove(@Param(name = "element") int element) {
        return view.remove(element);
    }

    @Operation
    public boolean viewContains(@Param(name = "element") int element) {
        return view.contains(element);
    }

    @Operation
    public boolean viewIsEmpty() {
        return view.isEmpty();
    }

    @Operation
    public Long viewFindFirst() {
        return boxed(view.findFirst());
    }

    @Operation
    public Long viewFindLast() {
        return boxed(view.findLast());
    }

    @Operation
    public Long viewFindFloor(@Param(name = "element") int element) {
        return boxed(view.findFloor(element));
    }

    @Operation
    public Long viewFindCeiling(@Param(name = "element") int element) {
        return boxed(view.findCeiling(element));
    }

    @Test
    void modelChecking() {
        new ModelCheckingOptions()
                .iterations(30)
                .invocationsPerIteration(1_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialLongSetView.class)
                .check(getClass());
    }

    @Test
    void stress() {
        new StressOptions()
                .iterations(50)
                .invocationsPerIteration(5_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialLongSetView.class)
                .check(getClass());
    }
}
