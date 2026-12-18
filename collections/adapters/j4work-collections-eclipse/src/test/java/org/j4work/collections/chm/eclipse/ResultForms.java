package org.j4work.collections.chm.eclipse;

import org.eclipse.collections.api.DoubleIterable;
import org.eclipse.collections.api.LazyDoubleIterable;
import org.eclipse.collections.api.LazyLongIterable;
import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.bag.primitive.ImmutableDoubleBag;
import org.eclipse.collections.api.bag.primitive.ImmutableLongBag;
import org.eclipse.collections.api.bag.primitive.MutableDoubleBag;
import org.eclipse.collections.api.bag.primitive.MutableLongBag;
import org.eclipse.collections.api.collection.primitive.MutableDoubleCollection;
import org.eclipse.collections.api.collection.primitive.MutableLongCollection;
import org.eclipse.collections.api.list.primitive.ImmutableDoubleList;
import org.eclipse.collections.api.list.primitive.ImmutableLongList;
import org.eclipse.collections.api.list.primitive.MutableDoubleList;
import org.eclipse.collections.api.list.primitive.MutableLongList;
import org.eclipse.collections.api.map.primitive.ImmutableIntDoubleMap;
import org.eclipse.collections.api.map.primitive.ImmutableIntLongMap;
import org.eclipse.collections.api.map.primitive.ImmutableLongDoubleMap;
import org.eclipse.collections.api.map.primitive.ImmutableLongIntMap;
import org.eclipse.collections.api.map.primitive.ImmutableLongLongMap;
import org.eclipse.collections.api.map.primitive.IntDoubleMap;
import org.eclipse.collections.api.map.primitive.IntLongMap;
import org.eclipse.collections.api.map.primitive.LongDoubleMap;
import org.eclipse.collections.api.map.primitive.LongIntMap;
import org.eclipse.collections.api.map.primitive.LongLongMap;
import org.eclipse.collections.api.map.primitive.MutableIntDoubleMap;
import org.eclipse.collections.api.map.primitive.MutableIntLongMap;
import org.eclipse.collections.api.map.primitive.MutableLongDoubleMap;
import org.eclipse.collections.api.map.primitive.MutableLongIntMap;
import org.eclipse.collections.api.map.primitive.MutableLongLongMap;
import org.eclipse.collections.api.set.primitive.ImmutableDoubleSet;
import org.eclipse.collections.api.set.primitive.ImmutableLongSet;
import org.eclipse.collections.api.set.primitive.MutableDoubleSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.api.tuple.primitive.IntDoublePair;
import org.eclipse.collections.api.tuple.primitive.IntLongPair;
import org.eclipse.collections.api.tuple.primitive.LongDoublePair;
import org.eclipse.collections.api.tuple.primitive.LongIntPair;
import org.eclipse.collections.api.tuple.primitive.LongLongPair;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.eclipse.collections.api.IntIterable;
import org.eclipse.collections.api.LazyIntIterable;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.PrimitiveIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.bag.ImmutableBag;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.bag.primitive.ImmutableIntBag;
import org.eclipse.collections.api.bag.primitive.MutableIntBag;
import org.eclipse.collections.api.bag.sorted.ImmutableSortedBag;
import org.eclipse.collections.api.bag.sorted.MutableSortedBag;
import org.eclipse.collections.api.bimap.ImmutableBiMap;
import org.eclipse.collections.api.bimap.MutableBiMap;
import org.eclipse.collections.api.collection.ImmutableCollection;
import org.eclipse.collections.api.collection.MutableCollection;
import org.eclipse.collections.api.collection.primitive.MutableIntCollection;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.list.primitive.ImmutableIntList;
import org.eclipse.collections.api.list.primitive.MutableIntList;
import org.eclipse.collections.api.map.ImmutableMap;
import org.eclipse.collections.api.map.MapIterable;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.api.map.primitive.ImmutableIntIntMap;
import org.eclipse.collections.api.map.primitive.IntIntMap;
import org.eclipse.collections.api.map.primitive.MutableIntIntMap;
import org.eclipse.collections.api.map.sorted.ImmutableSortedMap;
import org.eclipse.collections.api.map.sorted.MutableSortedMap;
import org.eclipse.collections.api.multimap.Multimap;
import org.eclipse.collections.api.multimap.bag.ImmutableBagMultimap;
import org.eclipse.collections.api.multimap.bag.MutableBagMultimap;
import org.eclipse.collections.api.multimap.list.ImmutableListMultimap;
import org.eclipse.collections.api.multimap.list.MutableListMultimap;
import org.eclipse.collections.api.multimap.set.ImmutableSetMultimap;
import org.eclipse.collections.api.multimap.set.MutableSetMultimap;
import org.eclipse.collections.api.partition.PartitionIterable;
import org.eclipse.collections.api.set.ImmutableSet;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.SetIterable;
import org.eclipse.collections.api.set.primitive.ImmutableIntSet;
import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.eclipse.collections.api.set.sorted.ImmutableSortedSet;
import org.eclipse.collections.api.set.sorted.MutableSortedSet;
import org.eclipse.collections.api.tuple.Pair;
import org.eclipse.collections.api.map.primitive.ImmutableObjectIntMap;
import org.eclipse.collections.api.map.primitive.ImmutableObjectLongMap;
import org.eclipse.collections.api.map.primitive.ImmutableIntObjectMap;
import org.eclipse.collections.api.map.primitive.ImmutableLongObjectMap;
import org.eclipse.collections.api.map.primitive.IntObjectMap;
import org.eclipse.collections.api.map.primitive.LongObjectMap;
import org.eclipse.collections.api.map.primitive.MutableIntObjectMap;
import org.eclipse.collections.api.map.primitive.MutableLongObjectMap;
import org.eclipse.collections.api.map.primitive.MutableObjectIntMap;
import org.eclipse.collections.api.map.primitive.MutableObjectLongMap;
import org.eclipse.collections.api.map.primitive.ObjectIntMap;
import org.eclipse.collections.api.map.primitive.ObjectLongMap;
import org.eclipse.collections.api.tuple.primitive.IntIntPair;
import org.eclipse.collections.api.tuple.primitive.IntObjectPair;
import org.eclipse.collections.api.tuple.primitive.LongObjectPair;
import org.eclipse.collections.api.tuple.primitive.ObjectIntPair;
import org.eclipse.collections.api.tuple.primitive.ObjectLongPair;

