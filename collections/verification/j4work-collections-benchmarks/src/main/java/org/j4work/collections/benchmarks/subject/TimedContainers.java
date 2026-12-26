package org.j4work.collections.benchmarks.subject;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.j4work.collections.chm.primitive.set.LongConcurrentHashSet;
import org.j4work.collections.skiplist.primitive.map.IntObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.set.IntConcurrentSkipListSet;
import org.j4work.collections.skiplist.primitive.set.LongConcurrentSkipListSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import org.eclipse.collections.api.iterator.IntIterator;
import org.eclipse.collections.api.iterator.LongIterator;
import org.eclipse.collections.api.map.primitive.MutableIntObjectMap;
import org.eclipse.collections.api.map.primitive.MutableLongObjectMap;
import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.jctools.maps.NonBlockingHashMapLong;
import scala.collection.concurrent.TrieMap;

/**
 * The {@link TimedContainer} of a row, built where the concrete type of the container is known. A row's catalogue
 * entry gives {@link Row#timedBy} one of the factories below with the constructor of its container as a typed supplier,
 * so no code downcasts an {@code Object}: the primitive-keyed structures of j4work, fastutil, Eclipse Collections and
 * JCTools are driven through their own primitive methods (an {@code int} key is never boxed on the way in), every
 * other row is a {@code java.util} map or collection, and Scala's {@code TrieMap} has its own adapter. A row without
 * a factory is refused ({@link Row#timed()}), never driven through the boxing interface, which would time something
 * else. Adding a library's structure to the time scorecard is one catalogue row, one factory call and, for a new
 * shape, one method here.
 */
public final class TimedContainers {

    private TimedContainers() {
    }

    /**
     * The container of the row holding every key of the input data, wrapped.
     */
    public static TimedContainer build(Row row, Keys keys) {
        return row.timed().apply(keys);
    }

    /**
     * An empty container of the row, for the build-from-empty scenario.
     */
    public static TimedContainer empty(Row row, KeyKind kind) {
        return build(row, Keys.createForTime(kind, 0, row.metadata().primitiveKeyed(), 0, 0));
    }

    /**
     * An empty container of the row for a map shape: the input data of a build-from-empty scenario holds no key, and
     * the shape decides the kind of the values the container is driven with.
     */
    public static TimedContainer empty(Row row, MapShape shape) {
        return build(row, Keys.createForTime(shape.keyKind(), 0, row.metadata().primitiveKeyed(), 0, 0,
                shape.valueKind()));
    }

    /**
     * A container built empty by the supplier and filled with the keys of the input data.
     */
    public static Function<Keys, TimedContainer> ofContainer(Supplier<TimedContainer> empty) {
        return keys -> {
            final TimedContainer container = empty.get();
            container.fill(keys);
            return container;
        };
    }

    /**
     * A {@code java.util.Map} with reference keys.
     */
    public static Function<Keys, TimedContainer> ofMap(Supplier<? extends Map<Object, Object>> factory) {
        return ofContainer(() -> new JavaUtilMapContainer(factory.get()));
    }

    /**
     * A {@code java.util.Collection} used as a set.
     */
    public static Function<Keys, TimedContainer> ofCollection(Supplier<? extends Collection<Object>> factory) {
        return ofContainer(() -> new JavaUtilCollectionContainer(factory.get()));
    }

    /**
     * j4work's int-keyed map.
     */
    public static Function<Keys, TimedContainer> ofJ4workIntMap(Supplier<IntObjectConcurrentHashMap<Object>> factory) {
        return ofContainer(() -> j4workIntMap(factory.get()));
    }

    /**
     * j4work's long-keyed map.
     */
    public static Function<Keys, TimedContainer> ofJ4workLongMap(
            Supplier<LongObjectConcurrentHashMap<Object>> factory) {
        return ofContainer(() -> j4workLongMap(factory.get()));
    }

    /**
     * j4work's int set.
     */
    public static Function<Keys, TimedContainer> ofJ4workIntSet(Supplier<IntConcurrentHashSet> factory) {
        return ofContainer(() -> j4workIntSet(factory.get()));
    }

    /**
     * j4work's long set.
     */
    public static Function<Keys, TimedContainer> ofJ4workLongSet(Supplier<LongConcurrentHashSet> factory) {
        return ofContainer(() -> j4workLongSet(factory.get()));
    }

    /**
     * j4work's int-keyed skip list map.
     */
    public static Function<Keys, TimedContainer> ofJ4workIntSkipListMap(
            Supplier<IntObjectConcurrentSkipListMap<Object>> factory) {
        return ofContainer(() -> j4workIntSkipListMap(factory.get()));
    }

