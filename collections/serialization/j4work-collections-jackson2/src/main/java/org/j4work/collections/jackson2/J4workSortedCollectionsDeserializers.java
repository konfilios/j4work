package org.j4work.collections.jackson2;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.Deserializers;
import org.j4work.collections.primitive.map.ConcurrentSortedIntDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentSortedIntIntMap;
import org.j4work.collections.primitive.map.ConcurrentSortedIntLongMap;
import org.j4work.collections.primitive.map.ConcurrentSortedIntObjectMap;
import org.j4work.collections.primitive.map.ConcurrentSortedLongDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentSortedLongIntMap;
import org.j4work.collections.primitive.map.ConcurrentSortedLongLongMap;
import org.j4work.collections.primitive.map.ConcurrentSortedLongObjectMap;
import org.j4work.collections.primitive.map.SortedIntDoubleMap;
import org.j4work.collections.primitive.map.SortedIntIntMap;
import org.j4work.collections.primitive.map.SortedIntLongMap;
import org.j4work.collections.primitive.map.SortedIntObjectMap;
import org.j4work.collections.primitive.map.SortedLongDoubleMap;
import org.j4work.collections.primitive.map.SortedLongIntMap;
import org.j4work.collections.primitive.map.SortedLongLongMap;
import org.j4work.collections.primitive.map.SortedLongObjectMap;
import org.j4work.collections.primitive.set.ConcurrentSortedIntSet;
import org.j4work.collections.primitive.set.ConcurrentSortedLongSet;
import org.j4work.collections.primitive.set.SortedIntSet;
import org.j4work.collections.primitive.set.SortedLongSet;
import org.j4work.collections.skiplist.primitive.map.IntDoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntIntConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongDoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongIntConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.set.IntConcurrentSkipListSet;
import org.j4work.collections.skiplist.primitive.set.LongConcurrentSkipListSet;
import org.jspecify.annotations.Nullable;

/**
 * Finds the deserializer of a sorted primitive map or set of this library. A type is matched by its exact raw class:
 * the sorted interface of the kind, its concurrent sorted interface and its concurrent skip list class. A subclass or
 * another implementation is not read by this module, because the class that is constructed is the concurrent skip
 * list class and a caller who names another type would otherwise get an object of a type that he did not ask for. The
 * kinds are asked in three groups, the maps with primitive values, the maps with object values and the sets. The
 * plain interfaces of the kinds are matched by {@code J4workCollectionsDeserializers} and are read into the
 * concurrent hash classes.
 */
class J4workSortedCollectionsDeserializers extends Deserializers.Base {

    @Override
    @Nullable
    public JsonDeserializer<?> findBeanDeserializer(
            JavaType type, DeserializationConfig config, BeanDescription description) {
        final Class<?> rawClass = type.getRawClass();
        final JsonDeserializer<?> primitiveValuedMap = primitiveValuedMapDeserializer(type, rawClass);
        if (primitiveValuedMap != null) {
            return primitiveValuedMap;
        }
        final JsonDeserializer<?> objectValuedMap = objectValuedMapDeserializer(type, rawClass);
        if (objectValuedMap != null) {
            return objectValuedMap;
        }
        return setDeserializer(type, rawClass);
    }

    @Override
    public boolean hasDeserializerFor(DeserializationConfig config, Class<?> valueType) {
        return isPrimitiveValuedMap(valueType) || isObjectValuedMap(valueType) || isSet(valueType);
    }

    @Nullable
    private static JsonDeserializer<?> primitiveValuedMapDeserializer(JavaType type, Class<?> rawClass) {
        if (isIntIntMap(rawClass)) {
            return new IntIntMapDeserializer(type, IntIntConcurrentSkipListMap::new);
        }
        if (isIntLongMap(rawClass)) {
            return new IntLongMapDeserializer(type, IntLongConcurrentSkipListMap::new);
        }
        if (isIntDoubleMap(rawClass)) {
            return new IntDoubleMapDeserializer(type, IntDoubleConcurrentSkipListMap::new);
        }
        if (isLongIntMap(rawClass)) {
            return new LongIntMapDeserializer(type, LongIntConcurrentSkipListMap::new);
        }
        if (isLongLongMap(rawClass)) {
            return new LongLongMapDeserializer(type, LongLongConcurrentSkipListMap::new);
        }
        if (isLongDoubleMap(rawClass)) {
            return new LongDoubleMapDeserializer(type, LongDoubleConcurrentSkipListMap::new);
        }
        return null;
    }

