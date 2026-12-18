// Generated; do not edit by hand.

package org.j4work.collections.jackson3;

import org.j4work.collections.primitive.set.LongSet;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonToken;
import tools.jackson.core.type.WritableTypeId;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.jsontype.TypeSerializer;
import tools.jackson.databind.ser.std.StdSerializer;

/**
 * Writes an {@link LongSet} as a JSON array of numbers. The elements are visited with the set's own {@code forEach},
 * so a set that is being changed is written as a weakly consistent view, and nothing is boxed.
 */
class LongSetSerializer extends StdSerializer<LongSet> {

    LongSetSerializer() {
        super(LongSet.class);
    }

    @Override
    public void serialize(LongSet value, JsonGenerator generator, SerializationContext context)
            throws JacksonException {
        generator.writeStartArray(value);
        writeElements(value, generator);
        generator.writeEndArray();
    }

    @Override
    public void serializeWithType(
            LongSet value, JsonGenerator generator, SerializationContext context, TypeSerializer typeSerializer)
            throws JacksonException {
        generator.assignCurrentValue(value);
        final WritableTypeId typeId = typeSerializer.writeTypePrefix(
                generator, context, typeSerializer.typeId(value, JsonToken.START_ARRAY));
        writeElements(value, generator);
        typeSerializer.writeTypeSuffix(generator, context, typeId);
    }

    @Override
    public boolean isEmpty(SerializationContext context, LongSet value) {
        return value.isEmpty();
    }

    private static void writeElements(LongSet value, JsonGenerator generator) throws JacksonException {
        value.forEach(element -> generator.writeNumber(element));
    }
}
