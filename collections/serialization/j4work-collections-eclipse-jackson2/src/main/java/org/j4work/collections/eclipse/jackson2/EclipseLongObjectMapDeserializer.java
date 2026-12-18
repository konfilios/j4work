// Generated; do not edit by hand.

package org.j4work.collections.eclipse.jackson2;

import com.fasterxml.jackson.annotation.Nulls;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import java.io.IOException;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;
import org.jspecify.annotations.Nullable;

/**
 * Reads a JSON object into an {@link EclipseLongObjectConcurrentHashMap}: each field name is parsed as the key and
 * each value is read by the deserializer of the value type, which {@link #createContextual} resolves from the type
 * argument of the map (with the type deserializer of the value type, if that type is polymorphic). A key that occurs
 * twice, also as two names that parse to the same number such as {@code "1"} and {@code "01"}, keeps the last value,
 * as the {@code put} of the map does.
 *
 * <p>The map stores a {@code null} value, so a JSON {@code null} is stored. How it is read follows the content null
 * handling of the property or of the mapper: with {@code AS_EMPTY} the empty value of the value type is stored, with
 * {@code SKIP} the entry is left out, with {@code FAIL} the input is refused, and otherwise the null value of the
 * value deserializer is stored, which is {@code null} unless the value deserializer has a null value of its own.
 *
 * <p>When an existing map is updated, the entries are put straight into it.
 */
class EclipseLongObjectMapDeserializer
        extends StdDeserializer<EclipseLongObjectConcurrentHashMap<@Nullable Object>>
        implements ContextualDeserializer {

    private final JavaType valueType;

    @Nullable
    private final JsonDeserializer<Object> valueDeserializer;

    @Nullable
    private final TypeDeserializer valueTypeDeserializer;

    private final Nulls contentNulls;

    EclipseLongObjectMapDeserializer(JavaType mapType) {
        this(mapType, mapType.containedTypeOrUnknown(0), null, null, Nulls.DEFAULT);
    }

    private EclipseLongObjectMapDeserializer(
            JavaType mapType,
            JavaType valueType,
            @Nullable JsonDeserializer<Object> valueDeserializer,
            @Nullable TypeDeserializer valueTypeDeserializer,
            Nulls contentNulls) {
        super(mapType);
        this.valueType = valueType;
        this.valueDeserializer = valueDeserializer;
        this.valueTypeDeserializer = valueTypeDeserializer;
        this.contentNulls = contentNulls;
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext context, @Nullable BeanProperty property)
            throws JsonMappingException {
        final JsonDeserializer<Object> resolvedDeserializer =
                context.findContextualValueDeserializer(valueType, property);
        final TypeDeserializer typeDeserializer = context.getConfig().findTypeDeserializer(valueType);
        final TypeDeserializer resolvedTypeDeserializer =
                typeDeserializer == null ? null : typeDeserializer.forProperty(property);
        final Nulls resolvedNulls = property == null
                ? context.getConfig().getDefaultSetterInfo().getContentNulls()
                : property.getMetadata().getContentNulls();
        return new EclipseLongObjectMapDeserializer(
                getValueType(), valueType, resolvedDeserializer, resolvedTypeDeserializer, resolvedNulls);
    }

    @Override
    public Boolean supportsUpdate(DeserializationConfig config) {
        return Boolean.TRUE;
    }

    @Override
    public EclipseLongObjectConcurrentHashMap<@Nullable Object> deserialize(
            JsonParser parser, DeserializationContext context) throws IOException {
        return deserialize(parser, context, new EclipseLongObjectConcurrentHashMap<@Nullable Object>());
    }

    @Override
    public EclipseLongObjectConcurrentHashMap<@Nullable Object> deserialize(
            JsonParser parser, DeserializationContext context,
            EclipseLongObjectConcurrentHashMap<@Nullable Object> intoValue) throws IOException {
        if (isAtEntries(parser)) {
            readEntries(parser, context, intoValue);
        } else {
            intoValue.putAll(unexpectedToken(parser, context));
        }
        return intoValue;
    }

    @Override
    public Object deserializeWithType(
            JsonParser parser, DeserializationContext context, TypeDeserializer typeDeserializer)
            throws IOException {
        return typeDeserializer.deserializeTypedFromObject(parser, context);
    }

    /**
     * Moves from the start of the object to its first field name, or its end when it is empty, and says whether the
     * parser stands there. A parser that is already on a field name or on the end of the object, as it is when a
     * type id was read first, is left where it is.
     */
    private static boolean isAtEntries(JsonParser parser) throws IOException {
        JsonToken token = parser.currentToken();
        if (token == JsonToken.START_OBJECT) {
            token = parser.nextToken();
        }
        return token == JsonToken.FIELD_NAME || token == JsonToken.END_OBJECT;
    }

    private void readEntries(
            JsonParser parser, DeserializationContext context,
            EclipseLongObjectConcurrentHashMap<@Nullable Object> map) throws IOException {
        while (parser.currentToken() == JsonToken.FIELD_NAME) {
            final long key = NumberKeys.parseLong(context, parser.currentName());
            parser.nextToken();
            readEntry(parser, context, map, key);
            parser.nextToken();
        }
    }

    private void readEntry(
            JsonParser parser, DeserializationContext context,
            EclipseLongObjectConcurrentHashMap<@Nullable Object> map, long key) throws IOException {
        final boolean isNull = parser.currentToken() == JsonToken.VALUE_NULL;
        if (isNull && contentNulls == Nulls.SKIP) {
            return;
        }
        map.put(key, isNull ? valueOfNull(context, key) : readValue(parser, context));
    }

    private Object readValue(JsonParser parser, DeserializationContext context) throws IOException {
        if (valueTypeDeserializer == null) {
            return resolvedValueDeserializer().deserialize(parser, context);
        }
        return resolvedValueDeserializer().deserializeWithType(parser, context, valueTypeDeserializer);
    }

    @Nullable
    private Object valueOfNull(DeserializationContext context, long key) throws IOException {
        if (contentNulls == Nulls.AS_EMPTY) {
            return resolvedValueDeserializer().getEmptyValue(context);
        }
        if (contentNulls == Nulls.FAIL) {
            return context.reportInputMismatch(
                    this, "Null value for key %d of %s: the content nulls setting is FAIL", key, getValueType(context));
        }
        return resolvedValueDeserializer().getNullValue(context);
    }

    /**
     * Returns the deserializer of the values. It is set by {@link #createContextual}, which Jackson calls before the
     * first use, so a missing one means that the deserializer was used without it.
     */
    private JsonDeserializer<Object> resolvedValueDeserializer() {
        if (valueDeserializer == null) {
            throw new IllegalStateException(
                    "The deserializer of the values of " + getValueType() + " was used before createContextual");
        }
        return valueDeserializer;
    }

    /**
     * Gives the problem handlers of the context a chance to supply a map for a token that cannot start one. The
     * context checks that a replacement is of the handled type and throws when there is none; a map of any other
     * type argument is the same object at run time, which is why the replacement can be returned as that type.
     */
    private EclipseLongObjectConcurrentHashMap<@Nullable Object> unexpectedToken(
            JsonParser parser, DeserializationContext context) throws IOException {
        final Object replacement = context.handleUnexpectedToken(getValueType(context), parser);
        // The type argument is erased: the replacement is checked to be this map class and cannot be checked further.
        @SuppressWarnings("unchecked") final EclipseLongObjectConcurrentHashMap<@Nullable Object> map =
                (EclipseLongObjectConcurrentHashMap<@Nullable Object>) replacement;
        return map;
    }
}