/**
 * The canonical text of the result of a call, which the differential tests of both adapters compare between the
 * adapter and Eclipse's own map: the kind of the result (the first Eclipse interface of a fixed list that it
 * implements; for a primitive collection of another type its list, set, bag or stack interface) followed by its
 * contents. Compared in order: the contents of a result wrapped in {@link OrderedResult} (a sorted collection or
 * array) and the sizes and kinds of the chunks of {@code chunk}. Compared as sorted multisets: every other collection,
 * list, array and bag, because two hash maps iterate in different orders, so that a list or a chunk filled from them
 * holds the same elements in another order; the subsets of a power set likewise, as a sorted multiset of the forms
 * of the subsets. A result of a type that has no form here fails the test with the name of the type; it is never
 * reduced to its {@code toString()} or to a size.
 */
public final class ResultForms {

    private static final List<Class<?>> KINDS = List.of(MutableMap.class, ImmutableMap.class,
            MutableSortedMap.class, ImmutableSortedMap.class, MutableBiMap.class, ImmutableBiMap.class,
            MutableListMultimap.class, ImmutableListMultimap.class, MutableSetMultimap.class,
            ImmutableSetMultimap.class, MutableBagMultimap.class, ImmutableBagMultimap.class, Multimap.class,
            MutableIntObjectMap.class, ImmutableIntObjectMap.class, IntObjectMap.class,
            MutableLongObjectMap.class, ImmutableLongObjectMap.class, LongObjectMap.class,
            MutableObjectIntMap.class, ImmutableObjectIntMap.class, ObjectIntMap.class,
            MutableObjectLongMap.class, ImmutableObjectLongMap.class, ObjectLongMap.class,
            MutableIntIntMap.class, ImmutableIntIntMap.class, IntIntMap.class,
            MutableIntLongMap.class, ImmutableIntLongMap.class, IntLongMap.class,
            MutableIntDoubleMap.class, ImmutableIntDoubleMap.class, IntDoubleMap.class,
            MutableLongIntMap.class, ImmutableLongIntMap.class, LongIntMap.class,
            MutableLongLongMap.class, ImmutableLongLongMap.class, LongLongMap.class,
            MutableLongDoubleMap.class, ImmutableLongDoubleMap.class, LongDoubleMap.class,
            MutableIntList.class, ImmutableIntList.class, MutableIntSet.class, ImmutableIntSet.class,
            MutableIntBag.class, ImmutableIntBag.class, MutableIntCollection.class, LazyIntIterable.class,
            IntIterable.class,
            MutableLongList.class, ImmutableLongList.class, MutableLongSet.class, ImmutableLongSet.class,
            MutableLongBag.class, ImmutableLongBag.class, MutableLongCollection.class, LazyLongIterable.class,
            LongIterable.class,
            MutableDoubleList.class, ImmutableDoubleList.class, MutableDoubleSet.class, ImmutableDoubleSet.class,
            MutableDoubleBag.class, ImmutableDoubleBag.class, MutableDoubleCollection.class, LazyDoubleIterable.class,
            DoubleIterable.class,
            IntIterable.class, MutableList.class, ImmutableList.class, MutableSortedSet.class, ImmutableSortedSet.class,
            MutableSortedBag.class, ImmutableSortedBag.class, MutableSet.class, ImmutableSet.class,
            MutableBag.class, ImmutableBag.class, MutableCollection.class, ImmutableCollection.class,
            LazyIterable.class, RichIterable.class);
    private static final List<Class<?>> PRIMITIVE_MAPS = List.of(IntIntMap.class, IntLongMap.class, IntDoubleMap.class,
            LongIntMap.class, LongLongMap.class, LongDoubleMap.class, IntObjectMap.class, LongObjectMap.class,
            ObjectIntMap.class, ObjectLongMap.class);
    private static final List<Class<?>> PRIMITIVE_PAIRS = List.of(IntIntPair.class, IntLongPair.class,
            IntDoublePair.class, LongIntPair.class, LongLongPair.class, LongDoublePair.class, IntObjectPair.class,
            LongObjectPair.class, ObjectIntPair.class, ObjectLongPair.class);
    private static final Pattern PRIMITIVE_KIND =
            Pattern.compile("(Mutable|Immutable)(Boolean|Byte|Char|Short|Int|Float|Long|Double)(List|Set|Bag|Stack)");

