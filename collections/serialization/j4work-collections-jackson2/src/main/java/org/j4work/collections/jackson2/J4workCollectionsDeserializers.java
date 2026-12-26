package org.j4work.collections.jackson2;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.Deserializers;
import org.j4work.collections.chm.primitive.map.IntDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.j4work.collections.chm.primitive.set.LongConcurrentHashSet;
import org.j4work.collections.primitive.map.ConcurrentIntDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentIntIntMap;
import org.j4work.collections.primitive.map.ConcurrentIntLongMap;
import org.j4work.collections.primitive.map.ConcurrentIntObjectMap;
import org.j4work.collections.primitive.map.ConcurrentLongDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentLongIntMap;
import org.j4work.collections.primitive.map.ConcurrentLongLongMap;
import org.j4work.collections.primitive.map.ConcurrentLongObjectMap;
import org.j4work.collections.primitive.map.IntDoubleMap;
import org.j4work.collections.primitive.map.IntIntMap;
import org.j4work.collections.primitive.map.IntLongMap;
import org.j4work.collections.primitive.map.IntObjectMap;
import org.j4work.collections.primitive.map.LongDoubleMap;
import org.j4work.collections.primitive.map.LongIntMap;
import org.j4work.collections.primitive.map.LongLongMap;
import org.j4work.collections.primitive.map.LongObjectMap;
import org.j4work.collections.primitive.set.ConcurrentIntSet;
import org.j4work.collections.primitive.set.ConcurrentLongSet;
import org.j4work.collections.primitive.set.IntSet;
import org.j4work.collections.primitive.set.LongSet;
import org.jspecify.annotations.Nullable;

/**
 * Finds the deserializer of a primitive map or set of this library. A type is matched by its exact raw class: the
 * interface of the kind, its concurrent interface and its concurrent hash class. A subclass or another implementation
 * is not read by this module, because the class that is constructed is the concurrent hash class and a caller who
 * names another type would otherwise get an object of a type that he did not ask for. The kinds are asked in three
 * groups, the maps with primitive values, the maps with object values and the sets. The sorted interfaces of the kinds
 * are matched by {@code J4workSortedCollectionsDeserializers}, which reads them into the skip list classes.
 */
class J4workCollectionsDeserializers extends Deserializers.Base {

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
            return new IntIntMapDeserializer(type, IntIntConcurrentHashMap::new);
        }
        if (isIntLongMap(rawClass)) {
            return new IntLongMapDeserializer(type, IntLongConcurrentHashMap::new);
        }
        if (isIntDoubleMap(rawClass)) {
            return new IntDoubleMapDeserializer(type, IntDoubleConcurrentHashMap::new);
        }
        if (isLongIntMap(rawClass)) {
            return new LongIntMapDeserializer(type, LongIntConcurrentHashMap::new);
        }
        if (isLongLongMap(rawClass)) {
            return new LongLongMapDeserializer(type, LongLongConcurrentHashMap::new);
        }
        if (isLongDoubleMap(rawClass)) {
            return new LongDoubleMapDeserializer(type, LongDoubleConcurrentHashMap::new);
        }
        return null;
    }

    @Nullable
    private static JsonDeserializer<?> objectValuedMapDeserializer(JavaType type, Class<?> rawClass) {
        if (isIntObjectMap(rawClass)) {
            return new IntObjectMapDeserializer(type, IntObjectConcurrentHashMap::new);
        }
        if (isLongObjectMap(rawClass)) {
            return new LongObjectMapDeserializer(type, LongObjectConcurrentHashMap::new);
        }
        return null;
    }

    @Nullable
    private static JsonDeserializer<?> setDeserializer(JavaType type, Class<?> rawClass) {
        if (isIntSet(rawClass)) {
            return new IntSetDeserializer(type, IntConcurrentHashSet::new);
        }
        if (isLongSet(rawClass)) {
            return new LongSetDeserializer(type, LongConcurrentHashSet::new);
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
        return rawClass == IntIntMap.class
                || rawClass == ConcurrentIntIntMap.class
                || rawClass == IntIntConcurrentHashMap.class;
    }

    private static boolean isIntLongMap(Class<?> rawClass) {
        return rawClass == IntLongMap.class
                || rawClass == ConcurrentIntLongMap.class
                || rawClass == IntLongConcurrentHashMap.class;
    }

    private static boolean isIntDoubleMap(Class<?> rawClass) {
        return rawClass == IntDoubleMap.class
                || rawClass == ConcurrentIntDoubleMap.class
                || rawClass == IntDoubleConcurrentHashMap.class;
    }

    private static boolean isLongIntMap(Class<?> rawClass) {
        return rawClass == LongIntMap.class
                || rawClass == ConcurrentLongIntMap.class
                || rawClass == LongIntConcurrentHashMap.class;
    }

    private static boolean isLongLongMap(Class<?> rawClass) {
        return rawClass == LongLongMap.class
                || rawClass == ConcurrentLongLongMap.class
                || rawClass == LongLongConcurrentHashMap.class;
    }

    private static boolean isLongDoubleMap(Class<?> rawClass) {
        return rawClass == LongDoubleMap.class
                || rawClass == ConcurrentLongDoubleMap.class
                || rawClass == LongDoubleConcurrentHashMap.class;
    }

    private static boolean isIntObjectMap(Class<?> rawClass) {
        return rawClass == IntObjectMap.class
                || rawClass == ConcurrentIntObjectMap.class
                || rawClass == IntObjectConcurrentHashMap.class;
    }

    private static boolean isLongObjectMap(Class<?> rawClass) {
        return rawClass == LongObjectMap.class
                || rawClass == ConcurrentLongObjectMap.class
                || rawClass == LongObjectConcurrentHashMap.class;
    }

    private static boolean isIntSet(Class<?> rawClass) {
        return rawClass == IntSet.class
                || rawClass == ConcurrentIntSet.class
                || rawClass == IntConcurrentHashSet.class;
    }

    private static boolean isLongSet(Class<?> rawClass) {
        return rawClass == LongSet.class
                || rawClass == ConcurrentLongSet.class
                || rawClass == LongConcurrentHashSet.class;
    }
}
