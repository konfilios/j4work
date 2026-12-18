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
import org.j4work.collections.chm.eclipse.primitive.set.EclipseLongConcurrentHashSet;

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
            throws IOException {
        return deserialize(parser, context, new EclipseLongConcurrentHashSet());
    }

    @Override
    public EclipseLongConcurrentHashSet deserialize(
            JsonParser parser, DeserializationContext context, EclipseLongConcurrentHashSet intoValue)
            throws IOException {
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
            throws IOException {
        return typeDeserializer.deserializeTypedFromArray(parser, context);
    }

    /**
     * Gives the problem handlers of the context a chance to supply a set for a token that cannot start one. The
     * context checks that a replacement is of the handled type and throws when there is none, which is why the
     * replacement can be returned as that type.
     */
    private EclipseLongConcurrentHashSet unexpectedToken(JsonParser parser, DeserializationContext context)
            throws IOException {
        final Object replacement = context.handleUnexpectedToken(getValueType(context), parser);
        return (EclipseLongConcurrentHashSet) replacement;
    }
}