    private ResultForms() {
    }

    /**
     * The canonical text of the result: {@code void} for a call that returns nothing.
     */
    public static String canonical(Object result) {
        if (result instanceof OrderedResult ordered) {
            return "ordered " + form(ordered.value(), true);
        }
        if (result instanceof ZippedWithIndex zipped) {
            return zippedWithIndexForm(zipped.value());
        }
        return form(result, false);
    }

    /**
     * The kind of the pairs' collection, the sorted elements and the sorted indexes. The pairing itself depends on the
     * iteration order of the map and is not compared.
     */
    private static String zippedWithIndexForm(Object zipped) {
        final List<String> elements = new ArrayList<>();
        final List<Integer> indexes = new ArrayList<>();
        for (Object each : (Iterable<?>) zipped) {
            final Pair<?, ?> pair = (Pair<?, ?>) each;
            elements.add(form(pair.getOne(), false));
            indexes.add((Integer) pair.getTwo());
        }
        Collections.sort(indexes);
        return kind(zipped) + " zipped with index, elements " + inOrderOrSorted(elements, false) + ", indexes "
                + indexes;
    }

    private static String form(Object result, boolean ordered) {
        if (result == null) {
            return "null";
        }
        final String kind = kind(result);
        return kind.isEmpty() ? describe(result, ordered) : kind + " " + describe(result, ordered);
    }

    private static String kind(Object result) {
        for (Class<?> type : KINDS) {
            if (type.isInstance(result)) {
                return type.getSimpleName();
            }
        }
        if (result instanceof PrimitiveIterable) {
            return primitiveKind(result.getClass());
        }
        return "";
    }

