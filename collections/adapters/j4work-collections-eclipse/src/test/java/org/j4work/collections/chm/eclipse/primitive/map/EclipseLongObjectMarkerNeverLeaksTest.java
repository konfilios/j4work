// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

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
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import org.eclipse.collections.api.map.primitive.MutableLongObjectMap;
import org.eclipse.collections.api.tuple.primitive.LongObjectPair;
import org.eclipse.collections.impl.map.mutable.primitive.LongObjectHashMap;
import org.j4work.collections.chm.eclipse.ResultForms;
import org.j4work.collections.chm.eclipse.StoredNullGuard;
import org.j4work.collections.chm.eclipse.internal.StoredNull;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The stand-in for a stored null never leaves the adapter. The differential test checks every argument that a user
 * function receives and every element of every result at each of its steps; this test names the places one by one on a
 * map that holds nulls: each callback, iterator, view and result is walked and every element passed through
 * {@link StoredNullGuard}, and the bytes of a serialized map are searched for the name of the stand-in's class. The
 * guard is shown to fail on the stand-in itself, and the canonical form of a result that holds it is shown to fail.
 */
class EclipseLongObjectMarkerNeverLeaksTest {

    private static final int FIRST_KEY = 1;
    private static final int NULL_KEY = 2;
    private static final int THIRD_KEY = 3;
    private static final int SECOND_NULL_KEY = 4;
    private static final int ENTRIES = 4;

