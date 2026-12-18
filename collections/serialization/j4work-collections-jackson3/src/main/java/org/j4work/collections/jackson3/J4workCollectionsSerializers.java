package org.j4work.collections.jackson3;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.j4work.collections.primitive.map.IntDoubleMap;
import org.j4work.collections.primitive.map.IntIntMap;
import org.j4work.collections.primitive.map.IntLongMap;
import org.j4work.collections.primitive.map.IntObjectMap;
import org.j4work.collections.primitive.map.LongDoubleMap;
import org.j4work.collections.primitive.map.LongIntMap;
import org.j4work.collections.primitive.map.LongLongMap;
import org.j4work.collections.primitive.map.LongObjectMap;
import org.j4work.collections.primitive.set.IntSet;
import org.j4work.collections.primitive.set.LongSet;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.ser.Serializers;

/**
 * Finds the serializer of a primitive map or set of this library. A type is matched by interface, so that any
 * implementation is written, not only the concurrent hash classes. The interfaces of the kinds are unrelated, so the
 * order in which they are asked never changes the answer; the kinds are asked in three groups, the maps with primitive
 * values, the maps with object values and the sets.
 */
class J4workCollectionsSerializers implements Serializers {

    @Override
    @Nullable
    public ValueSerializer<?> findSerializer(
            SerializationConfig config,
            JavaType type,
            BeanDescription.Supplier beanDescRef,
            JsonFormat.Value formatOverrides) {
        final Class<?> rawClass = type.getRawClass();
        final ValueSerializer<?> primitiveValuedMap = primitiveValuedMapSerializer(rawClass);
        if (primitiveValuedMap != null) {
            return primitiveValuedMap;
        }
        final ValueSerializer<?> objectValuedMap = objectValuedMapSerializer(type, rawClass);
        if (objectValuedMap != null) {
            return objectValuedMap;
        }
        return setSerializer(rawClass);
    }

    @Nullable
    private static ValueSerializer<?> primitiveValuedMapSerializer(Class<?> rawClass) {
        if (IntIntMap.class.isAssignableFrom(rawClass)) {
            return new IntIntMapSerializer();
        }
        if (IntLongMap.class.isAssignableFrom(rawClass)) {
            return new IntLongMapSerializer();
        }
        if (IntDoubleMap.class.isAssignableFrom(rawClass)) {
            return new IntDoubleMapSerializer();
        }
        if (LongIntMap.class.isAssignableFrom(rawClass)) {
            return new LongIntMapSerializer();
        }
        if (LongLongMap.class.isAssignableFrom(rawClass)) {
            return new LongLongMapSerializer();
        }
        if (LongDoubleMap.class.isAssignableFrom(rawClass)) {
            return new LongDoubleMapSerializer();
        }
        return null;
    }

    @Nullable
    private static ValueSerializer<?> objectValuedMapSerializer(JavaType type, Class<?> rawClass) {
        if (IntObjectMap.class.isAssignableFrom(rawClass)) {
            return new IntObjectMapSerializer(type);
        }
        if (LongObjectMap.class.isAssignableFrom(rawClass)) {
            return new LongObjectMapSerializer(type);
        }
        return null;
    }

    @Nullable
    private static ValueSerializer<?> setSerializer(Class<?> rawClass) {
        if (IntSet.class.isAssignableFrom(rawClass)) {
            return new IntSetSerializer();
        }
        if (LongSet.class.isAssignableFrom(rawClass)) {
            return new LongSetSerializer();
        }
        return null;
    }
}
