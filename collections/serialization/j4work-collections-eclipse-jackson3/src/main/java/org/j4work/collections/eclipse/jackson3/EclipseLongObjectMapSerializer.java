// Generated; do not edit by hand.

package org.j4work.collections.eclipse.jackson3;

import org.eclipse.collections.api.map.primitive.LongObjectMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonToken;
import tools.jackson.core.type.WritableTypeId;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.jsontype.TypeSerializer;
import tools.jackson.databind.ser.impl.PropertySerializerMap;
import tools.jackson.databind.ser.std.StdSerializer;

/**
 * Writes an {@link EclipseLongObjectConcurrentHashMap} as a JSON object: the keys are the field names and the values
 * are written by the serializer of the value type; a stored {@code null} value is written as JSON {@code null}.
 *
 * <p>The value type is the type argument of the map as it is declared. When the declared type is final, or the
 * argument is known, {@link #createContextual} resolves the value serializer once; otherwise (a raw map, or a value
 * type that has subclasses) the serializer of each value's own class is looked up on first use and remembered. The
 * type serializer of the value type, if the value type is polymorphic, writes the type id of each value. The map is
 * visited with its own {@code forEachKeyValue}, so a map that is being changed is written as a weakly consistent
 * view.
 */
class EclipseLongObjectMapSerializer extends StdSerializer<EclipseLongObjectConcurrentHashMap<?>> {

    private final JavaType mapType;

    @Nullable
    private final BeanProperty property;

    @Nullable
    private final TypeSerializer valueTypeSerializer;

    @Nullable
    private final ValueSerializer<Object> valueSerializer;

    /**
     * The serializers of the classes of the values, found on first use. Replaced, never changed in place, so that a
     * thread that reads a stale map only looks a serializer up again.
     */
    private PropertySerializerMap dynamicValueSerializers = PropertySerializerMap.emptyForProperties();

    EclipseLongObjectMapSerializer(JavaType mapType) {
        this(mapType, null, null, null);
    }

    private EclipseLongObjectMapSerializer(
            JavaType mapType,
            @Nullable BeanProperty property,
            @Nullable TypeSerializer valueTypeSerializer,
            @Nullable ValueSerializer<Object> valueSerializer) {
        super(mapType);
        this.mapType = mapType;
        this.property = property;
        this.valueTypeSerializer = valueTypeSerializer;
        this.valueSerializer = valueSerializer;
    }

    @Override
    public ValueSerializer<?> createContextual(SerializationContext context, @Nullable BeanProperty forProperty) {
        final JavaType valueType = valueType(context);
        final TypeSerializer typeSerializer = valueTypeSerializerFor(context, valueType, forProperty);
        final ValueSerializer<Object> staticSerializer = valueType.useStaticType()
                ? context.findContentValueSerializer(valueType, forProperty)
                : null;
        return new EclipseLongObjectMapSerializer(mapType, forProperty, typeSerializer, staticSerializer);
    }

    @Override
    public void serialize(
            EclipseLongObjectConcurrentHashMap<?> value, JsonGenerator generator, SerializationContext context)
            throws JacksonException {
        generator.writeStartObject(value);
        writeEntries(value, generator, context);
        generator.writeEndObject();
    }

    @Override
    public void serializeWithType(
            EclipseLongObjectConcurrentHashMap<?> value, JsonGenerator generator, SerializationContext context,
            TypeSerializer typeSerializer) throws JacksonException {
        final WritableTypeId typeId = typeSerializer.writeTypePrefix(
                generator, context, typeSerializer.typeId(value, JsonToken.START_OBJECT));
        writeEntries(value, generator, context);
        typeSerializer.writeTypeSuffix(generator, context, typeId);
    }

    @Override
    public boolean isEmpty(SerializationContext context, EclipseLongObjectConcurrentHashMap<?> value) {
        return value.isEmpty();
    }

    /**
     * Returns the type argument of the map type, found through its Eclipse supertype {@code LongObjectMap}
     * because the declared type may be a subtype whose own type parameters differ; {@code Object} when it cannot be
     * found.
     */
    private JavaType valueType(SerializationContext context) {
        final JavaType mapSupertype = mapType.findSuperType(LongObjectMap.class);
        if (mapSupertype == null) {
            return context.constructType(Object.class);
        }
        return mapSupertype.containedTypeOrUnknown(0);
    }

    @Nullable
    private TypeSerializer valueTypeSerializerFor(
            SerializationContext context, JavaType valueType, @Nullable BeanProperty forProperty) {
        final TypeSerializer typeSerializer = context.findTypeSerializer(valueType);
        if (typeSerializer == null) {
            return null;
        }
        return typeSerializer.forProperty(context, forProperty);
    }

    private void writeEntries(
            EclipseLongObjectConcurrentHashMap<?> value, JsonGenerator generator, SerializationContext context)
            throws JacksonException {
        value.forEachKeyValue((key, element) -> {
            generator.writePropertyId(key);
            writeValue(element, generator, context);
        });
    }

    private void writeValue(@Nullable Object element, JsonGenerator generator, SerializationContext context)
            throws JacksonException {
        if (element == null) {
            generator.writeNull();
            return;
        }
        final ValueSerializer<Object> elementSerializer = valueSerializer != null
                ? valueSerializer
                : serializerOfClass(element.getClass(), context);
        if (valueTypeSerializer == null) {
            elementSerializer.serialize(element, generator, context);
        } else {
            elementSerializer.serializeWithType(element, generator, context, valueTypeSerializer);
        }
    }

    private ValueSerializer<Object> serializerOfClass(Class<?> elementClass, SerializationContext context) {
        final ValueSerializer<Object> known = dynamicValueSerializers.serializerFor(elementClass);
        if (known != null) {
            return known;
        }
        final PropertySerializerMap.SerializerAndMapResult found = dynamicValueSerializers
                .findAndAddSecondarySerializer(context.constructType(elementClass), context, property);
        dynamicValueSerializers = found.map;
        return found.serializer;
    }
}
