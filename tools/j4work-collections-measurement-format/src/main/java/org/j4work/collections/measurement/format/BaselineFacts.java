package org.j4work.collections.measurement.format;

import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Queue;
import java.util.RandomAccess;
import java.util.SequencedMap;
import java.util.SequencedSet;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * The expectations for every JDK baseline row that is a {@code Map}, {@code Set} or {@code List}.
 */
public final class BaselineFacts {

    private static final String PLAIN = "-";
    private static final List<Class<?>> NONE = List.of();

    private BaselineFacts() {
    }

    public static List<BaselineFact> all() {
        return List.of(
                map("HashMap", IterationOrder.HASH, true, IterationSemantics.FAIL_FAST, true, true, 16,
                        ShrinkPolicy.KEEPS_TABLE, List.of(Map.class), List.of(SequencedMap.class, SortedMap.class,
                                ConcurrentMap.class), true, true, JavadocQuotes.HASH_MAP_THREADS, PLAIN, false),
                map("LinkedHashMap", IterationOrder.INSERTION, false, IterationSemantics.FAIL_FAST, true, true, 16,
                        ShrinkPolicy.KEEPS_TABLE, List.of(Map.class, SequencedMap.class), List.of(SortedMap.class),
                        true, true, JavadocQuotes.LINKED_HASH_MAP_THREADS, PLAIN, false),
                map("TreeMap", IterationOrder.SORTED, false, IterationSemantics.FAIL_FAST, false, true, -1,
                        ShrinkPolicy.RELEASES_ALL, List.of(NavigableMap.class, SortedMap.class, SequencedMap.class),
                        List.of(ConcurrentMap.class), true, true, JavadocQuotes.TREE_MAP_THREADS, PLAIN, false),
                map("ConcurrentHashMap", IterationOrder.HASH, true, IterationSemantics.WEAKLY_CONSISTENT, false,
                        false, 16, ShrinkPolicy.KEEPS_TABLE, List.of(ConcurrentMap.class),
                        List.of(SequencedMap.class, SortedMap.class), true, false,
                        JavadocQuotes.CONCURRENT_HASH_MAP_THREADS, JavadocQuotes.CONCURRENT_HASH_MAP_GUARANTEE, true),
                map("ConcurrentSkipListMap", IterationOrder.SORTED, false, IterationSemantics.WEAKLY_CONSISTENT,
                        false, false, -1, ShrinkPolicy.KEEPS_RESIDUE,
                        List.of(ConcurrentNavigableMap.class, ConcurrentMap.class, NavigableMap.class), NONE, true,
                        true, JavadocQuotes.CONCURRENT_SKIP_LIST_MAP_THREADS,
                        JavadocQuotes.CONCURRENT_SKIP_LIST_MAP_GUARANTEE, true),
                map("Hashtable", IterationOrder.HASH, true, IterationSemantics.FAIL_FAST, false, false, 11,
                        ShrinkPolicy.KEEPS_TABLE, List.of(Map.class), List.of(SequencedMap.class, ConcurrentMap.class),
                        true, true, JavadocQuotes.HASHTABLE_THREADS, PLAIN, false),
                map("Collections.synchronizedMap(HashMap)", IterationOrder.HASH, true, IterationSemantics.FAIL_FAST,
                        true, true, 16, ShrinkPolicy.KEEPS_TABLE, List.of(Map.class),
                        List.of(ConcurrentMap.class, SequencedMap.class), true, false,
                        JavadocQuotes.SYNCHRONIZED_MAP_THREADS, PLAIN, false),
                map("IdentityHashMap", IterationOrder.HASH, false, IterationSemantics.FAIL_FAST, true, true, 32,
                        ShrinkPolicy.KEEPS_TABLE, List.of(Map.class), List.of(SequencedMap.class), true, true,
                        JavadocQuotes.IDENTITY_HASH_MAP_THREADS, PLAIN, false),
                map("WeakHashMap", IterationOrder.HASH, true, IterationSemantics.FAIL_FAST, true, true, 16,
                        ShrinkPolicy.KEEPS_TABLE, List.of(Map.class), List.of(SequencedMap.class), false, false,
                        JavadocQuotes.WEAK_HASH_MAP_THREADS, PLAIN, false),
                map("EnumMap", IterationOrder.ORDINAL, false, IterationSemantics.WEAKLY_CONSISTENT, false, true, 16,
                        ShrinkPolicy.KEEPS_TABLE, List.of(Map.class), List.of(SequencedMap.class), true, true,
                        JavadocQuotes.ENUM_MAP_THREADS, PLAIN, false),
                set("HashSet", IterationOrder.HASH, true, IterationSemantics.FAIL_FAST, true, 16,
                        ShrinkPolicy.KEEPS_TABLE, List.of(Set.class), List.of(SequencedSet.class, SortedSet.class),
                        true, true, JavadocQuotes.HASH_SET_THREADS, PLAIN, false),
                set("LinkedHashSet", IterationOrder.INSERTION, false, IterationSemantics.FAIL_FAST, true, 16,
                        ShrinkPolicy.KEEPS_TABLE, List.of(Set.class, SequencedSet.class),
                        List.of(SortedSet.class), true, true, JavadocQuotes.LINKED_HASH_SET_THREADS, PLAIN, false),
                set("TreeSet", IterationOrder.SORTED, false, IterationSemantics.FAIL_FAST, false, -1,
                        ShrinkPolicy.RELEASES_ALL, List.of(NavigableSet.class, SortedSet.class, SequencedSet.class),
                        NONE, true, true, JavadocQuotes.TREE_SET_THREADS, PLAIN, false),
                set("ConcurrentHashMap.newKeySet()", IterationOrder.HASH, true, IterationSemantics.WEAKLY_CONSISTENT,
                        false, 16, ShrinkPolicy.KEEPS_TABLE, List.of(Set.class),
                        List.of(SequencedSet.class, SortedSet.class), true, false,
                        JavadocQuotes.CONCURRENT_HASH_MAP_THREADS, JavadocQuotes.CONCURRENT_HASH_MAP_GUARANTEE, true),
                set("ConcurrentSkipListSet", IterationOrder.SORTED, false, IterationSemantics.WEAKLY_CONSISTENT,
                        false, -1, ShrinkPolicy.KEEPS_RESIDUE, List.of(NavigableSet.class, SortedSet.class), NONE,
                        true, true, JavadocQuotes.CONCURRENT_SKIP_LIST_SET_THREADS,
                        JavadocQuotes.CONCURRENT_SKIP_LIST_SET_GUARANTEE, true),
                set("CopyOnWriteArraySet (weak floor: 2-3 objects)", IterationOrder.INSERTION, false,
                        IterationSemantics.SNAPSHOT, true, 1, ShrinkPolicy.RELEASES_ALL, List.of(Set.class),
                        List.of(SortedSet.class), true, false, JavadocQuotes.COPY_ON_WRITE_SET_THREADS,
                        JavadocQuotes.COPY_ON_WRITE_SET_GUARANTEE, true),
                set("EnumSet", IterationOrder.ORDINAL, false, IterationSemantics.WEAKLY_CONSISTENT, false, -1,
                        ShrinkPolicy.RELEASES_ALL, List.of(Set.class), List.of(SequencedSet.class), true, true,
                        JavadocQuotes.ENUM_SET_THREADS, PLAIN, false),
                set("ArrayList", IterationOrder.INSERTION, false, IterationSemantics.FAIL_FAST, true, 10,
                        ShrinkPolicy.KEEPS_TABLE, List.of(List.class, RandomAccess.class), List.of(Deque.class),
                        true, true, JavadocQuotes.ARRAY_LIST_THREADS, PLAIN, false),
                set("LinkedList", IterationOrder.INSERTION, false, IterationSemantics.FAIL_FAST, true, -1,
                        ShrinkPolicy.RELEASES_ALL, List.of(List.class, Deque.class), List.of(RandomAccess.class),
                        true, true, JavadocQuotes.LINKED_LIST_THREADS, PLAIN, false),
                set("CopyOnWriteArrayList (weak floor: 2-3 objects)", IterationOrder.INSERTION, false,
                        IterationSemantics.SNAPSHOT, true, 1, ShrinkPolicy.RELEASES_ALL,
                        List.of(List.class, RandomAccess.class), List.of(Deque.class), true, true,
                        JavadocQuotes.COPY_ON_WRITE_LIST_THREADS, JavadocQuotes.COPY_ON_WRITE_LIST_GUARANTEE, true),
                set("Vector", IterationOrder.INSERTION, false, IterationSemantics.FAIL_FAST, true, 10,
                        ShrinkPolicy.KEEPS_TABLE, List.of(List.class, RandomAccess.class), List.of(Deque.class), true,
                        true, JavadocQuotes.VECTOR_THREADS, PLAIN, false),
                set("ConcurrentLinkedQueue", IterationOrder.INSERTION, false, IterationSemantics.WEAKLY_CONSISTENT,
                        false, -1, ShrinkPolicy.RELEASES_ALL, List.of(Queue.class), List.of(List.class), true, false,
                        JavadocQuotes.CONCURRENT_LINKED_QUEUE_THREADS, JavadocQuotes.CONCURRENT_LINKED_QUEUE_GUARANTEE,
                        true),
                set("ConcurrentLinkedDeque", IterationOrder.INSERTION, false, IterationSemantics.WEAKLY_CONSISTENT,
                        false, -1, ShrinkPolicy.KEEPS_RESIDUE, List.of(Deque.class), List.of(List.class), true, false,
                        JavadocQuotes.CONCURRENT_LINKED_DEQUE_THREADS, JavadocQuotes.CONCURRENT_LINKED_DEQUE_GUARANTEE,
                        true));
    }

