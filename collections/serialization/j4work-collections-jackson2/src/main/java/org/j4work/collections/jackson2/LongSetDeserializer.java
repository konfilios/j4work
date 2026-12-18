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
import org.j4work.collections.primitive.set.LongSet;

/**
 * Reads a JSON array into an {@link LongSet}: each element is read as an {@code long}, exactly as a field of type
 * {@code long} would be (so the mapper's coercion settings apply). The set that is constructed comes from the supplier
 * given at construction. An element that occurs twice is accepted, because nothing is lost by it.
 *
 * <p>When an existing set is updated, the input is read into a fresh set and then added to the existing one.
 */
class LongSetDeserializer extends StdDeserializer<LongSet> {

    private final Supplier<? extends LongSet> factory;

    LongSetDeserializer(JavaType setType, Supplier<? extends LongSet> factory) {
        super(setType);
        this.factory = factory;
    }

    @Override
    public Boolean supportsUpdate(DeserializationConfig config) {
        return Boolean.TRUE;
    }

    @Override
    public LongSet deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        if (!parser.isExpectedStartArrayToken()) {
            return unexpectedToken(parser, context);
        }
        final LongSet set = factory.get();
        while (parser.nextToken() != JsonToken.END_ARRAY) {
            set.add(_parseLongPrimitive(parser, context));
        }
        return set;
    }

    @Override
    public LongSet deserialize(JsonParser parser, DeserializationContext context, LongSet intoValue)
            throws IOException {
        final LongSet read = deserialize(parser, context);
        intoValue.addAll(read);
        return intoValue;
    }

    @Override
    public Object deserializeWithType(
            JsonParser parser, DeserializationContext context, TypeDeserializer typeDeserializer)
            throws IOException {
        return typeDeserializer.deserializeTypedFromArray(parser, context);
    }

    /**
     * Gives the problem handlers of the context a chance to supply a set for a token that cannot start one. The
     * context checks that a replacement is of the handled type and throws when there is none, which is why the
     * replacement can be returned as that type.
     */
    private LongSet unexpectedToken(JsonParser parser, DeserializationContext context) throws IOException {
        final Object replacement = context.handleUnexpectedToken(getValueType(context), parser);
        return (LongSet) replacement;
    }
}
