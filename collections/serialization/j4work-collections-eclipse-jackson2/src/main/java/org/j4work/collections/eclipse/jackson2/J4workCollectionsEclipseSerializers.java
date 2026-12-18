package org.j4work.collections.eclipse.jackson2;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.ser.Serializers;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntDoubleConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntIntConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntLongConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongDoubleConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongIntConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongLongConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseIntConcurrentHashSet;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseLongConcurrentHashSet;
import org.jspecify.annotations.Nullable;

/**
 * Finds the serializer of one of the ten adapter classes. A type is matched by assignability, so that a subclass of
 * an adapter class is written as well. The ten classes are unrelated to each other, so the order in which they are
 * asked never changes the answer; they are asked in three groups, the maps with primitive values, the maps with
 * object values and the sets.
 */
class J4workCollectionsEclipseSerializers extends Serializers.Base {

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
        if (EclipseIntIntConcurrentHashMap.class.isAssignableFrom(rawClass)) {
            return new EclipseIntIntMapSerializer();
        }
        if (EclipseIntLongConcurrentHashMap.class.isAssignableFrom(rawClass)) {
            return new EclipseIntLongMapSerializer();
        }
        if (EclipseIntDoubleConcurrentHashMap.class.isAssignableFrom(rawClass)) {
            return new EclipseIntDoubleMapSerializer();
        }
        if (EclipseLongIntConcurrentHashMap.class.isAssignableFrom(rawClass)) {
            return new EclipseLongIntMapSerializer();
        }
        if (EclipseLongLongConcurrentHashMap.class.isAssignableFrom(rawClass)) {
            return new EclipseLongLongMapSerializer();
        }
        if (EclipseLongDoubleConcurrentHashMap.class.isAssignableFrom(rawClass)) {
            return new EclipseLongDoubleMapSerializer();
        }
        return null;
    }

    @Nullable
    private static JsonSerializer<?> objectValuedMapSerializer(JavaType type, Class<?> rawClass) {
        if (EclipseIntObjectConcurrentHashMap.class.isAssignableFrom(rawClass)) {
            return new EclipseIntObjectMapSerializer(type);
        }
        if (EclipseLongObjectConcurrentHashMap.class.isAssignableFrom(rawClass)) {
            return new EclipseLongObjectMapSerializer(type);
        }
        return null;
    }

    @Nullable
    private static JsonSerializer<?> setSerializer(Class<?> rawClass) {
        if (EclipseIntConcurrentHashSet.class.isAssignableFrom(rawClass)) {
            return new EclipseIntConcurrentHashSetSerializer();
        }
        if (EclipseLongConcurrentHashSet.class.isAssignableFrom(rawClass)) {
            return new EclipseLongConcurrentHashSetSerializer();
        }
        return null;
    }
}
