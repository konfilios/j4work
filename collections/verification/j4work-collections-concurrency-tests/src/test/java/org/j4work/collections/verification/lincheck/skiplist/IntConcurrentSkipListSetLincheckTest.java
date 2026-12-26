package org.j4work.collections.verification.lincheck.skiplist;

import java.util.OptionalInt;
import java.util.TreeSet;
import org.j4work.collections.skiplist.primitive.set.IntConcurrentSkipListSet;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of the primitive int skip list set against the sequential specification {@link TreeSet} of
 * {@link Integer}.
 *
 * <p>The operations are {@code add}, {@code remove}, {@code contains}, {@code findFirst}, {@code findLast},
 * {@code findFloor}, {@code findCeiling}, {@code findLower} and {@code findHigher}, over 6 elements; an absent result
 * is mapped to {@code null}. Parameters and budget are those of the boxed set test: 3 threads of 3 operations; model
 * checking 30 iterations of 1000 invocations, stress 50 iterations of 5000.
 *
 * <p>{@code size} is left out: the count is adjusted after the removal or the insertion has taken effect, so between
 * the two a concurrent {@code size} reads a number no linearization explains (seen with a poll that had marked its
 * node and not yet counted it down, while an insertion of the same element counted up: 2 for a set of one element).
 * The JDK's skip lists document the same about their {@code size}.
 *
 * <p>{@code pollFirst} and {@code pollLast} are left out: a poll is not linearizable in general. The set holds 4; one
 * thread polls while another adds 1 and asks whether 4 is present. The poll may find 4 first, be switched out, see 1
 * added and 4 reported present, and then delete 4 and hand it over. Every linearization of that execution puts the poll
 * before the addition of 1 (4 was the first element only then) and the question after it, where 4 is gone, so none
 * explains the answer. What a poll guarantees is that the element handed over was the first (last) element at some
 * moment during the call and that no other call is handed it. The polls are gated by the fixed scenarios of
 * {@link IntConcurrentSkipListSetPollScenariosLincheckTest}, each judged against a table of the results that promise
 * allows; the scenario {@code pollFirstAgainstASmallerElement} is this interleaving.
 *
 * <p>{@code removeRange} is left out: it removes the elements one at a time and is documented as not atomic as a
 * whole, so no linearization explains it.
 */
@Param(name = "element", gen = IntGen.class, conf = "1:6")
public class IntConcurrentSkipListSetLincheckTest {

    private final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();

    private static Integer boxed(OptionalInt result) {
        return result.isPresent() ? result.getAsInt() : null;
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
    public Integer findFirst() {
        return boxed(set.findFirst());
    }

    @Operation
    public Integer findLast() {
        return boxed(set.findLast());
    }

    @Operation
    public Integer findFloor(@Param(name = "element") int element) {
        return boxed(set.findFloor(element));
    }

    @Operation
    public Integer findCeiling(@Param(name = "element") int element) {
        return boxed(set.findCeiling(element));
    }

    @Operation
    public Integer findLower(@Param(name = "element") int element) {
        return boxed(set.findLower(element));
    }

    @Operation
    public Integer findHigher(@Param(name = "element") int element) {
        return boxed(set.findHigher(element));
    }

    @Test
    void modelChecking() {
        new ModelCheckingOptions()
                .iterations(30)
                .invocationsPerIteration(1_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialIntSet.class)
                .check(getClass());
    }

    @Test
    void stress() {
        new StressOptions()
                .iterations(50)
                .invocationsPerIteration(5_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialIntSet.class)
                .check(getClass());
    }

    /**
     * The sequential specification: a plain {@link TreeSet} of {@link Integer} with the same operations.
     */
    public static class SequentialIntSet {
        private final TreeSet<Integer> set = new TreeSet<>();

        public boolean add(int element) {
            return set.add(element);
        }

        public boolean remove(int element) {
            return set.remove(element);
        }

        public boolean contains(int element) {
            return set.contains(element);
        }

        public Integer findFirst() {
            return set.isEmpty() ? null : set.first();
        }

        public Integer findLast() {
            return set.isEmpty() ? null : set.last();
        }

        public Integer findFloor(int element) {
            return set.floor(element);
        }

        public Integer findCeiling(int element) {
            return set.ceiling(element);
        }

        public Integer findLower(int element) {
            return set.lower(element);
        }

        public Integer findHigher(int element) {
            return set.higher(element);
        }
    }
}
