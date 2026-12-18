package org.j4work.collections.chm.eclipse.generic.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Spliterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.factory.primitive.IntBags;
import org.eclipse.collections.api.factory.primitive.IntLists;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.ParallelUnsortedSetIterable;
import org.eclipse.collections.impl.set.mutable.UnifiedSet;
import org.j4work.collections.chm.eclipse.ResultForms;
import org.j4work.collections.chm.eclipse.StoredNullGuard;
import org.j4work.collections.chm.eclipse.internal.StoredNull;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * The stand-in for a stored null never leaves the set. The differential test checks the elements of every result at
 * each of its steps; this test names the places one by one on a set that holds a null: every function that a method of
 * the set takes receives null and never the stand-in (each function passes its argument through
 * {@link StoredNullGuard}, and the methods that call a function once per element are counted: every element, the null
 * one included, was seen the same number of times), every iterator, view, wrapper, lazy view, parallel iterable and
 * result is walked or turned into its canonical form, which fails on the stand-in, and the bytes of a serialized set
 * are searched for the name of the stand-in's class. The guard is shown to fail on the stand-in itself. The calls of
 * the pool form with a null key are checked here and not in the differential test, because {@code UnifiedSet} answers
 * {@code get(null)} with an internal object of its own.
 */
class EclipseObjectConcurrentHashSetMarkerNeverLeaksTest {

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2, task -> {
        final Thread thread = new Thread(task);
        thread.setDaemon(true);
        return thread;
    });

    private static final int ELEMENTS = 3;
    private static final int MINIMUM_PASSES = 20;

    private final List<@Nullable String> visited = new ArrayList<>();

    private static EclipseObjectConcurrentHashSet<@Nullable String> setWithNull() {
        final EclipseObjectConcurrentHashSet<@Nullable String> set = new EclipseObjectConcurrentHashSet<>();
        set.add("a");
        set.add(null);
        set.add("b");
        return set;
    }

    private static UnifiedSet<@Nullable String> twinWithNull() {
        return UnifiedSet.newSetWith("a", null, "b");
    }

    private static ParallelUnsortedSetIterable<@Nullable String> twinParallelWithNull() {
        return twinWithNull().asParallel(EXECUTOR, 1);
    }

    /**
     * Eclipse's own classes reject a null element in a few results: an immutable sorted set, and the {@code toSet} of
     * a parallel iterable, which collects into a concurrent map. A {@code UnifiedSet} with the same elements fails
     * the same way, so the call must throw a {@code NullPointerException}, at the root of the cause chain where the
     * parallel iterable wraps it in an {@code ExecutionException}; any other failure, such as the guard's assertion
     * on the stand-in, makes the test fail.
     */
    private static void assertNullPointerAtTheRoot(Executable call) {
        final Throwable thrown = assertThrows(Throwable.class, call);
        Throwable root = thrown;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        assertEquals(NullPointerException.class, root.getClass());
    }

    @Nullable
    private static String guarded(@Nullable String each) {
        return StoredNullGuard.check(each);
    }

    @Nullable
    private String same(@Nullable String each) {
        visited.add(StoredNullGuard.check(each));
        return each;
    }

    private boolean visit(@Nullable String each) {
        same(each);
        return true;
    }

    private String key(@Nullable String each) {
        return String.valueOf(same(each));
    }

    private static int compareGuarded(@Nullable String left, @Nullable String right) {
        return Comparator.nullsFirst(Comparator.<String>naturalOrder()).compare(guarded(left), guarded(right));
    }

    @Test
    void theGuardAndTheFormsFailOnTheStandInItself() {
        final Object standIn = StoredNull.stored(null);
        assertThrows(AssertionError.class, () -> StoredNullGuard.check(standIn));
        assertThrows(AssertionError.class, () -> ResultForms.canonical(standIn));
        assertThrows(AssertionError.class, () -> ResultForms.canonical(List.of(standIn)));
        assertThrows(AssertionError.class, () -> ResultForms.canonical(new Object[] {standIn}));
        assertThrows(AssertionError.class,
                () -> StoredNullGuard.checkBytes("xStoredNullx".getBytes(StandardCharsets.ISO_8859_1)));
    }

    @Test
    void everyFunctionOfAMethodThatCallsItOncePerElementSeesNullAndNeverTheStandIn() {
        final MutableSet<@Nullable String> set = setWithNull();
        set.each(this::same);
        set.forEach(this::same);
        set.forEachWith((each, parameter) -> same(each), "parameter");
        set.forEachWithIndex((each, index) -> same(each));
        set.tap(this::same);
        set.select(this::visit);
        set.reject(each -> !visit(each));
        set.selectWith((each, parameter) -> visit(each), "parameter");
        set.rejectWith((each, parameter) -> !visit(each), "parameter");
        set.select(this::visit, Lists.mutable.empty());
        set.reject(each -> !visit(each), Lists.mutable.empty());
        set.partition(this::visit);
        set.partitionWith((each, parameter) -> visit(each), "parameter");
        set.selectAndRejectWith((each, parameter) -> visit(each), "parameter");
        set.count(this::visit);
        set.countWith((each, parameter) -> visit(each), "parameter");
        set.anySatisfy(each -> !visit(each));
        set.anySatisfyWith((each, parameter) -> !visit(each), "parameter");
        set.allSatisfy(this::visit);
        set.allSatisfyWith((each, parameter) -> visit(each), "parameter");
        set.noneSatisfy(each -> !visit(each));
        set.noneSatisfyWith((each, parameter) -> !visit(each), "parameter");
        set.detect(each -> !visit(each));
        set.detectWith((each, parameter) -> !visit(each), "parameter");
        set.detectOptional(each -> !visit(each));
        set.detectWithOptional((each, parameter) -> !visit(each), "parameter");
        set.detectIfNone(each -> !visit(each), () -> "none");
        set.detectWithIfNone((each, parameter) -> !visit(each), "parameter", () -> "none");
        set.collect(this::same);
        set.collect(this::same, Lists.mutable.empty());
        set.collectWith((each, parameter) -> same(each), "parameter");
        set.collectIf(this::visit, this::same);
        set.flatCollect(each -> Lists.mutable.with(same(each)));
        set.groupBy(this::key);
        set.groupByEach(each -> Lists.mutable.with(key(each)));
        set.groupByUniqueKey(this::key);
        set.countBy(this::key);
        set.countByWith((each, parameter) -> key(each), "parameter");
        set.countByEach(each -> Lists.mutable.with(key(each)));
        set.aggregateBy(this::key, () -> 0, (total, each) -> total + (visit(each) ? 1 : 0));
        set.aggregateInPlaceBy(this::key, () -> Lists.mutable.<String>empty(), (list, each) -> list.add(same(each)));
        set.toMap(this::key, this::same);
        set.toSortedMap(this::key, this::same);
        set.toBiMap(this::key, this::key);
        set.zip(Lists.mutable.with(1, 2, 3)).forEach(pair -> same(pair.getOne()));
        set.zipWithIndex().forEach(pair -> same(pair.getOne()));
        set.makeString(this::key, "<", ", ", ">");
        set.removeIf(each -> !visit(each));
        set.removeIfWith((each, parameter) -> !visit(each), "parameter");
        set.injectInto(Integer.valueOf(0), (total, each) -> total + (visit(each) ? 1 : 0));
        set.injectIntoWith(Integer.valueOf(0), (total, each, parameter) -> total + (visit(each) ? 1 : 0), "parameter");
        set.injectIntoInt(0, (total, each) -> total + (visit(each) ? 1 : 0));
        set.injectIntoLong(0L, (total, each) -> total + (visit(each) ? 1 : 0));
        set.injectIntoFloat(0.0f, (total, each) -> total + (visit(each) ? 1 : 0));
        set.injectIntoDouble(0.0, (total, each) -> total + (visit(each) ? 1 : 0));
        set.sumOfInt(each -> visit(each) ? 1 : 0);
        set.sumOfLong(each -> visit(each) ? 1L : 0L);
        set.sumOfFloat(each -> visit(each) ? 1.0f : 0.0f);
        set.sumOfDouble(each -> visit(each) ? 1.0 : 0.0);
        set.sumByInt(this::key, each -> visit(each) ? 1 : 0);
        set.sumByLong(this::key, each -> visit(each) ? 1L : 0L);
        set.sumByFloat(this::key, each -> visit(each) ? 1.0f : 0.0f);
        set.sumByDouble(this::key, each -> visit(each) ? 1.0 : 0.0);
        set.summarizeInt(each -> visit(each) ? 1 : 0);
        set.summarizeLong(each -> visit(each) ? 1L : 0L);
        set.summarizeFloat(each -> visit(each) ? 1.0f : 0.0f);
        set.summarizeDouble(each -> visit(each) ? 1.0 : 0.0);
        set.collectBoolean(this::visit);
        set.collectInt(each -> visit(each) ? 1 : 0);
        set.collectLong(each -> visit(each) ? 1L : 0L);
        set.collectDouble(each -> visit(each) ? 1.0 : 0.0);
        set.flatCollectInt(each -> IntLists.mutable.with(visit(each) ? 1 : 0), IntBags.mutable.empty());
        assertEquals(ELEMENTS, set.size());
        assertTrue(visited.size() >= ELEMENTS * MINIMUM_PASSES, "only " + visited.size() + " calls were seen");
        final int nulls = Collections.frequency(visited, null);
        assertEquals(nulls, Collections.frequency(visited, "a"));
        assertEquals(nulls, Collections.frequency(visited, "b"));
        assertEquals(visited.size(), ELEMENTS * nulls);
    }

    @Test
    void everyFunctionOfAMethodThatComparesOrFoldsSeesNullAndNeverTheStandIn() {
        final MutableSet<@Nullable String> set = setWithNull();
        final Comparator<@Nullable String> comparator = (left, right) -> compareGuarded(left, right);
        set.min(comparator);
        set.max(comparator);
        set.maxOptional(comparator);
        set.toSortedList(comparator).forEach(each -> guarded(each));
        set.toSortedSet(comparator).forEach(each -> guarded(each));
        set.toSortedBag(comparator).forEach(each -> guarded(each));
        set.toSortedMap(comparator, each -> each, each -> each);
        set.toImmutableSortedList(comparator);
        assertNullPointerAtTheRoot(() -> set.toImmutableSortedSet(comparator));
        assertNullPointerAtTheRoot(() -> twinWithNull().toImmutableSortedSet(comparator));
        set.toImmutableSortedBag(comparator);
        set.minBy(each -> String.valueOf(guarded(each)));
        set.maxBy(each -> String.valueOf(guarded(each)));
        set.minByOptional(each -> String.valueOf(guarded(each)));
        set.toSortedListBy(each -> String.valueOf(guarded(each)));
        set.toSortedSetBy(each -> String.valueOf(guarded(each)));
        set.toSortedBagBy(each -> String.valueOf(guarded(each)));
        set.reduce((left, right) -> guarded(left) + guarded(right));
        set.reduceInPlace(() -> new StringBuilder(), (builder, each) -> builder.append(guarded(each)));
        assertEquals(ELEMENTS, set.size());
    }

    private static void walk(Iterable<@Nullable String> iterable) {
        for (String each : iterable) {
            guarded(each);
        }
    }

    @Test
    void noIteratorViewOrResultReturnsTheStandIn() {
        final EclipseObjectConcurrentHashSet<@Nullable String> set = setWithNull();
        final Iterator<@Nullable String> iterator = set.iterator();
        while (iterator.hasNext()) {
            guarded(iterator.next());
        }
        final Spliterator<@Nullable String> spliterator = set.spliterator();
        final Spliterator<@Nullable String> half = spliterator.trySplit();
        if (half != null) {
            half.forEachRemaining(each -> guarded(each));
        }
        spliterator.forEachRemaining(each -> guarded(each));
        set.stream().forEach(each -> guarded(each));
        set.parallelStream().forEach(each -> guarded(each));
        for (Object each : set.toArray()) {
            StoredNullGuard.check(each);
        }
        for (Object each : set.toArray(new String[0])) {
            StoredNullGuard.check(each);
        }
        for (Object each : set.toArray(String[]::new)) {
            StoredNullGuard.check(each);
        }
        walk(set.toList());
        walk(set.toSet());
        walk(set.toBag());
        walk(set.toImmutable());
        walk(set.asLazy());
        walk(set.asUnmodifiable());
        walk(set.asSynchronized());
        walk(set.select(each -> true));
        walk(set.reject(each -> false));
        walk(set.clone());
        walk(set.newEmpty().withAll(set));
        assertTrue(set.toString().contains("null"));
        assertTrue(set.makeString().contains("null"));
    }

    @Test
    void theCanonicalFormOfEveryKindOfResultOfTheSetHoldsNoStandIn() {
        final EclipseObjectConcurrentHashSet<@Nullable String> set = setWithNull();
        final MutableSet<@Nullable String> other = Sets.mutable.with("b", "c", null);
        for (Object result : List.of(set.toList(), set.toSet(), set.toBag(), set.toImmutable(), set.asLazy(),
                set.asUnmodifiable(), set.asSynchronized(), set.select(each -> true), set.reject(each -> false),
                set.selectInstancesOf(String.class), set.collect(each -> each),
                set.collectIf(each -> true, each -> each),
                set.flatCollect(each -> Lists.mutable.with(each)), set.zip(Lists.mutable.with(1, 2, 3)),
                set.zipWithIndex(), set.chunk(2), set.partition(each -> true), set.groupBy(each -> "group"),
                set.union(other), set.intersect(other), set.difference(other), set.symmetricDifference(other),
                set.cartesianProduct(Sets.mutable.with(1)), set.powerSet(), set.clone(), set.newEmpty().withAll(set),
                set.toImmutableList(), set.toImmutableSet(), set.toImmutableBag(), set.stream(), set.spliterator(),
                set.toMap(each -> String.valueOf(each), each -> each), set.toArray())) {
            ResultForms.canonical(result);
        }
    }

    @Test
    void theParallelIterableOfASetWithNullHandsNullToEveryFunctionAndResult() {
        final EclipseObjectConcurrentHashSet<@Nullable String> set = setWithNull();
        final ParallelUnsortedSetIterable<@Nullable String> parallel = set.asParallel(EXECUTOR, 1);
        parallel.forEach(each -> guarded(each));
        assertEquals(false, parallel.anySatisfy(each -> guarded(each) != each));
        assertEquals(true, parallel.allSatisfy(each -> guarded(each) == each));
        parallel.detect(each -> guarded(each) == null);
        assertEquals(1L, parallel.count(each -> guarded(each) == null));
        assertNullPointerAtTheRoot(() -> parallel.select(each -> guarded(each) == each).toSet());
        assertNullPointerAtTheRoot(() -> parallel.toSet());
        assertNullPointerAtTheRoot(() -> twinParallelWithNull().toSet());
        ResultForms.canonical(parallel.reject(each -> guarded(each) != each).toList());
        ResultForms.canonical(parallel.collect(each -> guarded(each)).toList());
        ResultForms.canonical(parallel.toList());
        ResultForms.canonical(parallel.toArray());
        assertEquals(ELEMENTS, parallel.toList().size());
        assertTrue(parallel.toList().contains(null));
    }

    @Test
    void thePoolFormWithANullKeyAnswersNullAndTreatsTheNullElementAsAnyOther() {
        final EclipseObjectConcurrentHashSet<@Nullable String> set = setWithNull();
        assertNull(set.get(null));
        assertNull(set.put(null));
        assertEquals(ELEMENTS, set.size());
        assertTrue(set.contains(null));
        assertNull(set.removeFromPool(null));
        assertEquals(ELEMENTS - 1, set.size());
        assertTrue(!set.contains(null));
        assertNull(set.put(null));
        assertEquals(ELEMENTS, set.size());
        assertTrue(set.contains(null));
        assertNull(set.removeFromPool("absent"));
        assertEquals("a", set.get("a"));
    }

    @Test
    void theBytesOfASerializedSetNeverNameTheStandIn() throws IOException, ClassNotFoundException {
        final EclipseObjectConcurrentHashSet<@Nullable String> set = setWithNull();
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(set);
        }
        StoredNullGuard.checkBytes(bytes.toByteArray());
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            final Object restored = in.readObject();
            assertEquals(set, restored);
            assertTrue(set.contains(null));
        }
    }
}
