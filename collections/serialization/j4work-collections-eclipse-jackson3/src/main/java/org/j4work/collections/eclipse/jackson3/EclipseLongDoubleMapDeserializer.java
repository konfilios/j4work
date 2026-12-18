// Generated; do not edit by hand.

package org.j4work.collections.eclipse.jackson3;

import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongDoubleConcurrentHashMap;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationConfig;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.jsontype.TypeDeserializer;

/**
 * Reads a JSON object into an {@link EclipseLongDoubleConcurrentHashMap}: each field name is parsed as the key and
 * each value is read as a {@code double}, exactly as a field of type {@code double} would be (so the mapper's
 * coercion settings apply). A key that occurs twice, also as two names that parse to the same number such as
 * {@code "1"} and {@code "01"}, keeps the last value, as the {@code put} of the map does.
 *
 * <p>When an existing map is updated, the entries are put straight into it.
 */
class EclipseLongDoubleMapDeserializer extends StdDeserializer<EclipseLongDoubleConcurrentHashMap> {

    EclipseLongDoubleMapDeserializer(JavaType mapType) {
        super(mapType);
    }

    @Override
    public Boolean supportsUpdate(DeserializationConfig config) {
        return Boolean.TRUE;
    }

    @Override
    public EclipseLongDoubleConcurrentHashMap deserialize(JsonParser parser, DeserializationContext context)
            throws JacksonException {
        return deserialize(parser, context, new EclipseLongDoubleConcurrentHashMap());
    }

    @Override
    public EclipseLongDoubleConcurrentHashMap deserialize(
            JsonParser parser, DeserializationContext context, EclipseLongDoubleConcurrentHashMap intoValue)
            throws JacksonException {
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
            JsonParser parser, DeserializationContext context, EclipseLongDoubleConcurrentHashMap map)
            throws JacksonException {
        while (parser.currentToken() == JsonToken.PROPERTY_NAME) {
            final long key = NumberKeys.parseLong(context, parser.currentName());
            parser.nextToken();
            map.put(key, _parseDoublePrimitive(parser, context));
            parser.nextToken();
        }
    }

    /**
     * Gives the problem handlers of the context a chance to supply a map for a token that cannot start one. The
     * context checks that a replacement is of the handled type and throws when there is none, which is why the
     * replacement can be returned as that type.
     */
    private EclipseLongDoubleConcurrentHashMap unexpectedToken(JsonParser parser, DeserializationContext context)
            throws JacksonException {
        final Object replacement = context.handleUnexpectedToken(getValueType(context), parser);
        return (EclipseLongDoubleConcurrentHashMap) replacement;
    }
}
