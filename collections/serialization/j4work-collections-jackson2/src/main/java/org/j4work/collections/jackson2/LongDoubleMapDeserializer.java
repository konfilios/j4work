// Generated; do not edit by hand.

package org.j4work.collections.jackson2;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import java.io.IOException;
import java.util.function.Supplier;
import org.j4work.collections.primitive.map.LongDoubleMap;

/**
 * Reads a JSON object into an {@link LongDoubleMap}: each field name is parsed as the key and each value is read as a
 * {@code double}, exactly as a field of type {@code double} would be (so the mapper's coercion settings apply). The map
 * that is constructed comes from the supplier given at construction. A key that occurs twice, also as two names that
 * parse to the same number such as {@code "1"} and {@code "01"}, is refused.
 *
 * <p>When an existing map is updated, the input is first read into a fresh map by the same rules, so that a duplicate
 * inside the input is refused, and then added to the existing map.
 */
class LongDoubleMapDeserializer extends StdDeserializer<LongDoubleMap> {

    private final Supplier<? extends LongDoubleMap> factory;

    LongDoubleMapDeserializer(JavaType mapType, Supplier<? extends LongDoubleMap> factory) {
        super(mapType);
        this.factory = factory;
    }

    @Override
    public Boolean supportsUpdate(DeserializationConfig config) {
        return Boolean.TRUE;
    }

    @Override
    public LongDoubleMap deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        if (!isAtEntries(parser)) {
            return unexpectedToken(parser, context);
        }
        final LongDoubleMap map = factory.get();
        readEntries(parser, context, map);
        return map;
    }

    @Override
    public LongDoubleMap deserialize(JsonParser parser, DeserializationContext context, LongDoubleMap intoValue)
            throws IOException {
        final LongDoubleMap read = deserialize(parser, context);
        intoValue.putAll(read);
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

    private void readEntries(JsonParser parser, DeserializationContext context, LongDoubleMap map)
            throws IOException {
        while (parser.currentToken() == JsonToken.FIELD_NAME) {
            final long key = NumberKeys.parseLong(context, parser.currentName());
            parser.nextToken();
            final double value = _parseDoublePrimitive(parser, context);
            if (!map.putIfAbsent(key, value)) {
                context.reportInputMismatch(
                        this, "Duplicate key %d in %s: a key may occur only once", key, getValueType(context));
            }
            parser.nextToken();
        }
    }

    /**
     * Gives the problem handlers of the context a chance to supply a map for a token that cannot start one. The
     * context checks that a replacement is of the handled type and throws when there is none, which is why the
     * replacement can be returned as that type.
     */
    private LongDoubleMap unexpectedToken(JsonParser parser, DeserializationContext context) throws IOException {
        final Object replacement = context.handleUnexpectedToken(getValueType(context), parser);
        return (LongDoubleMap) replacement;
    }
}