    /**
     * j4work's long-keyed skip list map.
     */
    public static Function<Keys, TimedContainer> ofJ4workLongSkipListMap(
            Supplier<LongObjectConcurrentSkipListMap<Object>> factory) {
        return ofContainer(() -> j4workLongSkipListMap(factory.get()));
    }

    /**
     * j4work's int skip list set.
     */
    public static Function<Keys, TimedContainer> ofJ4workIntSkipListSet(Supplier<IntConcurrentSkipListSet> factory) {
        return ofContainer(() -> j4workIntSkipListSet(factory.get()));
    }

    /**
     * j4work's long skip list set.
     */
    public static Function<Keys, TimedContainer> ofJ4workLongSkipListSet(
            Supplier<LongConcurrentSkipListSet> factory) {
        return ofContainer(() -> j4workLongSkipListSet(factory.get()));
    }

    /**
     * A fastutil int-keyed map.
     */
    public static Function<Keys, TimedContainer> ofFastutilIntMap(Supplier<Int2ObjectMap<Object>> factory) {
        return ofContainer(() -> fastutilIntMap(factory.get()));
    }

    /**
     * A fastutil long-keyed map.
     */
    public static Function<Keys, TimedContainer> ofFastutilLongMap(Supplier<Long2ObjectMap<Object>> factory) {
        return ofContainer(() -> fastutilLongMap(factory.get()));
    }

    /**
     * A fastutil int set.
     */
    public static Function<Keys, TimedContainer> ofFastutilIntSet(Supplier<IntSet> factory) {
        return ofContainer(() -> fastutilIntSet(factory.get()));
    }

    /**
     * A fastutil long set.
     */
    public static Function<Keys, TimedContainer> ofFastutilLongSet(Supplier<LongSet> factory) {
        return ofContainer(() -> fastutilLongSet(factory.get()));
    }

    /**
     * An Eclipse Collections int-keyed map.
     */
    public static Function<Keys, TimedContainer> ofEclipseIntMap(Supplier<MutableIntObjectMap<Object>> factory) {
        return ofContainer(() -> eclipseIntMap(factory.get()));
    }

    /**
     * An Eclipse Collections long-keyed map.
     */
    public static Function<Keys, TimedContainer> ofEclipseLongMap(Supplier<MutableLongObjectMap<Object>> factory) {
        return ofContainer(() -> eclipseLongMap(factory.get()));
    }

    /**
     * An Eclipse Collections int set.
     */
    public static Function<Keys, TimedContainer> ofEclipseIntSet(Supplier<MutableIntSet> factory) {
        return ofContainer(() -> eclipseIntSet(factory.get()));
    }

    /**
     * An Eclipse Collections long set.
     */
    public static Function<Keys, TimedContainer> ofEclipseLongSet(Supplier<MutableLongSet> factory) {
        return ofContainer(() -> eclipseLongSet(factory.get()));
    }

    /**
     * JCTools' long-keyed map.
     */
    public static Function<Keys, TimedContainer> ofJctoolsLongMap(Supplier<NonBlockingHashMapLong<Object>> factory) {
        return ofContainer(() -> jctoolsLongMap(factory.get()));
    }

    /**
     * Scala's concurrent hash trie.
     */
    public static Function<Keys, TimedContainer> ofTrieMap(Supplier<TrieMap<Object, Object>> factory) {
        return ofContainer(() -> new TrieMapContainer(factory.get()));
    }

    private static TimedContainer j4workIntMap(IntObjectConcurrentHashMap<Object> map) {
        return new IntMapContainer(map::get, map::containsKey, map::put, map::remove, map::size, map::isEmpty,
                map::clear, () -> drainInts(map.keyIterator()), () -> drainObjects(map.valueIterator()));
    }

    private static TimedContainer j4workLongMap(LongObjectConcurrentHashMap<Object> map) {
        return new LongMapContainer(map::get, map::containsKey, map::put, map::remove, map::size, map::isEmpty,
                map::clear, () -> drainLongs(map.keyIterator()), () -> drainObjects(map.valueIterator()));
    }

    private static TimedContainer j4workIntSet(IntConcurrentHashSet set) {
        return new IntSetContainer(set::contains, set::add, set::remove, set::size, set::isEmpty, set::clear,
                () -> drainInts(set.iterator()));
    }

    private static TimedContainer j4workLongSet(LongConcurrentHashSet set) {
        return new LongSetContainer(set::contains, set::add, set::remove, set::size, set::isEmpty, set::clear,
                () -> drainLongs(set.iterator()));
    }

