package org.j4work.collections.jackson2;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.ser.Serializers;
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

/**
 * Finds the serializer of a primitive map or set of this library. A type is matched by interface, so that any
 * implementation is written, not only the concurrent hash classes. The interfaces of the kinds are unrelated, so the
 * order in which they are asked never changes the answer; the kinds are asked in three groups, the maps with primitive
 * values, the maps with object values and the sets.
 */
class J4workCollectionsSerializers extends Serializers.Base {

    @Override
    @Nullable
    public JsonSerializer<?> findSerializer(SerializationConfig config, JavaType type, BeanDescription description) {
        final Class<?> rawClass = type.getRawClass();
        final JsonSerializer<?> primitiveValuedMap = primitiveValuedMapSerializer(rawClass);
        if (primitiveValuedMap != null) {
            return primitiveValuedMap;
        }
        final JsonSerializer<?> objectValuedMap = objectValuedMapSerializer(type, rawClass);
        if (objectValuedMap != null) {
            return objectValuedMap;
        }
        return setSerializer(rawClass);
    }

    @Nullable
    private static JsonSerializer<?> primitiveValuedMapSerializer(Class<?> rawClass) {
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
    private static JsonSerializer<?> objectValuedMapSerializer(JavaType type, Class<?> rawClass) {
        if (IntObjectMap.class.isAssignableFrom(rawClass)) {
            return new IntObjectMapSerializer(type);
        }
        if (LongObjectMap.class.isAssignableFrom(rawClass)) {
            return new LongObjectMapSerializer(type);
        }
        return null;
    }

    @Nullable
    private static JsonSerializer<?> setSerializer(Class<?> rawClass) {
        if (IntSet.class.isAssignableFrom(rawClass)) {
            return new IntSetSerializer();
        }
        if (LongSet.class.isAssignableFrom(rawClass)) {
            return new LongSetSerializer();
        }
        return null;
    }
}
