package org.j4work.collections.eclipse.jackson3;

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
import tools.jackson.databind.DeserializationConfig;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.deser.Deserializers;

/**
 * Finds the deserializer of one of the ten adapter classes. A type is matched by its exact raw class: a subclass is
 * not read by this module, because the class that is constructed is the one that is asked for, with its constructor
 * without arguments, and a subclass may not have one or may mean something else by it. The classes are asked in three
 * groups, the maps with primitive values, the maps with object values and the sets.
 */
class J4workCollectionsEclipseDeserializers implements Deserializers {

    @Override
    @Nullable
    public ValueDeserializer<?> findBeanDeserializer(
            JavaType type, DeserializationConfig config, BeanDescription.Supplier beanDescRef) {
        final Class<?> rawClass = type.getRawClass();
        final ValueDeserializer<?> primitiveValuedMap = primitiveValuedMapDeserializer(type, rawClass);
        if (primitiveValuedMap != null) {
            return primitiveValuedMap;
        }
        final ValueDeserializer<?> objectValuedMap = objectValuedMapDeserializer(type, rawClass);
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
    private static ValueDeserializer<?> primitiveValuedMapDeserializer(JavaType type, Class<?> rawClass) {
        if (rawClass == EclipseIntIntConcurrentHashMap.class) {
            return new EclipseIntIntMapDeserializer(type);
        }
        if (rawClass == EclipseIntLongConcurrentHashMap.class) {
            return new EclipseIntLongMapDeserializer(type);
        }
        if (rawClass == EclipseIntDoubleConcurrentHashMap.class) {
            return new EclipseIntDoubleMapDeserializer(type);
        }
        if (rawClass == EclipseLongIntConcurrentHashMap.class) {
            return new EclipseLongIntMapDeserializer(type);
        }
        if (rawClass == EclipseLongLongConcurrentHashMap.class) {
            return new EclipseLongLongMapDeserializer(type);
        }
        if (rawClass == EclipseLongDoubleConcurrentHashMap.class) {
            return new EclipseLongDoubleMapDeserializer(type);
        }
        return null;
    }

    @Nullable
    private static ValueDeserializer<?> objectValuedMapDeserializer(JavaType type, Class<?> rawClass) {
        if (rawClass == EclipseIntObjectConcurrentHashMap.class) {
            return new EclipseIntObjectMapDeserializer(type);
        }
        if (rawClass == EclipseLongObjectConcurrentHashMap.class) {
            return new EclipseLongObjectMapDeserializer(type);
        }
        return null;
    }

    @Nullable
    private static ValueDeserializer<?> setDeserializer(JavaType type, Class<?> rawClass) {
        if (rawClass == EclipseIntConcurrentHashSet.class) {
            return new EclipseIntConcurrentHashSetDeserializer(type);
        }
        if (rawClass == EclipseLongConcurrentHashSet.class) {
            return new EclipseLongConcurrentHashSetDeserializer(type);
        }
        return null;
    }

    private static boolean isPrimitiveValuedMap(Class<?> rawClass) {
        return isIntKeyedPrimitiveValuedMap(rawClass) || isLongKeyedPrimitiveValuedMap(rawClass);
    }

    private static boolean isIntKeyedPrimitiveValuedMap(Class<?> rawClass) {
        return rawClass == EclipseIntIntConcurrentHashMap.class
                || rawClass == EclipseIntLongConcurrentHashMap.class
                || rawClass == EclipseIntDoubleConcurrentHashMap.class;
    }

    private static boolean isLongKeyedPrimitiveValuedMap(Class<?> rawClass) {
        return rawClass == EclipseLongIntConcurrentHashMap.class
                || rawClass == EclipseLongLongConcurrentHashMap.class
                || rawClass == EclipseLongDoubleConcurrentHashMap.class;
    }

    private static boolean isObjectValuedMap(Class<?> rawClass) {
        return rawClass == EclipseIntObjectConcurrentHashMap.class
                || rawClass == EclipseLongObjectConcurrentHashMap.class;
    }

    private static boolean isSet(Class<?> rawClass) {
        return rawClass == EclipseIntConcurrentHashSet.class || rawClass == EclipseLongConcurrentHashSet.class;
    }
}