    private static TimedContainer j4workIntSkipListMap(IntObjectConcurrentSkipListMap<Object> map) {
        return new IntMapContainer(map::get, map::containsKey, map::put, map::remove, map::size, map::isEmpty,
                map::clear, () -> drainInts(map.keyIterator()), () -> drainObjects(map.valueIterator()));
    }

    private static TimedContainer j4workLongSkipListMap(LongObjectConcurrentSkipListMap<Object> map) {
        return new LongMapContainer(map::get, map::containsKey, map::put, map::remove, map::size, map::isEmpty,
                map::clear, () -> drainLongs(map.keyIterator()), () -> drainObjects(map.valueIterator()));
    }

    private static TimedContainer j4workIntSkipListSet(IntConcurrentSkipListSet set) {
        return new IntSetContainer(set::contains, set::add, set::remove, set::size, set::isEmpty, set::clear,
                () -> drainInts(set.iterator()));
    }

    private static TimedContainer j4workLongSkipListSet(LongConcurrentSkipListSet set) {
        return new LongSetContainer(set::contains, set::add, set::remove, set::size, set::isEmpty, set::clear,
                () -> drainLongs(set.iterator()));
    }

    private static TimedContainer fastutilIntMap(Int2ObjectMap<Object> map) {
        return new IntMapContainer(map::get, map::containsKey, map::put, map::remove, map::size, map::isEmpty,
                map::clear, () -> drainInts(map.keySet().iterator()), () -> drainObjects(map.values().iterator()));
    }

    private static TimedContainer fastutilLongMap(Long2ObjectMap<Object> map) {
        return new LongMapContainer(map::get, map::containsKey, map::put, map::remove, map::size, map::isEmpty,
                map::clear, () -> drainLongs(map.keySet().iterator()), () -> drainObjects(map.values().iterator()));
    }

    private static TimedContainer fastutilIntSet(IntSet set) {
        return new IntSetContainer(set::contains, set::add, set::remove, set::size, set::isEmpty, set::clear,
                () -> drainInts(set.iterator()));
    }

    private static TimedContainer fastutilLongSet(LongSet set) {
        return new LongSetContainer(set::contains, set::add, set::remove, set::size, set::isEmpty, set::clear,
                () -> drainLongs(set.iterator()));
    }

    private static TimedContainer eclipseIntMap(MutableIntObjectMap<Object> map) {
        return new IntMapContainer(map::get, map::containsKey, map::put, map::remove, map::size, map::isEmpty,
                map::clear, () -> drainInts(map.keysView().intIterator()),
                () -> drainObjects(map.values().iterator()));
    }

    private static TimedContainer eclipseLongMap(MutableLongObjectMap<Object> map) {
        return new LongMapContainer(map::get, map::containsKey, map::put, map::remove, map::size, map::isEmpty,
                map::clear, () -> drainLongs(map.keysView().longIterator()),
                () -> drainObjects(map.values().iterator()));
    }

    private static TimedContainer eclipseIntSet(MutableIntSet set) {
        return new IntSetContainer(set::contains, set::add, set::remove, set::size, set::isEmpty, set::clear,
                () -> drainInts(set.intIterator()));
    }

    private static TimedContainer eclipseLongSet(MutableLongSet set) {
        return new LongSetContainer(set::contains, set::add, set::remove, set::size, set::isEmpty, set::clear,
                () -> drainLongs(set.longIterator()));
    }

    private static TimedContainer jctoolsLongMap(NonBlockingHashMapLong<Object> map) {
        return new LongMapContainer(map::get, map::containsKey, map::put, map::remove, map::size, map::isEmpty,
                map::clear, () -> drainObjects(map.keySet().iterator()), () -> drainObjects(map.values().iterator()));
    }

    private static int drainInts(java.util.PrimitiveIterator.OfInt iterator) {
        int visited = 0;
        while (iterator.hasNext()) {
            iterator.nextInt();
            visited++;
        }
        return visited;
    }

    private static int drainLongs(java.util.PrimitiveIterator.OfLong iterator) {
        int visited = 0;
        while (iterator.hasNext()) {
            iterator.nextLong();
            visited++;
        }
        return visited;
    }

    private static int drainInts(IntIterator iterator) {
        int visited = 0;
        while (iterator.hasNext()) {
            iterator.next();
            visited++;
        }
        return visited;
    }

    private static int drainLongs(LongIterator iterator) {
        int visited = 0;
        while (iterator.hasNext()) {
            iterator.next();
            visited++;
        }
        return visited;
    }

    private static int drainObjects(java.util.Iterator<?> iterator) {
        int visited = 0;
        while (iterator.hasNext()) {
            iterator.next();
            visited++;
        }
        return visited;
    }
}
