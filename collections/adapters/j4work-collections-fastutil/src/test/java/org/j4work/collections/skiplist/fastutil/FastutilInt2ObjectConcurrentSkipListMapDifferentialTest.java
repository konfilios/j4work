// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unimi.dsi.fastutil.ints.AbstractInt2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectRBTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The adapter against fastutil's own {@code Int2ObjectRBTreeMap}: seeded random sequences of every method of the
 * sorted map interface and of its key set, entry set and values, the boxed methods among them, each call made on both
 * maps with the same arguments, null values among them, on the whole map, on views and on views of views, with the
 * default return value null and one that is neither null nor a stored value. A step passes when the results agree (an
 * exception by its class) and the whole maps and the two targets then hold the same entries in the same order.
 */
class FastutilInt2ObjectConcurrentSkipListMapDifferentialTest {

    private static final int SEEDS = 20;
    private static final int STEPS = 600;
    private static final int LOOSE_ONE_IN = 8;
    private static final int KINDS = 3;
    private static final int EXTRA_LENGTH = 3;
    private static final String OTHER_DEFAULT = "the default";
    private static final int FILLER_KEY = 5;
    private static final String FILLER_VALUE = "filler";
    private static final Object FOREIGN = new StringBuilder("foreign");
    @Nullable
    private static final Integer NULL_KEY = null;

    private final Map<String, BiFunction<Random, Int2ObjectSortedMap<@Nullable String>, @Nullable Object>>
            actions = new LinkedHashMap<>();

    FastutilInt2ObjectConcurrentSkipListMapDifferentialTest() {
        registerReads();
        registerWrites();
        registerComputes();
        registerBoxedMethods();
        registerBoxedComputes();
        registerSortedMethods();
        registerObjectMethods();
        registerKeySet();
        registerEntrySet();
        registerEntrySetWrites();
        registerValues();
    }

    // ---- arguments ----

    private static int key(Random random) {
        return IntSortedSetData.value(random);
    }

    @Nullable
    private static String value(Random random) {
        return Int2ObjectSortedMapData.value(random);
    }

    private static Integer boxedKey(Random random) {
        return Integer.valueOf(key(random));
    }

    @Nullable
    private static Integer nullableKey(Random random) {
        return random.nextInt(LOOSE_ONE_IN) == 0 ? NULL_KEY : boxedKey(random);
    }

    @Nullable
    private static Object looseKey(Random random) {
        final int dice = random.nextInt(LOOSE_ONE_IN);
        if (dice == 0) {
            return null;
        }
        return dice == 1 ? FOREIGN : boxedKey(random);
    }

    @Nullable
    private static Object looseValue(Random random) {
        return random.nextInt(LOOSE_ONE_IN) == 0 ? FOREIGN : value(random);
    }

    private static Int2ObjectMap.Entry<@Nullable String> entry(Random random) {
        return new AbstractInt2ObjectMap.BasicEntry<@Nullable String>(key(random), value(random));
    }

    /**
     * An entry that is mostly one of the map, so that a match is met often; sometimes one with a null or a foreign
     * part, and sometimes no entry at all.
     */
    private static Object looseEntry(Random random, Int2ObjectSortedMap<@Nullable String> map) {
        final int dice = random.nextInt(LOOSE_ONE_IN);
        if (dice == 0) {
            return FOREIGN;
        }
        if (dice == 1) {
            return new AbstractMap.SimpleEntry<@Nullable Object, @Nullable Object>(
                    looseKey(random), looseValue(random));
        }
        final int key = key(random);
        return new AbstractInt2ObjectMap.BasicEntry<@Nullable String>(
                key, dice == 2 ? value(random) : map.get(key));
    }

    // ---- the map ----

    private void registerReads() {
        actions.put("get", (random, map) -> map.get(key(random)));
        actions.put("getOrDefault", (random, map) -> map.getOrDefault(key(random), value(random)));
        actions.put("containsKey", (random, map) -> map.containsKey(key(random)));
        actions.put("containsValue", (random, map) -> map.containsValue(value(random)));
        actions.put("defaultReturnValue", (random, map) -> map.defaultReturnValue());
        actions.put("setDefaultReturnValue", (random, map) -> {
            map.defaultReturnValue(random.nextBoolean() ? OTHER_DEFAULT : null);
            return "set";
        });
        actions.put("size", (random, map) -> map.size());
        actions.put("isEmpty", (random, map) -> map.isEmpty());
    }