    private static EclipseLongObjectConcurrentHashMap<@Nullable String> mapWithNulls() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = new EclipseLongObjectConcurrentHashMap<>();
        map.put(FIRST_KEY, "a");
        map.put(NULL_KEY, null);
        map.put(THIRD_KEY, "b");
        map.put(SECOND_NULL_KEY, null);
        return map;
    }

    private static boolean seen(@Nullable String each) {
        StoredNullGuard.check(each);
        return true;
    }

    @Nullable
    private static String same(@Nullable String each) {
        return StoredNullGuard.check(each);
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
    void noCallbackOfTheMapSeesTheStandIn() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = mapWithNulls();
        final List<@Nullable String> collected = new ArrayList<>();
        map.forEachValue(each -> collected.add(same(each)));
        map.each(each -> collected.add(same(each)));
        map.forEachKeyValue((key, each) -> collected.add(same(each)));
        map.forEachWith((each, parameter) -> collected.add(same(each)), "parameter");
        map.forEachWithIndex((each, index) -> collected.add(same(each)));
        map.tap(each -> collected.add(same(each)));
        map.select((key, each) -> seen(each));
        map.reject((key, each) -> seen(each));
        map.select(each -> seen(each));
        map.reject(each -> seen(each));
        map.removeIf((key, each) -> !seen(each));
        map.anySatisfy(each -> !seen(each));
        map.allSatisfy(each -> seen(each));
        map.count(each -> seen(each));
        map.detect(each -> !seen(each));
        map.collect(each -> same(each));
        map.injectInto(Integer.valueOf(0), (total, each) -> total + (seen(each) ? 1 : 0));
        map.injectIntoKeyValue(0, (total, key, each) -> total + (seen(each) ? 1 : 0));
        assertEquals(ENTRIES * 6, collected.size());
        assertEquals(ENTRIES, map.size());
    }

    private static MutableLongObjectMap<@Nullable String> referenceWithNulls() {
        final MutableLongObjectMap<@Nullable String> map = new LongObjectHashMap<>();
        map.put(FIRST_KEY, "a");
        map.put(NULL_KEY, null);
        map.put(THIRD_KEY, "b");
        map.put(SECOND_NULL_KEY, null);
        return map;
    }

    /**
     * Makes the call on a fresh adapter and on a fresh Eclipse map that hold the same entries, with a null among them,
     * and requires the same result and equal maps afterwards.
     */
    private static void assertAgree(Function<MutableLongObjectMap<@Nullable String>, Object> call) {
        final MutableLongObjectMap<@Nullable String> adapter = mapWithNulls();
        final MutableLongObjectMap<@Nullable String> reference = referenceWithNulls();
        assertEquals(call.apply(reference), call.apply(adapter));
        assertEquals(reference, adapter);
        assertEquals(adapter, reference);
    }

    @Test
    void noFunctionOfAWritingMethodSeesTheStandInAndANullStaysStored() {
        assertAgree(map -> map.updateValue(NULL_KEY, () -> "fresh", each -> same(each)));
        assertAgree(map -> map.updateValueWith(
                SECOND_NULL_KEY, () -> "fresh", (each, parameter) -> same(each), "parameter"));
        assertAgree(map -> map.getIfAbsentPut(NULL_KEY, "other"));
        assertAgree(map -> map.getIfAbsentPut(NULL_KEY, () -> "other"));
        assertAgree(map -> map.getIfAbsentPutWithKey(NULL_KEY, key -> "other"));
        assertAgree(map -> map.getIfAbsentPutWith(NULL_KEY, parameter -> "other", "parameter"));
        assertAgree(map -> map.getIfAbsent(NULL_KEY, () -> "other"));
        assertAgree(map -> map.get(NULL_KEY));
        assertAgree(map -> map.remove(NULL_KEY));
        assertAgree(map -> map.removeKey(SECOND_NULL_KEY));
        assertAgree(map -> map.put(NULL_KEY, "now a value"));
        assertAgree(map -> map.put(FIRST_KEY, null));
        assertNull(mapWithNulls().get(NULL_KEY));
        assertEquals(true, mapWithNulls().containsKey(NULL_KEY));
    }

    @Test
    void noViewOrIteratorReturnsTheStandIn() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = mapWithNulls();
        final Iterator<@Nullable String> iterator = map.iterator();
        while (iterator.hasNext()) {
            same(iterator.next());
        }
        final Iterator<@Nullable String> valuesIterator = map.values().iterator();
        while (valuesIterator.hasNext()) {
            same(valuesIterator.next());
        }
        for (Object each : map.values().toArray()) {
            StoredNullGuard.check(each);
        }
        for (Object each : map.toArray()) {
            StoredNullGuard.check(each);
        }
        map.values().stream().forEach(each -> same(each));
        for (LongObjectPair<@Nullable String> pair : map.keyValuesView()) {
            same(pair.getTwo());
        }
        for (LongObjectPair<@Nullable String> pair : map.toImmutable().keyValuesView()) {
            same(pair.getTwo());
        }
        for (String each : map.toList()) {
            same(each);
        }
        for (String each : map.toBag()) {
            same(each);
        }
        for (String each : map.asLazy()) {
            same(each);
        }
        assertTrue(map.toString().contains("2=null"));
        assertTrue(map.toString().contains("4=null"));
    }

    @Test
    void theCanonicalFormOfEveryKindOfResultOfTheMapHoldsNoStandIn() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = mapWithNulls();
        for (Object result : List.of(map.values(), map.toList(), map.toBag(), map.toSet(), map.toImmutable(),
                map.keyValuesView(), map.select((key, each) -> true), map.reject((key, each) -> false),
                map.asUnmodifiable(), map.asSynchronized(), map.zipWithIndex(), map.chunk(2), map.toImmutableList(),
                map.collect(each -> each), map.partition(each -> true), map.groupBy(each -> "g"))) {
            ResultForms.canonical(result);
        }
    }

    @Test
    void theBytesOfASerializedMapNeverNameTheStandIn() throws IOException, ClassNotFoundException {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = mapWithNulls();
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(map);
        }
        StoredNullGuard.checkBytes(bytes.toByteArray());
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            final Object restored = in.readObject();
            assertEquals(map, restored);
            assertEquals(true, map.containsValue(null));
        }
    }
}
