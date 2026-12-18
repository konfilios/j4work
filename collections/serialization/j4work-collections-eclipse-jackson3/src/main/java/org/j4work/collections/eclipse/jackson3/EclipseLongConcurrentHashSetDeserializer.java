// Generated; do not edit by hand.

package org.j4work.collections.eclipse.jackson3;

import org.j4work.collections.chm.eclipse.primitive.set.EclipseLongConcurrentHashSet;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationConfig;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.jsontype.TypeDeserializer;

/**
 * Reads a JSON array into an {@link EclipseLongConcurrentHashSet}: each element is read as an {@code long},
 * exactly as a field of type {@code long} would be (so the mapper's coercion settings apply). An element that
 * occurs twice is accepted, because nothing is lost by it.
 *
 * <p>When an existing set is updated, the elements are added straight to it.
 */
class EclipseLongConcurrentHashSetDeserializer extends StdDeserializer<EclipseLongConcurrentHashSet> {

    EclipseLongConcurrentHashSetDeserializer(JavaType setType) {
        super(setType);
    }

    @Override
    public Boolean supportsUpdate(DeserializationConfig config) {
        return Boolean.TRUE;
    }

    @Override
    public EclipseLongConcurrentHashSet deserialize(JsonParser parser, DeserializationContext context)
            throws JacksonException {
        return deserialize(parser, context, new EclipseLongConcurrentHashSet());
    }

    @Override
    public EclipseLongConcurrentHashSet deserialize(
            JsonParser parser, DeserializationContext context, EclipseLongConcurrentHashSet intoValue)
            throws JacksonException {
        if (!parser.isExpectedStartArrayToken()) {
            intoValue.addAll(unexpectedToken(parser, context));
            return intoValue;
        }
        while (parser.nextToken() != JsonToken.END_ARRAY) {
            intoValue.add(_parseLongPrimitive(parser, context));
        }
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
    private EclipseLongConcurrentHashSet unexpectedToken(JsonParser parser, DeserializationContext context)
            throws JacksonException {
        final Object replacement = context.handleUnexpectedToken(getValueType(context), parser);
        return (EclipseLongConcurrentHashSet) replacement;
    }
}