    private void registerWrites() {
        actions.put("put", (random, map) -> map.put(key(random), value(random)));
        actions.put("put again", (random, map) -> map.put(key(random), value(random)));
        actions.put("put once more", (random, map) -> map.put(key(random), value(random)));
        actions.put("putIfAbsent", (random, map) -> map.putIfAbsent(key(random), value(random)));
        actions.put("remove", (random, map) -> map.remove(key(random)));
        actions.put("removeEntry", (random, map) -> map.remove(key(random), value(random)));
        actions.put("replace", (random, map) -> map.replace(key(random), value(random)));
        actions.put("replaceExpected", (random, map) -> map.replace(key(random), value(random), value(random)));
        actions.put("putAllBoxed", (random, map) -> {
            final Map<Integer, @Nullable String> source = new HashMap<>();
            source.put(boxedKey(random), value(random));
            map.putAll(source);
            return "put";
        });
        actions.put("putAllTyped", (random, map) -> {
            map.putAll(Int2ObjectSortedMapData.someEntries(random));
            return "put";
        });
        actions.put("clear", (random, map) -> {
            map.clear();
            return "cleared";
        });
    }

    private void registerComputes() {
        actions.put("computeIfAbsentOperator", (random, map) -> {
            final String result = value(random);
            final IntFunction<@Nullable String> function = given -> result;
            return map.computeIfAbsent(key(random), function);
        });
        actions.put("computeIfAbsentFastutil", (random, map) -> {
            final Int2ObjectFunction<@Nullable String> function =
                    Int2ObjectSortedMapData.someEntries(random);
            return map.computeIfAbsent(key(random), function);
        });
        actions.put("computeIfPresent", (random, map) -> {
            final String ofNull = value(random);
            final String ofValue = value(random);
            final BiFunction<Integer, @Nullable String, @Nullable String> function =
                    (given, old) -> old == null ? ofNull : ofValue;
            return map.computeIfPresent(key(random), function);
        });
        actions.put("compute", (random, map) -> {
            final String ofNull = value(random);
            final boolean keeps = random.nextBoolean();
            final BiFunction<Integer, @Nullable String, @Nullable String> function =
                    (given, old) -> keeps && old != null ? old : ofNull;
            return map.compute(key(random), function);
        });
        actions.put("merge", (random, map) -> {
            final String result = value(random);
            final BiFunction<@Nullable String, @Nullable String, @Nullable String> function =
                    (old, given) -> old == null ? result : old + given;
            final BiFunction<@Nullable String, @Nullable String, @Nullable String> bounded =
                    random.nextBoolean() ? function : (old, given) -> result;
            return map.merge(key(random), value(random), bounded);
        });
        actions.put("replaceAll", (random, map) -> {
            final String result = value(random);
            final BiFunction<Integer, @Nullable String, @Nullable String> function =
                    (given, old) -> given % 2 == 0 ? result : old;
            map.replaceAll(function);
            return "replaced";
        });
    }

    private void registerBoxedMethods() {
        actions.put("boxedGet", (random, map) -> map.get(looseKey(random)));
        actions.put("boxedGetOrDefault", (random, map) -> map.getOrDefault(looseKey(random), value(random)));
        actions.put("boxedContainsKey", (random, map) -> map.containsKey(looseKey(random)));
        actions.put("boxedContainsValue", (random, map) -> map.containsValue(looseValue(random)));
        actions.put("boxedRemove", (random, map) -> map.remove(looseKey(random)));
        actions.put("boxedPut", (random, map) -> map.put(nullableKey(random), value(random)));
        actions.put("boxedPutIfAbsent", (random, map) -> map.putIfAbsent(nullableKey(random), value(random)));
        actions.put("boxedRemoveEntry", (random, map) -> map.remove(looseKey(random), looseValue(random)));
        actions.put("boxedReplace", (random, map) -> map.replace(nullableKey(random), value(random)));
        actions.put("boxedReplaceExpected", (random, map) -> map.replace(
                nullableKey(random), value(random), value(random)));
    }

    private void registerBoxedComputes() {
        actions.put("boxedComputeIfAbsent", (random, map) -> {
            final String result = value(random);
            final Function<Integer, @Nullable String> function = given -> result;
            return map.computeIfAbsent(nullableKey(random), function);
        });
        actions.put("boxedComputeIfPresent", (random, map) -> {
            final String result = value(random);
            final BiFunction<Integer, @Nullable String, @Nullable String> function = (given, old) -> result;
            return map.computeIfPresent(nullableKey(random), function);
        });
        actions.put("boxedCompute", (random, map) -> {
            final String result = value(random);
            final BiFunction<Integer, @Nullable String, @Nullable String> function = (given, old) -> result;
            return map.compute(nullableKey(random), function);
        });
        actions.put("boxedMerge", (random, map) -> {
            final String result = value(random);
            final BiFunction<@Nullable String, @Nullable String, @Nullable String> function = (old, given) -> result;
            return map.merge(nullableKey(random), value(random), function);
        });
    }

