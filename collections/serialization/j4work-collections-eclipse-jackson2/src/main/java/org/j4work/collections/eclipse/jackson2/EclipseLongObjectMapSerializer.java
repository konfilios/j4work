// Generated; do not edit by hand.

package org.j4work.collections.eclipse.jackson2;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.type.WritableTypeId;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.impl.PropertySerializerMap;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.eclipse.collections.api.map.primitive.LongObjectMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;
import org.jspecify.annotations.Nullable;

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
class EclipseLongObjectMapSerializer extends StdSerializer<EclipseLongObjectConcurrentHashMap<?>>
        implements ContextualSerializer {

    private final JavaType mapType;

    @Nullable
    private final BeanProperty property;

    @Nullable
    private final TypeSerializer valueTypeSerializer;

    @Nullable
    private final JsonSerializer<Object> valueSerializer;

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
            @Nullable JsonSerializer<Object> valueSerializer) {
        super(mapType);
        this.mapType = mapType;
        this.property = property;
        this.valueTypeSerializer = valueTypeSerializer;
        this.valueSerializer = valueSerializer;
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider context, @Nullable BeanProperty forProperty)
            throws JsonMappingException {
        final JavaType valueType = valueType(context);
        final TypeSerializer typeSerializer = valueTypeSerializerFor(context, valueType, forProperty);
        final JsonSerializer<Object> staticSerializer = valueType.useStaticType()
                ? context.findContentValueSerializer(valueType, forProperty)
                : null;
        return new EclipseLongObjectMapSerializer(mapType, forProperty, typeSerializer, staticSerializer);
    }

    @Override
    public void serialize(
            EclipseLongObjectConcurrentHashMap<?> value, JsonGenerator generator, SerializerProvider context)
            throws IOException {
        generator.writeStartObject(value);
        writeEntries(value, generator, context);
        generator.writeEndObject();
    }

    @Override
    public void serializeWithType(
            EclipseLongObjectConcurrentHashMap<?> value, JsonGenerator generator, SerializerProvider context,
            TypeSerializer typeSerializer) throws IOException {
        final WritableTypeId typeId =
                typeSerializer.writeTypePrefix(generator, typeSerializer.typeId(value, JsonToken.START_OBJECT));
        writeEntries(value, generator, context);
        typeSerializer.writeTypeSuffix(generator, typeId);
    }

    @Override
    public boolean isEmpty(SerializerProvider context, EclipseLongObjectConcurrentHashMap<?> value) {
        return value.isEmpty();
    }

    /**
     * Returns the type argument of the map type, found through its Eclipse supertype {@code LongObjectMap}
     * because the declared type may be a subtype whose own type parameters differ; {@code Object} when it cannot be
     * found.
     */
    private JavaType valueType(SerializerProvider context) {
        final JavaType mapSupertype = mapType.findSuperType(LongObjectMap.class);
        if (mapSupertype == null) {
            return context.constructType(Object.class);
        }
        return mapSupertype.containedTypeOrUnknown(0);
    }

    @Nullable
    private TypeSerializer valueTypeSerializerFor(
            SerializerProvider context, JavaType valueType, @Nullable BeanProperty forProperty)
            throws JsonMappingException {
        final TypeSerializer typeSerializer = context.findTypeSerializer(valueType);
        if (typeSerializer == null) {
            return null;
        }
        return typeSerializer.forProperty(forProperty);
    }

    /**
     * Writes every entry. The map's {@code forEachKeyValue} takes an action that cannot throw a checked exception, so
     * a failure of the generator or of a value serializer leaves the action as an {@code UncheckedIOException} and is
     * thrown again here as the {@code IOException} that it wraps.
     */
    private void writeEntries(
            EclipseLongObjectConcurrentHashMap<?> value, JsonGenerator generator, SerializerProvider context)
            throws IOException {
        try {
            value.forEachKeyValue((key, element) -> writeEntry(generator, key, element, context));
        } catch (UncheckedIOException exception) {
            throw exception.getCause();
        }
    }

    private void writeEntry(
            JsonGenerator generator, long key, @Nullable Object element, SerializerProvider context) {
        try {
            generator.writeFieldId(key);
            writeValue(element, generator, context);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private void writeValue(@Nullable Object element, JsonGenerator generator, SerializerProvider context)
            throws IOException {
        if (element == null) {
            generator.writeNull();
            return;
        }
        final JsonSerializer<Object> elementSerializer = valueSerializer != null
                ? valueSerializer
                : serializerOfClass(element.getClass(), context);
        if (valueTypeSerializer == null) {
            elementSerializer.serialize(element, generator, context);
        } else {
            elementSerializer.serializeWithType(element, generator, context, valueTypeSerializer);
        }
    }

    private JsonSerializer<Object> serializerOfClass(Class<?> elementClass, SerializerProvider context)
            throws JsonMappingException {
        final JsonSerializer<Object> known = dynamicValueSerializers.serializerFor(elementClass);
        if (known != null) {
            return known;
        }
        final PropertySerializerMap.SerializerAndMapResult found = dynamicValueSerializers
                .findAndAddSecondarySerializer(context.constructType(elementClass), context, property);
        dynamicValueSerializers = found.map;
        return found.serializer;
    }
}
