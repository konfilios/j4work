package org.j4work.collections.chm.readable;

import org.j4work.collections.chm.generic.map.AbstractJavaUtilConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Differential test of the 31 bulk operations of {@link ObjectObjectConcurrentHashMap} against the verbatim extraction
 * ({@code j4work-collections-chm-reference}) holding the same content, for the plain map.
 *
 * <p>Every operation runs at parallelism threshold 1 (forked into as many tasks as the table allows) and at
 * {@code Long.MAX_VALUE} (a single task), on maps of 0, 1, 1,000 and 100,000 entries with distinct hash codes and on
 * two maps whose keys share a handful of hash codes, so that their buckets are tree bins. A reduction or count must be
 * equal; a {@code forEach} must visit the same multiset of elements; a search returns a matching element, so it
 * must be null exactly when the extraction finds none, and otherwise satisfy the search predicate. The transformers
 * return null for a part of the elements, which is the "skip a null transformation" case of the transforming
 * {@code forEach} and of the {@code reduce} family; one search matches nothing and one matches many.
 */
class BulkOperationsDifferentialTest {

    private static final long SEQUENTIAL = Long.MAX_VALUE;
    private static final long FORKED = 1L;
    private static final int DISTINCT_HASHES = Integer.MAX_VALUE;

    static Stream<Arguments> scenarios() {
        final List<Arguments> scenarios = new ArrayList<>();
        for (final long threshold : new long[] {FORKED, SEQUENTIAL}) {
            scenarios.add(Arguments.of(threshold, 0, DISTINCT_HASHES));
            scenarios.add(Arguments.of(threshold, 1, DISTINCT_HASHES));
            scenarios.add(Arguments.of(threshold, 1_000, DISTINCT_HASHES));
            scenarios.add(Arguments.of(threshold, 100_000, DISTINCT_HASHES));
            scenarios.add(Arguments.of(threshold, 1_000, 8));
            scenarios.add(Arguments.of(threshold, 20_000, 16));
        }
        return scenarios.stream();
    }

    private static int valueOfKey(int identifier) {
        return identifier * 7 + 1;
    }

    private static AbstractJavaUtilConcurrentHashMap<CollidingBulkKey, Integer> subject(int size,
            int hashBuckets) {
        final AbstractJavaUtilConcurrentHashMap<CollidingBulkKey, Integer> map = new ObjectObjectConcurrentHashMap<>();
        for (int identifier = 0; identifier < size; identifier++) {
            map.put(new CollidingBulkKey(identifier, hashBuckets), valueOfKey(identifier));
        }
        return map;
    }

    private static org.j4work.collections.reference.chm.ConcurrentHashMap<CollidingBulkKey, Integer> reference(
            int size,
            int hashBuckets) {
        final org.j4work.collections.reference.chm.ConcurrentHashMap<CollidingBulkKey, Integer> map =
                new org.j4work.collections.reference.chm.ConcurrentHashMap<>();
        for (int identifier = 0; identifier < size; identifier++) {
            map.put(new CollidingBulkKey(identifier, hashBuckets), valueOfKey(identifier));
        }
        return map;
    }

    /**
     * What a transformer or search function returns for an element: absent for about a third of them.
     */
    private static boolean selected(int identifier) {
        return identifier % 3 != 0;
    }

    private static boolean matchesMany(int identifier) {
        return identifier % 5 == 0;
    }

    private static List<Object> sorted(Collection<?> visited) {
        final List<Object> copy = new ArrayList<>(visited);
        copy.sort((left, right) -> left.toString().compareTo(right.toString()));
        return copy;
    }

    private static void assertSameVisits(Collection<?> expected, Collection<?> actual) {
        assertEquals(sorted(expected), sorted(actual));
    }

    private static CollidingBulkKey larger(CollidingBulkKey left, CollidingBulkKey right) {
        return left.identifier() >= right.identifier() ? left : right;
    }

    private static Map.Entry<CollidingBulkKey, Integer> largerEntry(Map.Entry<CollidingBulkKey, Integer> left,
            Map.Entry<CollidingBulkKey, Integer> right) {
        return left.getKey().identifier() >= right.getKey().identifier() ? left : right;
    }

    private static String describe(Map.Entry<CollidingBulkKey, Integer> entry) {
        return entry == null ? "none" : entry.getKey() + "=" + entry.getValue();
    }