    private void registerSortedMethods() {
        actions.put("comparator", (random, map) -> String.valueOf(map.comparator()));
        actions.put("firstIntKey", (random, map) -> map.firstIntKey());
        actions.put("lastIntKey", (random, map) -> map.lastIntKey());
        actions.put("firstKey", (random, map) -> map.firstKey());
        actions.put("lastKey", (random, map) -> map.lastKey());
        actions.put("subMap", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                describe(map.subMap(key(random), key(random))));
        actions.put("headMap", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                describe(map.headMap(key(random))));
        actions.put("tailMap", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                describe(map.tailMap(key(random))));
        actions.put("boxedSubMap", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                describe(map.subMap(boxedKey(random), boxedKey(random))));
        actions.put("boxedHeadMap", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                describe(map.headMap(boxedKey(random))));
        actions.put("boxedTailMap", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                describe(map.tailMap(boxedKey(random))));
        actions.put("headOfSubMap", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                describe(map.subMap(key(random), key(random)).headMap(key(random))));
        actions.put("subMapOfTailMap", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                describe(map.tailMap(key(random)).subMap(key(random), key(random))));
    }

    private static List<Object> describe(Int2ObjectSortedMap<@Nullable String> view) {
        return List.of(Int2ObjectSortedMapData.contents(view), view.size(), view.isEmpty(), view.hashCode(),
                view.toString(), Int2ObjectSortedMapData.text(view.defaultReturnValue()),
                IntSortedSetData.attempt(() -> view.firstIntKey()),
                IntSortedSetData.attempt(() -> view.lastIntKey()));
    }

    private void registerObjectMethods() {
        actions.put("hashCode", (random, map) -> map.hashCode());
        actions.put("toString", (random, map) -> map.toString());
        actions.put("equalsBoxedMap", (random, map) -> {
            final Map<Integer, @Nullable String> other = new HashMap<>(map);
            vary(random, other);
            return List.of(map.equals(other), other.equals(map));
        });
        actions.put("equalsTypedMap", (random, map) -> {
            final Map<Integer, @Nullable String> other = new Int2ObjectRBTreeMap<@Nullable String>(map);
            vary(random, other);
            return List.of(map.equals(other), other.equals(map));
        });
        actions.put("equalsForeign", (random, map) -> map.equals(FOREIGN));
    }

    private static void vary(Random random, Map<Integer, @Nullable String> other) {
        final int dice = random.nextInt(KINDS);
        if (dice == 1) {
            other.remove(boxedKey(random));
        } else if (dice == 2) {
            other.put(boxedKey(random), value(random));
        }
    }

    // ---- the key set ----

    private void registerKeySet() {
        actions.put("keys", (random, map) -> describe(map.keySet()));
        actions.put("keysContains", (random, map) -> map.keySet().contains(key(random)));
        actions.put("keysBoxedContains", (random, map) -> map.keySet().contains(looseKey(random)));
        actions.put("keysRemove", (random, map) -> map.keySet().remove(key(random)));
        actions.put("keysAdd", (random, map) -> map.keySet().add(key(random)));
        actions.put("keysComparator", (random, map) -> String.valueOf(map.keySet().comparator()));
        actions.put("keysSubSet", (random, map) -> describe(map.keySet().subSet(key(random), key(random))));
        actions.put("keysHeadSet", (random, map) -> describe(map.keySet().headSet(key(random))));
        actions.put("keysTailSet", (random, map) -> describe(map.keySet().tailSet(key(random))));
        actions.put("keysEquals", (random, map) -> map.keySet().equals(new HashSet<>(map.keySet())));
        actions.put("keysRemoveIf", (random, map) -> {
            final int divisor = 2 + random.nextInt(KINDS);
            final IntPredicate filter = given -> given % divisor == 0;
            return map.keySet().removeIf(filter);
        });
        actions.put("keysIteratorFrom", (random, map) -> {
            final IntBidirectionalIterator iterator = map.keySet().iterator(key(random));
            return Int2ObjectSortedMapData.drainBothWays(iterator);
        });
        actions.put("keysToArray", (random, map) -> {
            final int[] target = new int[random.nextInt(KINDS) == 0 ? 0 : map.size() + EXTRA_LENGTH];
            final int[] result = map.keySet().toArray(target);
            return Arrays.toString(result) + (result == target) + Arrays.toString(map.keySet().toIntArray());
        });
        actions.put("keysClear", (random, map) -> {
            map.keySet().clear();
            return "cleared";
        });
    }

