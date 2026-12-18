package org.j4work.collections.eclipse.jackson3;

import com.fasterxml.jackson.annotation.JsonFormat;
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
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.ser.Serializers;

/**
 * Finds the serializer of one of the ten adapter classes. A type is matched by assignability, so that a subclass of
 * an adapter class is written as well. The ten classes are unrelated to each other, so the order in which they are
 * asked never changes the answer; they are asked in three groups, the maps with primitive values, the maps with
 * object values and the sets.
 */
class J4workCollectionsEclipseSerializers implements Serializers {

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
    private static ValueSerializer<?> objectValuedMapSerializer(JavaType type, Class<?> rawClass) {
        if (EclipseIntObjectConcurrentHashMap.class.isAssignableFrom(rawClass)) {
            return new EclipseIntObjectMapSerializer(type);
        }
        if (EclipseLongObjectConcurrentHashMap.class.isAssignableFrom(rawClass)) {
            return new EclipseLongObjectMapSerializer(type);
        }
        return null;
    }

    @Nullable
    private static ValueSerializer<?> setSerializer(Class<?> rawClass) {
        if (EclipseIntConcurrentHashSet.class.isAssignableFrom(rawClass)) {
            return new EclipseIntConcurrentHashSetSerializer();
        }
        if (EclipseLongConcurrentHashSet.class.isAssignableFrom(rawClass)) {
            return new EclipseLongConcurrentHashSetSerializer();
        }
        return null;
    }
}