    /**
     * The search result must be null iff the extraction found nothing, and must otherwise be one of the matches.
     */
    private static void assertSearchResult(Integer expected, Integer actual, int identifierBound) {
        if (expected == null) {
            assertNull(actual);
            return;
        }
        assertNotNull(actual);
        assertTrue(actual >= 0 && actual < identifierBound && matchesMany(actual), "not a match: " + actual);
    }

    // ----- mappings (key, value) ------------------------------------------------------------------------------

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachMapping(long threshold, int size, int hashBuckets) {
        final Collection<String> expected = new ConcurrentLinkedQueue<>();
        final Collection<String> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEach(threshold, (key, value) -> expected.add(key + ":" + value));
        subject(size, hashBuckets).forEach(threshold, (key, value) -> actual.add(key + ":" + value));
        assertEquals(size, actual.size());
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachTransformedMapping(long threshold, int size, int hashBuckets) {
        final Collection<String> expected = new ConcurrentLinkedQueue<>();
        final Collection<String> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEach(threshold,
                (key, value) -> selected(key.identifier()) ? key + "/" + value : null, expected::add);
        subject(size, hashBuckets).forEach(threshold,
                (key, value) -> selected(key.identifier()) ? key + "/" + value : null, actual::add);
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchMappingsMatchingMany(long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).search(threshold,
                (key,
                value) -> matchesMany(key.identifier()) && value == valueOfKey(key.identifier()) ? key.identifier()
                : null);
        final Integer actual = subject(size, hashBuckets).search(threshold,
                (key,
                value) -> matchesMany(key.identifier()) && value == valueOfKey(key.identifier()) ? key.identifier()
                : null);
        assertSearchResult(expected, actual, size);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchMappingsMatchingNothing(long threshold, int size, int hashBuckets) {
        assertNull(reference(size, hashBuckets).search(threshold, (key, value) -> value < 0 ? key : null));
        assertNull(subject(size, hashBuckets).search(threshold, (key, value) -> value < 0 ? key : null));
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceMappings(long threshold, int size, int hashBuckets) {
        final String expected = reference(size, hashBuckets).reduce(threshold,
                (key, value) -> selected(key.identifier()) ? String.valueOf(value) : null,
                (left, right) -> left.compareTo(right) >= 0 ? left : right);
        final String actual = subject(size, hashBuckets).reduce(threshold,
                (key, value) -> selected(key.identifier()) ? String.valueOf(value) : null,
                (left, right) -> left.compareTo(right) >= 0 ? left : right);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceMappingsToDouble(long threshold, int size, int hashBuckets) {
        final double expected = reference(size, hashBuckets).reduceToDouble(threshold,
                (key, value) -> key.identifier() * 0.5 + value, 0.0, Double::sum);
        final double actual = subject(size, hashBuckets).reduceToDouble(threshold,
                (key, value) -> key.identifier() * 0.5 + value, 0.0, Double::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceMappingsToLong(long threshold, int size, int hashBuckets) {
        final long expected = reference(size, hashBuckets).reduceToLong(threshold,
                (key, value) -> (long) key.identifier() * value, 0L, Long::sum);
        final long actual = subject(size, hashBuckets).reduceToLong(threshold,
                (key, value) -> (long) key.identifier() * value, 0L, Long::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceMappingsToInt(long threshold, int size, int hashBuckets) {
        final int expected = reference(size, hashBuckets).reduceToInt(threshold,
                (key, value) -> key.identifier() + value, Integer.MIN_VALUE, Math::max);
        final int actual = subject(size, hashBuckets).reduceToInt(threshold,
                (key, value) -> key.identifier() + value, Integer.MIN_VALUE, Math::max);
        assertEquals(expected, actual);
    }

    // ----- keys -----------------------------------------------------------------------------------------------

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachKey(long threshold, int size, int hashBuckets) {
        final Collection<CollidingBulkKey> expected = new ConcurrentLinkedQueue<>();
        final Collection<CollidingBulkKey> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEachKey(threshold, expected::add);
        subject(size, hashBuckets).forEachKey(threshold, actual::add);
        assertEquals(size, actual.size());
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachTransformedKey(long threshold, int size, int hashBuckets) {
        final Collection<Integer> expected = new ConcurrentLinkedQueue<>();
        final Collection<Integer> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEachKey(threshold, key -> selected(key.identifier()) ? key.identifier() : null,
                expected::add);
        subject(size, hashBuckets).forEachKey(threshold,
                key -> selected(key.identifier()) ? key.identifier() : null,
                actual::add);
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchKeysMatchingMany(long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).searchKeys(threshold,
                key -> matchesMany(key.identifier()) ? key.identifier() : null);
        final Integer actual = subject(size, hashBuckets).searchKeys(threshold,
                key -> matchesMany(key.identifier()) ? key.identifier() : null);
        assertSearchResult(expected, actual, size);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchKeysMatchingNothing(long threshold, int size, int hashBuckets) {
        assertNull(reference(size, hashBuckets).searchKeys(threshold, key -> key.identifier() < 0 ? key : null));
        assertNull(subject(size, hashBuckets).searchKeys(threshold, key -> key.identifier() < 0 ? key : null));
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceKeys(long threshold, int size, int hashBuckets) {
        final CollidingBulkKey expected = reference(size, hashBuckets).reduceKeys(threshold,
                BulkOperationsDifferentialTest::larger);
        final CollidingBulkKey actual = subject(size, hashBuckets).reduceKeys(threshold,
                BulkOperationsDifferentialTest::larger);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceTransformedKeys(long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).reduceKeys(threshold,
                key -> selected(key.identifier()) ? key.identifier() : null, Integer::sum);
        final Integer actual = subject(size, hashBuckets).reduceKeys(threshold,
                key -> selected(key.identifier()) ? key.identifier() : null, Integer::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceKeysToDouble(long threshold, int size, int hashBuckets) {
        final double expected = reference(size, hashBuckets).reduceKeysToDouble(threshold,
                key -> key.identifier() * 0.5, 0.0, Double::sum);
        final double actual = subject(size, hashBuckets).reduceKeysToDouble(threshold,
                key -> key.identifier() * 0.5, 0.0, Double::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceKeysToLong(long threshold, int size, int hashBuckets) {
        final long expected = reference(size, hashBuckets).reduceKeysToLong(threshold,
                key -> (long) key.identifier() * key.identifier(), 0L, Long::sum);
        final long actual = subject(size, hashBuckets).reduceKeysToLong(threshold,
                key -> (long) key.identifier() * key.identifier(), 0L, Long::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceKeysToInt(long threshold, int size, int hashBuckets) {
        final int expected = reference(size, hashBuckets).reduceKeysToInt(threshold,
                CollidingBulkKey::identifier, Integer.MIN_VALUE, Math::max);
        final int actual = subject(size, hashBuckets).reduceKeysToInt(threshold,
                CollidingBulkKey::identifier, Integer.MIN_VALUE, Math::max);
        assertEquals(expected, actual);
    }

    // ----- values ---------------------------------------------------------------------------------------------

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachValue(long threshold, int size, int hashBuckets) {
        final Collection<Integer> expected = new ConcurrentLinkedQueue<>();
        final Collection<Integer> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEachValue(threshold, expected::add);
        subject(size, hashBuckets).forEachValue(threshold, actual::add);
        assertEquals(size, actual.size());
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachTransformedValue(long threshold, int size, int hashBuckets) {
        final Collection<Integer> expected = new ConcurrentLinkedQueue<>();
        final Collection<Integer> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEachValue(threshold, value -> value % 2 == 0 ? value / 2 : null, expected::add);
        subject(size, hashBuckets).forEachValue(threshold, value -> value % 2 == 0 ? value / 2 : null,
                actual::add);
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchValuesMatchingMany(long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).searchValues(threshold,
                value -> (value - 1) / 7 % 5 == 0 ? (value - 1) / 7 : null);
        final Integer actual = subject(size, hashBuckets).searchValues(threshold,
                value -> (value - 1) / 7 % 5 == 0 ? (value - 1) / 7 : null);
        assertSearchResult(expected, actual, size);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchValuesMatchingNothing(long threshold, int size, int hashBuckets) {
        assertNull(reference(size, hashBuckets).searchValues(threshold, value -> value < 0 ? value : null));
        assertNull(subject(size, hashBuckets).searchValues(threshold, value -> value < 0 ? value : null));
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceValues(long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).reduceValues(threshold, Math::max);
        final Integer actual = subject(size, hashBuckets).reduceValues(threshold, Math::max);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceTransformedValues(long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).reduceValues(threshold,
                value -> value % 2 == 0 ? value / 2 : null, Integer::sum);
        final Integer actual = subject(size, hashBuckets).reduceValues(threshold,
                value -> value % 2 == 0 ? value / 2 : null, Integer::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceValuesToDouble(long threshold, int size, int hashBuckets) {
        final double expected = reference(size, hashBuckets).reduceValuesToDouble(threshold,
                value -> value * 0.5, 0.0, Double::sum);
        final double actual = subject(size, hashBuckets).reduceValuesToDouble(threshold,
                value -> value * 0.5, 0.0, Double::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceValuesToLong(long threshold, int size, int hashBuckets) {
        final long expected = reference(size, hashBuckets).reduceValuesToLong(threshold,
                value -> (long) value * value, 0L, Long::sum);
        final long actual = subject(size, hashBuckets).reduceValuesToLong(threshold,
                value -> (long) value * value, 0L, Long::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceValuesToInt(long threshold, int size, int hashBuckets) {
        final int expected = reference(size, hashBuckets).reduceValuesToInt(threshold,
                value -> value, Integer.MIN_VALUE, Math::max);
        final int actual = subject(size, hashBuckets).reduceValuesToInt(threshold,
                value -> value, Integer.MIN_VALUE, Math::max);
        assertEquals(expected, actual);
    }

    // ----- entries --------------------------------------------------------------------------------------------

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachEntry(long threshold, int size, int hashBuckets) {
        final Collection<String> expected = new ConcurrentLinkedQueue<>();
        final Collection<String> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEachEntry(threshold, entry -> expected.add(describe(entry)));
        subject(size, hashBuckets).forEachEntry(threshold, entry -> actual.add(describe(entry)));
        assertEquals(size, actual.size());
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachTransformedEntry(long threshold, int size, int hashBuckets) {
        final Collection<String> expected = new ConcurrentLinkedQueue<>();
        final Collection<String> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEachEntry(threshold,
                entry -> selected(entry.getKey().identifier()) ? describe(entry) : null, expected::add);
        subject(size, hashBuckets).forEachEntry(threshold,
                entry -> selected(entry.getKey().identifier()) ? describe(entry) : null, actual::add);
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchEntriesMatchingMany(long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).searchEntries(threshold,
                entry -> matchesMany(entry.getKey().identifier()) ? entry.getKey().identifier() : null);
        final Integer actual = subject(size, hashBuckets).searchEntries(threshold,
                entry -> matchesMany(entry.getKey().identifier()) ? entry.getKey().identifier() : null);
        assertSearchResult(expected, actual, size);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchEntriesMatchingNothing(long threshold, int size, int hashBuckets) {
        assertNull(reference(size, hashBuckets).searchEntries(threshold, entry -> entry.getValue() < 0 ? entry : null));
        assertNull(subject(size, hashBuckets).searchEntries(threshold,
                entry -> entry.getValue() < 0 ? entry : null));
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceEntries(long threshold, int size, int hashBuckets) {
        final Map.Entry<CollidingBulkKey, Integer> expected = reference(size, hashBuckets).reduceEntries(threshold,
                BulkOperationsDifferentialTest::largerEntry);
        final Map.Entry<CollidingBulkKey, Integer> actual = subject(size, hashBuckets).reduceEntries(threshold,
                BulkOperationsDifferentialTest::largerEntry);
        assertEquals(describe(expected), describe(actual));
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceTransformedEntries(long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).reduceEntries(threshold,
                entry -> selected(entry.getKey().identifier()) ? entry.getValue() : null, Integer::sum);
        final Integer actual = subject(size, hashBuckets).reduceEntries(threshold,
                entry -> selected(entry.getKey().identifier()) ? entry.getValue() : null, Integer::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceEntriesToDouble(long threshold, int size, int hashBuckets) {
        final double expected = reference(size, hashBuckets).reduceEntriesToDouble(threshold,
                entry -> entry.getKey().identifier() * 0.5 + entry.getValue(), 0.0, Double::sum);
        final double actual = subject(size, hashBuckets).reduceEntriesToDouble(threshold,
                entry -> entry.getKey().identifier() * 0.5 + entry.getValue(), 0.0, Double::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceEntriesToLong(long threshold, int size, int hashBuckets) {
        final long expected = reference(size, hashBuckets).reduceEntriesToLong(threshold,
                entry -> (long) entry.getKey().identifier() * entry.getValue(), 0L, Long::sum);
        final long actual = subject(size, hashBuckets).reduceEntriesToLong(threshold,
                entry -> (long) entry.getKey().identifier() * entry.getValue(), 0L, Long::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceEntriesToInt(long threshold, int size, int hashBuckets) {
        final int expected = reference(size, hashBuckets).reduceEntriesToInt(threshold,
                entry -> entry.getKey().identifier() + entry.getValue(), Integer.MIN_VALUE, Math::max);
        final int actual = subject(size, hashBuckets).reduceEntriesToInt(threshold,
                entry -> entry.getKey().identifier() + entry.getValue(), Integer.MIN_VALUE, Math::max);
        assertEquals(expected, actual);
    }
}
