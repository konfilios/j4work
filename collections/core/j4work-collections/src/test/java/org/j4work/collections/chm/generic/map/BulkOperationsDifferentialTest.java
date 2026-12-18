package org.j4work.collections.chm.generic.map;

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
 * Differential test of the 31 bulk operations of {@link ViewlessConcurrentHashMap} against the verbatim extraction
 * ({@code j4work-collections-chm-reference}) holding the same content, for the viewless map.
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
        for (final MapSibling sibling : MapSibling.values()) {
            for (final long threshold : new long[] {FORKED, SEQUENTIAL}) {
                scenarios.add(Arguments.of(sibling, threshold, 0, DISTINCT_HASHES));
                scenarios.add(Arguments.of(sibling, threshold, 1, DISTINCT_HASHES));
                scenarios.add(Arguments.of(sibling, threshold, 1_000, DISTINCT_HASHES));
                scenarios.add(Arguments.of(sibling, threshold, 100_000, DISTINCT_HASHES));
                scenarios.add(Arguments.of(sibling, threshold, 1_000, 8));
                scenarios.add(Arguments.of(sibling, threshold, 20_000, 16));
            }
        }
        return scenarios.stream();
    }

    private static int valueOfKey(int identifier) {
        return identifier * 7 + 1;
    }

    private static AbstractJavaUtilConcurrentHashMap<CollidingBulkKey, Integer> subject(MapSibling sibling, int size,
            int hashBuckets) {
        final AbstractJavaUtilConcurrentHashMap<CollidingBulkKey, Integer> map = sibling.create();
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
    void forEachMapping(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Collection<String> expected = new ConcurrentLinkedQueue<>();
        final Collection<String> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEach(threshold, (key, value) -> expected.add(key + ":" + value));
        subject(sibling, size, hashBuckets).forEach(threshold, (key, value) -> actual.add(key + ":" + value));
        assertEquals(size, actual.size());
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachTransformedMapping(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Collection<String> expected = new ConcurrentLinkedQueue<>();
        final Collection<String> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEach(threshold,
                (key, value) -> selected(key.identifier()) ? key + "/" + value : null, expected::add);
        subject(sibling, size, hashBuckets).forEach(threshold,
                (key, value) -> selected(key.identifier()) ? key + "/" + value : null, actual::add);
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchMappingsMatchingMany(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).search(threshold,
                (key,
                value) -> matchesMany(key.identifier()) && value == valueOfKey(key.identifier()) ? key.identifier()
                : null);
        final Integer actual = subject(sibling, size, hashBuckets).search(threshold,
                (key,
                value) -> matchesMany(key.identifier()) && value == valueOfKey(key.identifier()) ? key.identifier()
                : null);
        assertSearchResult(expected, actual, size);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchMappingsMatchingNothing(MapSibling sibling, long threshold, int size, int hashBuckets) {
        assertNull(reference(size, hashBuckets).search(threshold, (key, value) -> value < 0 ? key : null));
        assertNull(subject(sibling, size, hashBuckets).search(threshold, (key, value) -> value < 0 ? key : null));
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceMappings(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final String expected = reference(size, hashBuckets).reduce(threshold,
                (key, value) -> selected(key.identifier()) ? String.valueOf(value) : null,
                (left, right) -> left.compareTo(right) >= 0 ? left : right);
        final String actual = subject(sibling, size, hashBuckets).reduce(threshold,
                (key, value) -> selected(key.identifier()) ? String.valueOf(value) : null,
                (left, right) -> left.compareTo(right) >= 0 ? left : right);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceMappingsToDouble(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final double expected = reference(size, hashBuckets).reduceToDouble(threshold,
                (key, value) -> key.identifier() * 0.5 + value, 0.0, Double::sum);
        final double actual = subject(sibling, size, hashBuckets).reduceToDouble(threshold,
                (key, value) -> key.identifier() * 0.5 + value, 0.0, Double::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceMappingsToLong(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final long expected = reference(size, hashBuckets).reduceToLong(threshold,
                (key, value) -> (long) key.identifier() * value, 0L, Long::sum);
        final long actual = subject(sibling, size, hashBuckets).reduceToLong(threshold,
                (key, value) -> (long) key.identifier() * value, 0L, Long::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceMappingsToInt(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final int expected = reference(size, hashBuckets).reduceToInt(threshold,
                (key, value) -> key.identifier() + value, Integer.MIN_VALUE, Math::max);
        final int actual = subject(sibling, size, hashBuckets).reduceToInt(threshold,
                (key, value) -> key.identifier() + value, Integer.MIN_VALUE, Math::max);
        assertEquals(expected, actual);
    }

    // ----- keys -----------------------------------------------------------------------------------------------

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachKey(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Collection<CollidingBulkKey> expected = new ConcurrentLinkedQueue<>();
        final Collection<CollidingBulkKey> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEachKey(threshold, expected::add);
        subject(sibling, size, hashBuckets).forEachKey(threshold, actual::add);
        assertEquals(size, actual.size());
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachTransformedKey(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Collection<Integer> expected = new ConcurrentLinkedQueue<>();
        final Collection<Integer> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEachKey(threshold, key -> selected(key.identifier()) ? key.identifier() : null,
                expected::add);
        subject(sibling, size, hashBuckets).forEachKey(threshold,
                key -> selected(key.identifier()) ? key.identifier() : null,
                actual::add);
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchKeysMatchingMany(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).searchKeys(threshold,
                key -> matchesMany(key.identifier()) ? key.identifier() : null);
        final Integer actual = subject(sibling, size, hashBuckets).searchKeys(threshold,
                key -> matchesMany(key.identifier()) ? key.identifier() : null);
        assertSearchResult(expected, actual, size);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchKeysMatchingNothing(MapSibling sibling, long threshold, int size, int hashBuckets) {
        assertNull(reference(size, hashBuckets).searchKeys(threshold, key -> key.identifier() < 0 ? key : null));
        assertNull(subject(sibling, size, hashBuckets).searchKeys(threshold, key -> key.identifier() < 0 ? key : null));
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceKeys(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final CollidingBulkKey expected = reference(size, hashBuckets).reduceKeys(threshold,
                BulkOperationsDifferentialTest::larger);
        final CollidingBulkKey actual = subject(sibling, size, hashBuckets).reduceKeys(threshold,
                BulkOperationsDifferentialTest::larger);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceTransformedKeys(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).reduceKeys(threshold,
                key -> selected(key.identifier()) ? key.identifier() : null, Integer::sum);
        final Integer actual = subject(sibling, size, hashBuckets).reduceKeys(threshold,
                key -> selected(key.identifier()) ? key.identifier() : null, Integer::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceKeysToDouble(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final double expected = reference(size, hashBuckets).reduceKeysToDouble(threshold,
                key -> key.identifier() * 0.5, 0.0, Double::sum);
        final double actual = subject(sibling, size, hashBuckets).reduceKeysToDouble(threshold,
                key -> key.identifier() * 0.5, 0.0, Double::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceKeysToLong(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final long expected = reference(size, hashBuckets).reduceKeysToLong(threshold,
                key -> (long) key.identifier() * key.identifier(), 0L, Long::sum);
        final long actual = subject(sibling, size, hashBuckets).reduceKeysToLong(threshold,
                key -> (long) key.identifier() * key.identifier(), 0L, Long::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceKeysToInt(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final int expected = reference(size, hashBuckets).reduceKeysToInt(threshold,
                CollidingBulkKey::identifier, Integer.MIN_VALUE, Math::max);
        final int actual = subject(sibling, size, hashBuckets).reduceKeysToInt(threshold,
                CollidingBulkKey::identifier, Integer.MIN_VALUE, Math::max);
        assertEquals(expected, actual);
    }

    // ----- values ---------------------------------------------------------------------------------------------

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachValue(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Collection<Integer> expected = new ConcurrentLinkedQueue<>();
        final Collection<Integer> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEachValue(threshold, expected::add);
        subject(sibling, size, hashBuckets).forEachValue(threshold, actual::add);
        assertEquals(size, actual.size());
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachTransformedValue(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Collection<Integer> expected = new ConcurrentLinkedQueue<>();
        final Collection<Integer> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEachValue(threshold, value -> value % 2 == 0 ? value / 2 : null, expected::add);
        subject(sibling, size, hashBuckets).forEachValue(threshold, value -> value % 2 == 0 ? value / 2 : null,
                actual::add);
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchValuesMatchingMany(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).searchValues(threshold,
                value -> (value - 1) / 7 % 5 == 0 ? (value - 1) / 7 : null);
        final Integer actual = subject(sibling, size, hashBuckets).searchValues(threshold,
                value -> (value - 1) / 7 % 5 == 0 ? (value - 1) / 7 : null);
        assertSearchResult(expected, actual, size);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchValuesMatchingNothing(MapSibling sibling, long threshold, int size, int hashBuckets) {
        assertNull(reference(size, hashBuckets).searchValues(threshold, value -> value < 0 ? value : null));
        assertNull(subject(sibling, size, hashBuckets).searchValues(threshold, value -> value < 0 ? value : null));
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceValues(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).reduceValues(threshold, Math::max);
        final Integer actual = subject(sibling, size, hashBuckets).reduceValues(threshold, Math::max);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceTransformedValues(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).reduceValues(threshold,
                value -> value % 2 == 0 ? value / 2 : null, Integer::sum);
        final Integer actual = subject(sibling, size, hashBuckets).reduceValues(threshold,
                value -> value % 2 == 0 ? value / 2 : null, Integer::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceValuesToDouble(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final double expected = reference(size, hashBuckets).reduceValuesToDouble(threshold,
                value -> value * 0.5, 0.0, Double::sum);
        final double actual = subject(sibling, size, hashBuckets).reduceValuesToDouble(threshold,
                value -> value * 0.5, 0.0, Double::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceValuesToLong(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final long expected = reference(size, hashBuckets).reduceValuesToLong(threshold,
                value -> (long) value * value, 0L, Long::sum);
        final long actual = subject(sibling, size, hashBuckets).reduceValuesToLong(threshold,
                value -> (long) value * value, 0L, Long::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceValuesToInt(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final int expected = reference(size, hashBuckets).reduceValuesToInt(threshold,
                value -> value, Integer.MIN_VALUE, Math::max);
        final int actual = subject(sibling, size, hashBuckets).reduceValuesToInt(threshold,
                value -> value, Integer.MIN_VALUE, Math::max);
        assertEquals(expected, actual);
    }

    // ----- entries --------------------------------------------------------------------------------------------

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachEntry(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Collection<String> expected = new ConcurrentLinkedQueue<>();
        final Collection<String> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEachEntry(threshold, entry -> expected.add(describe(entry)));
        subject(sibling, size, hashBuckets).forEachEntry(threshold, entry -> actual.add(describe(entry)));
        assertEquals(size, actual.size());
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void forEachTransformedEntry(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Collection<String> expected = new ConcurrentLinkedQueue<>();
        final Collection<String> actual = new ConcurrentLinkedQueue<>();
        reference(size, hashBuckets).forEachEntry(threshold,
                entry -> selected(entry.getKey().identifier()) ? describe(entry) : null, expected::add);
        subject(sibling, size, hashBuckets).forEachEntry(threshold,
                entry -> selected(entry.getKey().identifier()) ? describe(entry) : null, actual::add);
        assertSameVisits(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchEntriesMatchingMany(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).searchEntries(threshold,
                entry -> matchesMany(entry.getKey().identifier()) ? entry.getKey().identifier() : null);
        final Integer actual = subject(sibling, size, hashBuckets).searchEntries(threshold,
                entry -> matchesMany(entry.getKey().identifier()) ? entry.getKey().identifier() : null);
        assertSearchResult(expected, actual, size);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void searchEntriesMatchingNothing(MapSibling sibling, long threshold, int size, int hashBuckets) {
        assertNull(reference(size, hashBuckets).searchEntries(threshold, entry -> entry.getValue() < 0 ? entry : null));
        assertNull(subject(sibling, size, hashBuckets).searchEntries(threshold,
                entry -> entry.getValue() < 0 ? entry : null));
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceEntries(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Map.Entry<CollidingBulkKey, Integer> expected = reference(size, hashBuckets).reduceEntries(threshold,
                BulkOperationsDifferentialTest::largerEntry);
        final Map.Entry<CollidingBulkKey, Integer> actual = subject(sibling, size, hashBuckets).reduceEntries(threshold,
                BulkOperationsDifferentialTest::largerEntry);
        assertEquals(describe(expected), describe(actual));
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceTransformedEntries(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final Integer expected = reference(size, hashBuckets).reduceEntries(threshold,
                entry -> selected(entry.getKey().identifier()) ? entry.getValue() : null, Integer::sum);
        final Integer actual = subject(sibling, size, hashBuckets).reduceEntries(threshold,
                entry -> selected(entry.getKey().identifier()) ? entry.getValue() : null, Integer::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceEntriesToDouble(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final double expected = reference(size, hashBuckets).reduceEntriesToDouble(threshold,
                entry -> entry.getKey().identifier() * 0.5 + entry.getValue(), 0.0, Double::sum);
        final double actual = subject(sibling, size, hashBuckets).reduceEntriesToDouble(threshold,
                entry -> entry.getKey().identifier() * 0.5 + entry.getValue(), 0.0, Double::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceEntriesToLong(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final long expected = reference(size, hashBuckets).reduceEntriesToLong(threshold,
                entry -> (long) entry.getKey().identifier() * entry.getValue(), 0L, Long::sum);
        final long actual = subject(sibling, size, hashBuckets).reduceEntriesToLong(threshold,
                entry -> (long) entry.getKey().identifier() * entry.getValue(), 0L, Long::sum);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void reduceEntriesToInt(MapSibling sibling, long threshold, int size, int hashBuckets) {
        final int expected = reference(size, hashBuckets).reduceEntriesToInt(threshold,
                entry -> entry.getKey().identifier() + entry.getValue(), Integer.MIN_VALUE, Math::max);
        final int actual = subject(sibling, size, hashBuckets).reduceEntriesToInt(threshold,
                entry -> entry.getKey().identifier() + entry.getValue(), Integer.MIN_VALUE, Math::max);
        assertEquals(expected, actual);
    }
}