    private static List<Object> describe(IntSortedSet keys) {
        return List.of(Int2ObjectSortedMapData.drainBothWays(keys.iterator()), keys.size(), keys.isEmpty(),
                keys.hashCode(), keys.toString(), keys.intStream().boxed().toList(),
                IntSortedSetData.attempt(() -> keys.firstInt()),
                IntSortedSetData.attempt(() -> keys.lastInt()));
    }

    // ---- the entry set ----

    private void registerEntrySet() {
        actions.put("entries", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                describe(map.int2ObjectEntrySet()));
        actions.put("entriesContains", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                map.int2ObjectEntrySet().contains(looseEntry(random, map)));
        actions.put("entriesSubSet", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                describe(map.int2ObjectEntrySet().subSet(entry(random), entry(random))));
        actions.put("entriesHeadSet", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                describe(map.int2ObjectEntrySet().headSet(entry(random))));
        actions.put("entriesTailSet", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                describe(map.int2ObjectEntrySet().tailSet(entry(random))));
        actions.put("entriesComparator", (random, map) -> Integer.signum(
                map.int2ObjectEntrySet().comparator().compare(entry(random), entry(random))));
        actions.put("entriesEquals", (random, map) ->
                map.int2ObjectEntrySet().equals(new HashMap<>(map).entrySet()));
        actions.put("entriesIteratorFrom", (random, map) -> Int2ObjectSortedMapData.drainBothWays(
                map.int2ObjectEntrySet().iterator(entry(random))));
        actions.put("entriesFastIterator", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                Int2ObjectSortedMapData.drainBothWays(Int2ObjectSortedMapData.fastOrPlain(map)));
        actions.put("entriesFastIteratorFrom", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                Int2ObjectSortedMapData.drainBothWays(Int2ObjectSortedMapData.fastOrPlain(map, entry(random))));
        actions.put("entriesFastForEach", (random, map) -> {
            final List<String> seen = new ArrayList<>();
            final Consumer<Int2ObjectMap.Entry<@Nullable String>> consumer =
                    each -> seen.add(Int2ObjectSortedMapData.text(each));
            if (map.int2ObjectEntrySet()
                    instanceof Int2ObjectSortedMap.FastSortedEntrySet<@Nullable String> fast) {
                fast.fastForEach(consumer);
            } else {
                map.int2ObjectEntrySet().forEach(consumer);
            }
            return seen;
        });
    }

    private void registerEntrySetWrites() {
        actions.put("entriesRemove", (Random random, Int2ObjectSortedMap<@Nullable String> map) ->
                map.int2ObjectEntrySet().remove(looseEntry(random, map)));
        actions.put("entriesAdd", (random, map) -> map.int2ObjectEntrySet().add(entry(random)));
        actions.put("entriesSetValue", (Random random, Int2ObjectSortedMap<@Nullable String> map) -> {
            final ObjectBidirectionalIterator<Int2ObjectMap.Entry<@Nullable String>> iterator =
                    map.int2ObjectEntrySet().iterator(entry(random));
            if (!iterator.hasNext()) {
                return "nothing to set";
            }
            final Int2ObjectMap.Entry<@Nullable String> next = iterator.next();
            final String previous = next.setValue(value(random));
            return List.of(Int2ObjectSortedMapData.text(previous), Int2ObjectSortedMapData.text(next),
                    next.hashCode(), next.toString());
        });
        actions.put("entriesSetValueOfAnEnd", (Random random, Int2ObjectSortedMap<@Nullable String> map) -> {
            final ObjectSortedSet<Int2ObjectMap.Entry<@Nullable String>> entries = map.int2ObjectEntrySet();
            if (entries.isEmpty()) {
                return "nothing to set";
            }
            return (random.nextBoolean() ? entries.first() : entries.last()).setValue(value(random));
        });
        actions.put("entriesClear", (random, map) -> {
            map.int2ObjectEntrySet().clear();
            return "cleared";
        });
    }