    private static String primitiveKind(Class<?> type) {
        final Set<String> found = new TreeSet<>();
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Class<?> implemented : current.getInterfaces()) {
                if (PRIMITIVE_KIND.matcher(implemented.getSimpleName()).matches()) {
                    found.add(implemented.getSimpleName());
                }
            }
        }
        return found.isEmpty() ? "PrimitiveIterable" : String.join("/", found);
    }

    private static String describe(Object result, boolean ordered) {
        final Optional<String> primitiveMap = primitiveMapForm(result);
        if (primitiveMap.isPresent()) {
            return primitiveMap.get();
        }
        if (result instanceof PrimitiveIterable primitives) {
            return inOrderOrSorted(primitiveTokens(primitives), ordered);
        }
        final Optional<String> objectForm = objectForm(result);
        if (objectForm.isPresent()) {
            return objectForm.get();
        }
        for (Class<?> pairType : PRIMITIVE_PAIRS) {
            if (pairType.isInstance(result)) {
                return pairType.getSimpleName() + " " + pairPart(invoke(pairType, "getOne", result)) + ":"
                        + pairPart(invoke(pairType, "getTwo", result));
            }
        }
        if (result instanceof IntSummaryStatistics statistics) {
            return "statistics count " + statistics.getCount() + " sum " + statistics.getSum() + " min "
                    + statistics.getMin() + " max " + statistics.getMax();
        }
        if (result.getClass().getSimpleName().endsWith("SummaryStatistics")) {
            return statisticsForm(result);
        }
        if (result instanceof RichIterable<?> rich) {
            return richForm(rich, ordered);
        }
        if (result instanceof Collection<?> collection) {
            final List<String> elements = new ArrayList<>();
            collection.forEach(each -> elements.add(form(each, false)));
            return (result instanceof List<?> ? "List " : "Collection ") + inOrderOrSorted(elements, ordered);
        }
        if (result.getClass().isArray()) {
            final List<String> elements = new ArrayList<>();
            final boolean primitiveElements = result.getClass().getComponentType().isPrimitive();
            for (int index = 0; index < Array.getLength(result); index++) {
                final Object element = Array.get(result, index);
                elements.add(primitiveElements ? String.valueOf(element) : form(element, false));
            }
            return "array of " + result.getClass().getComponentType().getSimpleName() + " "
                    + inOrderOrSorted(elements, ordered);
        }
        if (result instanceof Number || result instanceof Boolean || result instanceof Character
                || result instanceof String) {
            return result.getClass().getSimpleName() + " " + result;
        }
        throw new AssertionError("no canonical form for " + result.getClass().getName());
    }

    /**
     * The form of a map of any key and value type of the adapters: its entries as sorted {@code key=value} texts, read
     * through {@code keyValuesView()} and the {@code getOne}/{@code getTwo} of the pairs. Empty if the result is no
     * primitive map.
     */
    private static Optional<String> primitiveMapForm(Object result) {
        for (Class<?> mapType : PRIMITIVE_MAPS) {
            if (mapType.isInstance(result)) {
                final List<String> entries = new ArrayList<>();
                for (Object pair : (Iterable<?>) invoke(mapType, "keyValuesView", result)) {
                    entries.add(pairEntry(pair));
                }
                return Optional.of("map " + entries.stream().sorted().toList());
            }
        }
        return Optional.empty();
    }

    private static String pairEntry(Object pair) {
        for (Class<?> pairType : PRIMITIVE_PAIRS) {
            if (pairType.isInstance(pair)) {
                return pairPart(invoke(pairType, "getOne", pair)) + "=" + pairPart(invoke(pairType, "getTwo", pair));
            }
        }
        throw new AssertionError("no primitive pair form for " + pair.getClass().getName());
    }

    /**
     * One side of a pair of a primitive and an object: a primitive as its text, an object (a value of an object-valued
     * map, which may be null) through {@link #form}, so that an object that has no canonical form, such as an internal
     * stand-in for null, fails the test instead of being read as text.
     */
    private static String pairPart(Object part) {
        return part instanceof Number ? String.valueOf(part) : form(part, false);
    }

    private static Object invoke(Class<?> type, String name, Object target) {
        try {
            return type.getMethod(name).invoke(target);
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError("no " + name + " on " + type.getName(), failure);
        }
    }

    /**
     * The form of a result that only the object collections return: an optional, a map of the JDK or of Eclipse, a
     * multimap, a partition, a pair, an entry, a stream or a spliterator. Empty if the result is none of them. A map
     * and a multimap are compared as sorted entries, a stream and a spliterator as sorted elements.
     */
    private static Optional<String> objectForm(Object result) {
        if (result instanceof Optional<?> optional) {
            return Optional.of("Optional " + (optional.isPresent() ? form(optional.get(), false) : "empty"));
        }
        if (result instanceof Map<?, ?> map) {
            return Optional.of("map " + sorted(map.entrySet().stream()
                    .map(entry -> form(entry.getKey(), false) + "=" + form(entry.getValue(), false))));
        }
        if (result instanceof MapIterable<?, ?> map) {
            final List<String> entries = new ArrayList<>();
            map.forEachKeyValue((key, value) -> entries.add(form(key, false) + "=" + form(value, false)));
            return Optional.of("map " + sorted(entries.stream()));
        }
        if (result instanceof Multimap<?, ?> multimap) {
            final List<String> entries = new ArrayList<>();
            multimap.forEachKeyValue((key, value) -> entries.add(form(key, false) + "=" + form(value, false)));
            return Optional.of("multimap " + sorted(entries.stream()));
        }
        if (result instanceof PartitionIterable<?> partition) {
            return Optional.of("partition " + form(partition.getSelected(), false) + " / "
                    + form(partition.getRejected(), false));
        }
        if (result instanceof Pair<?, ?> pair) {
            return Optional.of("pair " + form(pair.getOne(), false) + ":" + form(pair.getTwo(), false));
        }
        if (result instanceof Map.Entry<?, ?> entry) {
            return Optional.of("entry " + form(entry.getKey(), false) + "=" + form(entry.getValue(), false));
        }
        if (result instanceof Stream<?> stream) {
            return Optional.of("stream " + sorted(stream.map(each -> form(each, false))));
        }
        if (result instanceof Spliterator<?> spliterator) {
            final List<String> items = new ArrayList<>();
            spliterator.forEachRemaining(each -> items.add(form(each, false)));
            return Optional.of("spliterator " + sorted(items.stream()));
        }
        return Optional.empty();
    }

    private static String sorted(Stream<String> strings) {
        return strings.sorted().toList().toString();
    }

    private static List<String> primitiveTokens(PrimitiveIterable primitives) {
        if (primitives.isEmpty()) {
            return List.of();
        }
        return Arrays.asList(primitives.makeString(",").split(","));
    }

    private static String inOrderOrSorted(List<String> elements, boolean ordered) {
        return ordered ? elements.toString() : elements.stream().sorted().toList().toString();
    }

    private static String richForm(RichIterable<?> rich, boolean ordered) {
        final List<Object> elements = new ArrayList<>();
        for (Object each : rich) {
            elements.add(each);
        }
        final boolean chunks = !elements.isEmpty() && elements.stream().allMatch(ResultForms::isChunk);
        if (chunks && rich instanceof SetIterable<?>) {
            return setOfCollectionsForm(elements);
        }
        if (chunks) {
            return chunksForm(elements);
        }
        final List<String> described = new ArrayList<>();
        for (Object each : elements) {
            described.add(form(each, false));
        }
        return inOrderOrSorted(described, ordered);
    }

    /**
     * The form of a set whose elements are collections (the power set): the sorted multiset of the forms of its
     * elements, each with its kind. Two hash tables iterate in different orders, so the sequence of the subsets
     * differs between them; a missing subset, a subset of a wrong kind or a lost element still differs.
     */
    private static String setOfCollectionsForm(List<Object> collections) {
        final List<String> described = new ArrayList<>();
        for (Object collection : collections) {
            described.add(form(collection, false));
        }
        return "set of collections " + inOrderOrSorted(described, false);
    }

    private static boolean isChunk(Object element) {
        return element instanceof PrimitiveIterable || element instanceof Iterable<?>;
    }

    /**
     * The form of a result whose elements are all iterables (the chunks of {@code chunk}): the kinds and sizes of the
     * chunks in order, then the sorted multiset of all inner elements. The outer kind is added by the caller. A wrong
     * kind of a chunk, a wrong sequence of chunk sizes or a lost element differs; the order of the elements within the
     * chunks, which follows the iteration order of the map, does not.
     */
    private static String chunksForm(List<Object> chunks) {
        final List<String> sizesAndKinds = new ArrayList<>();
        final List<String> union = new ArrayList<>();
        for (Object chunk : chunks) {
            final List<String> inner = innerForms(chunk);
            sizesAndKinds.add(kind(chunk) + ":" + inner.size());
            union.addAll(inner);
        }
        return "chunks in order " + sizesAndKinds + " all elements " + inOrderOrSorted(union, false);
    }

    private static List<String> innerForms(Object chunk) {
        if (chunk instanceof PrimitiveIterable primitives) {
            return primitiveTokens(primitives);
        }
        final List<String> inner = new ArrayList<>();
        for (Object each : (Iterable<?>) chunk) {
            inner.add(form(each, false));
        }
        return inner;
    }

    /**
     * Count, sum, minimum, maximum and average of a summary statistics object of any primitive type, read through its
     * getters; the whole object is not compared as text.
     */
    private static String statisticsForm(Object statistics) {
        final StringBuilder form = new StringBuilder(statistics.getClass().getSimpleName());
        for (String getter : List.of("getCount", "getSum", "getMin", "getMax", "getAverage")) {
            form.append(' ').append(getter).append(' ').append(read(statistics, getter));
        }
        return form.toString();
    }

    private static Object read(Object statistics, String getter) {
        try {
            return statistics.getClass().getMethod(getter).invoke(statistics);
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError("no " + getter + " on " + statistics.getClass().getName(), failure);
        }
    }
}
