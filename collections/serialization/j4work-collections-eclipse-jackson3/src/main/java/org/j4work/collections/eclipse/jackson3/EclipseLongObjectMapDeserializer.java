// Generated; do not edit by hand.

package org.j4work.collections.eclipse.jackson3;

import com.fasterxml.jackson.annotation.Nulls;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.DeserializationConfig;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.jsontype.TypeDeserializer;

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
        extends StdDeserializer<EclipseLongObjectConcurrentHashMap<@Nullable Object>> {

    private final JavaType valueType;

    @Nullable
    private final ValueDeserializer<Object> valueDeserializer;

    @Nullable
    private final TypeDeserializer valueTypeDeserializer;

    private final Nulls contentNulls;

    EclipseLongObjectMapDeserializer(JavaType mapType) {
        this(mapType, mapType.containedTypeOrUnknown(0), null, null, Nulls.DEFAULT);
    }

    private EclipseLongObjectMapDeserializer(
            JavaType mapType,
            JavaType valueType,
            @Nullable ValueDeserializer<Object> valueDeserializer,
            @Nullable TypeDeserializer valueTypeDeserializer,
            Nulls contentNulls) {
        super(mapType);
        this.valueType = valueType;
        this.valueDeserializer = valueDeserializer;
        this.valueTypeDeserializer = valueTypeDeserializer;
        this.contentNulls = contentNulls;
    }

    @Override
    public ValueDeserializer<?> createContextual(DeserializationContext context, @Nullable BeanProperty property) {
        final ValueDeserializer<Object> resolvedDeserializer =
                context.findContextualValueDeserializer(valueType, property);
        final TypeDeserializer typeDeserializer = context.findTypeDeserializer(valueType);
        final TypeDeserializer resolvedTypeDeserializer =
                typeDeserializer == null ? null : typeDeserializer.forProperty(property);
        final Nulls resolvedNulls = property == null
                ? context.getConfig().getDefaultNullHandling().getContentNulls()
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
            JsonParser parser, DeserializationContext context) throws JacksonException {
        return deserialize(parser, context, new EclipseLongObjectConcurrentHashMap<@Nullable Object>());
    }

    @Override
    public EclipseLongObjectConcurrentHashMap<@Nullable Object> deserialize(
            JsonParser parser, DeserializationContext context,
            EclipseLongObjectConcurrentHashMap<@Nullable Object> intoValue) throws JacksonException {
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
            throws JacksonException {
        return typeDeserializer.deserializeTypedFromObject(parser, context);
    }

    /**
     * Moves from the start of the object to its first field name, or its end when it is empty, and says whether the
     * parser stands there. A parser that is already on a field name or on the end of the object, as it is when a
     * type id was read first, is left where it is.
     */
    private static boolean isAtEntries(JsonParser parser) throws JacksonException {
        JsonToken token = parser.currentToken();
        if (token == JsonToken.START_OBJECT) {
            token = parser.nextToken();
        }
        return token == JsonToken.PROPERTY_NAME || token == JsonToken.END_OBJECT;
    }

    private void readEntries(
            JsonParser parser, DeserializationContext context,
            EclipseLongObjectConcurrentHashMap<@Nullable Object> map) throws JacksonException {
        while (parser.currentToken() == JsonToken.PROPERTY_NAME) {
            final long key = NumberKeys.parseLong(context, parser.currentName());
            parser.nextToken();
            readEntry(parser, context, map, key);
            parser.nextToken();
        }
    }

    private void readEntry(
            JsonParser parser, DeserializationContext context,
            EclipseLongObjectConcurrentHashMap<@Nullable Object> map, long key) throws JacksonException {
        final boolean isNull = parser.currentToken() == JsonToken.VALUE_NULL;
        if (isNull && contentNulls == Nulls.SKIP) {
            return;
        }
        map.put(key, isNull ? valueOfNull(context, key) : readValue(parser, context));
    }

    private Object readValue(JsonParser parser, DeserializationContext context) throws JacksonException {
        if (valueTypeDeserializer == null) {
            return resolvedValueDeserializer().deserialize(parser, context);
        }
        return resolvedValueDeserializer().deserializeWithType(parser, context, valueTypeDeserializer);
    }

    @Nullable
    private Object valueOfNull(DeserializationContext context, long key) throws JacksonException {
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
    private ValueDeserializer<Object> resolvedValueDeserializer() {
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
            JsonParser parser, DeserializationContext context) throws JacksonException {
        final Object replacement = context.handleUnexpectedToken(getValueType(context), parser);
        // The type argument is erased: the replacement is checked to be this map class and cannot be checked further.
        @SuppressWarnings("unchecked") final EclipseLongObjectConcurrentHashMap<@Nullable Object> map =
                (EclipseLongObjectConcurrentHashMap<@Nullable Object>) replacement;
        return map;
    }
}
