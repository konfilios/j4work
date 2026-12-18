// Generated; do not edit by hand.

package org.j4work.collections.eclipse.jackson2;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import java.io.IOException;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongLongConcurrentHashMap;

/**
 * Reads a JSON object into an {@link EclipseLongLongConcurrentHashMap}: each field name is parsed as the key and
 * each value is read as a {@code long}, exactly as a field of type {@code long} would be (so the mapper's
 * coercion settings apply). A key that occurs twice, also as two names that parse to the same number such as
 * {@code "1"} and {@code "01"}, keeps the last value, as the {@code put} of the map does.
 *
 * <p>When an existing map is updated, the entries are put straight into it.
 */
class EclipseLongLongMapDeserializer extends StdDeserializer<EclipseLongLongConcurrentHashMap> {

    EclipseLongLongMapDeserializer(JavaType mapType) {
        super(mapType);
    }

    @Override
    public Boolean supportsUpdate(DeserializationConfig config) {
        return Boolean.TRUE;
    }

    @Override
    public EclipseLongLongConcurrentHashMap deserialize(JsonParser parser, DeserializationContext context)
            throws IOException {
        return deserialize(parser, context, new EclipseLongLongConcurrentHashMap());
    }

    @Override
    public EclipseLongLongConcurrentHashMap deserialize(
            JsonParser parser, DeserializationContext context, EclipseLongLongConcurrentHashMap intoValue)
            throws IOException {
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
            JsonParser parser, DeserializationContext context, EclipseLongLongConcurrentHashMap map)
            throws IOException {
        while (parser.currentToken() == JsonToken.FIELD_NAME) {
            final long key = NumberKeys.parseLong(context, parser.currentName());
            parser.nextToken();
            map.put(key, _parseLongPrimitive(parser, context));
            parser.nextToken();
        }
    }

    /**
     * Gives the problem handlers of the context a chance to supply a map for a token that cannot start one. The
     * context checks that a replacement is of the handled type and throws when there is none, which is why the
     * replacement can be returned as that type.
     */
    private EclipseLongLongConcurrentHashMap unexpectedToken(JsonParser parser, DeserializationContext context)
            throws IOException {
        final Object replacement = context.handleUnexpectedToken(getValueType(context), parser);
        return (EclipseLongLongConcurrentHashMap) replacement;
    }
}