    @Nullable
    private static JsonDeserializer<?> objectValuedMapDeserializer(JavaType type, Class<?> rawClass) {
        if (isIntObjectMap(rawClass)) {
            return new IntObjectMapDeserializer(type, IntObjectConcurrentSkipListMap::new);
        }
        if (isLongObjectMap(rawClass)) {
            return new LongObjectMapDeserializer(type, LongObjectConcurrentSkipListMap::new);
        }
        return null;
    }

    @Nullable
    private static JsonDeserializer<?> setDeserializer(JavaType type, Class<?> rawClass) {
        if (isIntSet(rawClass)) {
            return new IntSetDeserializer(type, IntConcurrentSkipListSet::new);
        }
        if (isLongSet(rawClass)) {
            return new LongSetDeserializer(type, LongConcurrentSkipListSet::new);
        }
        return null;
    }

    private static boolean isPrimitiveValuedMap(Class<?> rawClass) {
        return isIntKeyedPrimitiveValuedMap(rawClass) || isLongKeyedPrimitiveValuedMap(rawClass);
    }

    private static boolean isIntKeyedPrimitiveValuedMap(Class<?> rawClass) {
        return isIntIntMap(rawClass) || isIntLongMap(rawClass) || isIntDoubleMap(rawClass);
    }

    private static boolean isLongKeyedPrimitiveValuedMap(Class<?> rawClass) {
        return isLongIntMap(rawClass) || isLongLongMap(rawClass) || isLongDoubleMap(rawClass);
    }

    private static boolean isObjectValuedMap(Class<?> rawClass) {
        return isIntObjectMap(rawClass) || isLongObjectMap(rawClass);
    }

    private static boolean isSet(Class<?> rawClass) {
        return isIntSet(rawClass) || isLongSet(rawClass);
    }

    private static boolean isIntIntMap(Class<?> rawClass) {
        return rawClass == SortedIntIntMap.class
                || rawClass == ConcurrentSortedIntIntMap.class
                || rawClass == IntIntConcurrentSkipListMap.class;
    }

    private static boolean isIntLongMap(Class<?> rawClass) {
        return rawClass == SortedIntLongMap.class
                || rawClass == ConcurrentSortedIntLongMap.class
                || rawClass == IntLongConcurrentSkipListMap.class;
    }

    private static boolean isIntDoubleMap(Class<?> rawClass) {
        return rawClass == SortedIntDoubleMap.class
                || rawClass == ConcurrentSortedIntDoubleMap.class
                || rawClass == IntDoubleConcurrentSkipListMap.class;
    }

    private static boolean isLongIntMap(Class<?> rawClass) {
        return rawClass == SortedLongIntMap.class
                || rawClass == ConcurrentSortedLongIntMap.class
                || rawClass == LongIntConcurrentSkipListMap.class;
    }

    private static boolean isLongLongMap(Class<?> rawClass) {
        return rawClass == SortedLongLongMap.class
                || rawClass == ConcurrentSortedLongLongMap.class
                || rawClass == LongLongConcurrentSkipListMap.class;
    }

    private static boolean isLongDoubleMap(Class<?> rawClass) {
        return rawClass == SortedLongDoubleMap.class
                || rawClass == ConcurrentSortedLongDoubleMap.class
                || rawClass == LongDoubleConcurrentSkipListMap.class;
    }

    private static boolean isIntObjectMap(Class<?> rawClass) {
        return rawClass == SortedIntObjectMap.class
                || rawClass == ConcurrentSortedIntObjectMap.class
                || rawClass == IntObjectConcurrentSkipListMap.class;
    }

    private static boolean isLongObjectMap(Class<?> rawClass) {
        return rawClass == SortedLongObjectMap.class
                || rawClass == ConcurrentSortedLongObjectMap.class
                || rawClass == LongObjectConcurrentSkipListMap.class;
    }

    private static boolean isIntSet(Class<?> rawClass) {
        return rawClass == SortedIntSet.class
                || rawClass == ConcurrentSortedIntSet.class
                || rawClass == IntConcurrentSkipListSet.class;
    }

    private static boolean isLongSet(Class<?> rawClass) {
        return rawClass == SortedLongSet.class
                || rawClass == ConcurrentSortedLongSet.class
                || rawClass == LongConcurrentSkipListSet.class;
    }
}
