// Generated; do not edit by hand.

package org.j4work.collections.jackson3;

import java.util.function.Supplier;
import org.j4work.collections.primitive.set.IntSet;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationConfig;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.jsontype.TypeDeserializer;

/**
 * Reads a JSON array into an {@link IntSet}: each element is read as an {@code int}, exactly as a field of type
 * {@code int} would be (so the mapper's coercion settings apply). The set that is constructed comes from the supplier
 * given at construction. An element that occurs twice is accepted, because nothing is lost by it.
 *
 * <p>When an existing set is updated, the input is read into a fresh set and then added to the existing one.
 */
class IntSetDeserializer extends StdDeserializer<IntSet> {

    private final Supplier<? extends IntSet> factory;

    IntSetDeserializer(JavaType setType, Supplier<? extends IntSet> factory) {
        super(setType);
        this.factory = factory;
    }

    @Override
    public Boolean supportsUpdate(DeserializationConfig config) {
        return Boolean.TRUE;
    }

    @Override
    public IntSet deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        if (!parser.isExpectedStartArrayToken()) {
            return unexpectedToken(parser, context);
        }
        final IntSet set = factory.get();
        while (parser.nextToken() != JsonToken.END_ARRAY) {
            set.add(_parseIntPrimitive(parser, context));
        }
        return set;
    }

    @Override
    public IntSet deserialize(JsonParser parser, DeserializationContext context, IntSet intoValue)
            throws JacksonException {
        final IntSet read = deserialize(parser, context);
        intoValue.addAll(read);
        return intoValue;
    }

    @Override
    public Object deserializeWithType(
            JsonParser parser, DeserializationContext context, TypeDeserializer typeDeserializer)
            throws JacksonException {
        return typeDeserializer.deserializeTypedFromArray(parser, context);
    }

    /**
     * Gives the problem handlers of the context a chance to supply a set for a token that cannot start one. The
     * context checks that a replacement is of the handled type and throws when there is none, which is why the
     * replacement can be returned as that type.
     */
    private IntSet unexpectedToken(JsonParser parser, DeserializationContext context) throws JacksonException {
        final Object replacement = context.handleUnexpectedToken(getValueType(context), parser);
        return (IntSet) replacement;
    }
}