    /**
     * A map row: keys and values are separate policies.
     */
    private static BaselineFact map(String rowName, IterationOrder order, boolean orderChangesOnResize,
            IterationSemantics semantics, boolean nullKey, boolean nullValue, long slotsAtOne, ShrinkPolicy shrink,
            List<Class<?>> interfaces, List<Class<?>> notInterfaces, boolean serializable, boolean cloneable,
            String threadSafety, String concurrencyGuarantee, boolean concurrentSizeChecked) {
        return new BaselineFact(rowName, order, orderChangesOnResize, semantics, nullKey, nullValue,
                concurrentSizeChecked, slotsAtOne, shrink, interfaces, notInterfaces, serializable, cloneable,
                threadSafety, concurrencyGuarantee);
    }

    /**
     * A set or list row: one null policy for the elements.
     */
    private static BaselineFact set(String rowName, IterationOrder order, boolean orderChangesOnResize,
            IterationSemantics semantics, boolean nullElement, long slotsAtOne, ShrinkPolicy shrink,
            List<Class<?>> interfaces, List<Class<?>> notInterfaces, boolean serializable, boolean cloneable,
            String threadSafety, String concurrencyGuarantee, boolean concurrentSizeChecked) {
        return new BaselineFact(rowName, order, orderChangesOnResize, semantics, nullElement, nullElement,
                concurrentSizeChecked, slotsAtOne, shrink, interfaces, notInterfaces, serializable, cloneable,
                threadSafety, concurrencyGuarantee);
    }
}
