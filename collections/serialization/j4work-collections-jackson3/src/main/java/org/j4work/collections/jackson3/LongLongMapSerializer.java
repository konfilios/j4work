// Generated; do not edit by hand.

package org.j4work.collections.jackson3;

import org.j4work.collections.primitive.map.LongLongMap;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonToken;
import tools.jackson.core.type.WritableTypeId;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.jsontype.TypeSerializer;
import tools.jackson.databind.ser.std.StdSerializer;

/**
 * Writes an {@link LongLongMap} as a JSON object: the keys are the field names and the values are numbers. The
 * entries are visited with the map's own {@code forEach}, so a map that is being changed is written as a weakly
 * consistent view, and nothing is boxed.
 */
class LongLongMapSerializer extends StdSerializer<LongLongMap> {

    LongLongMapSerializer() {
        super(LongLongMap.class);
    }

    @Override
    public void serialize(LongLongMap value, JsonGenerator generator, SerializationContext context)
            throws JacksonException {
        generator.writeStartObject(value);
        writeEntries(value, generator);
        generator.writeEndObject();
    }

    @Override
    public void serializeWithType(
            LongLongMap value, JsonGenerator generator, SerializationContext context, TypeSerializer typeSerializer)
            throws JacksonException {
        final WritableTypeId typeId = typeSerializer.writeTypePrefix(
                generator, context, typeSerializer.typeId(value, JsonToken.START_OBJECT));
        writeEntries(value, generator);
        typeSerializer.writeTypeSuffix(generator, context, typeId);
    }

    @Override
    public boolean isEmpty(SerializationContext context, LongLongMap value) {
        return value.isEmpty();
    }

    private static void writeEntries(LongLongMap value, JsonGenerator generator) throws JacksonException {
        value.forEach((key, number) -> {
            generator.writePropertyId(key);
            generator.writeNumber(number);
        });
    }
}