    /**
     * Everything an entry set shows. The ends are read only when there is an entry: fastutil's tree map returns null
     * for the ends of an empty entry set, where the adapter throws.
     */
    private static List<Object> describe(ObjectSortedSet<Int2ObjectMap.Entry<@Nullable String>> entries) {
        final List<Object> shown = new ArrayList<>(List.of(
                Int2ObjectSortedMapData.drainBothWays(entries.iterator()), entries.size(), entries.isEmpty(),
                entries.hashCode(), entries.toString(),
                entries.stream().map(Int2ObjectSortedMapData::text).toList(),
                Arrays.stream(entries.toArray()).map(Int2ObjectSortedMapData::text).toList()));
        if (!entries.isEmpty()) {
            shown.add(Int2ObjectSortedMapData.text(entries.first()));
            shown.add(Int2ObjectSortedMapData.text(entries.last()));
        }
        return shown;
    }

    // ---- the values ----

    private void registerValues() {
        actions.put("values", (random, map) -> List.of(
                Int2ObjectSortedMapData.drain(map.values().iterator()), map.values().size(),
                map.values().isEmpty(), map.values().toString(), Arrays.toString(map.values().toArray()),
                Arrays.toString(map.values().toArray(new String[0])),
                map.values().stream().map(Int2ObjectSortedMapData::text).toList()));
        actions.put("valuesContains", (random, map) -> map.values().contains(looseValue(random)));
        actions.put("valuesRemove", (random, map) -> map.values().remove(value(random)));
        actions.put("valuesAdd", (random, map) -> map.values().add(value(random)));
        actions.put("valuesRemoveIf", (random, map) -> {
            final String wanted = value(random);
            return map.values().removeIf(each -> wanted == null ? each == null : wanted.equals(each));
        });
        actions.put("valuesClear", (random, map) -> {
            map.values().clear();
            return "cleared";
        });
    }

    // ---- the comparison ----

    private void compare(String scope) {
        for (int seed = 0; seed < SEEDS; seed++) {
            compare(scope, seed);
        }
    }

    private void compare(String scope, int seed) {
        final Random master = new Random(seed);
        final Int2ObjectRBTreeMap<@Nullable String> reference = Int2ObjectSortedMapData.someEntries(master);
        final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> adapter =
                new FastutilInt2ObjectConcurrentSkipListMap<>(reference);
        if (seed % 2 == 0) {
            reference.defaultReturnValue(OTHER_DEFAULT);
            adapter.defaultReturnValue(OTHER_DEFAULT);
        }
        final Int2ObjectSortedMap<@Nullable String> target =
                Int2ObjectSortedMapData.scope(scope).apply(adapter);
        final Int2ObjectSortedMap<@Nullable String> expected =
                Int2ObjectSortedMapData.scope(scope).apply(reference);
        final List<String> names = new ArrayList<>(actions.keySet());
        for (int step = 0; step < STEPS; step++) {
            if (expected != reference && reference.isEmpty()) {
                // fastutil's put through a view of a wholly empty tree returns the default of the map, not of the view
                reference.put(FILLER_KEY, FILLER_VALUE);
                adapter.put(FILLER_KEY, FILLER_VALUE);
            }
            final String name = names.get(master.nextInt(names.size()));
            final long stepSeed = master.nextLong();
            final String message = scope + ", seed " + seed + ", step " + step + ", " + name;
            assertEquals(apply(name, stepSeed, expected), apply(name, stepSeed, target), message);
            assertEquals(Int2ObjectSortedMapData.contents(reference),
                    Int2ObjectSortedMapData.contents(adapter), message);
            assertEquals(Int2ObjectSortedMapData.contents(expected),
                    Int2ObjectSortedMapData.contents(target), message);
        }
    }

    @Nullable
    private Object apply(String name, long stepSeed, Int2ObjectSortedMap<@Nullable String> map) {
        final BiFunction<Random, Int2ObjectSortedMap<@Nullable String>, @Nullable Object> action =
                actions.get(name);
        if (action == null) {
            throw new IllegalArgumentException("name must be that of an action, but was " + name);
        }
        try {
            return action.apply(new Random(stepSeed), map);
        } catch (RuntimeException thrown) {
            return thrown.getClass();
        }
    }

    @Test
    void theWholeMapAgrees() {
        compare("whole map");
    }

    @Test
    void aSubMapAgrees() {
        compare("sub map");
    }

    @Test
    void aHeadMapAgrees() {
        compare("head map");
    }

    @Test
    void aTailMapAgrees() {
        compare("tail map");
    }

    @Test
    void aViewOfAViewAgrees() {
        compare("view of a view");
        compare("view of a tail view");
    }

    @Test
    void theViewsAtTheEndsOfTheTypeAgree() {
        compare("tail from the largest");
        compare("head below the smallest");
    }

    @Test
    void anEmptyViewAgrees() {
        compare("empty sub map");
    }
}
