// Generated; do not edit by hand.

package org.j4work.collections.eclipse.jackson3;

import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongDoubleConcurrentHashMap;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonToken;
import tools.jackson.core.type.WritableTypeId;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.jsontype.TypeSerializer;
import tools.jackson.databind.ser.std.StdSerializer;

/**
 * Writes an {@link EclipseLongDoubleConcurrentHashMap} as a JSON object: the keys are the field names and the values
 * are numbers. The entries are visited with the map's own {@code forEachKeyValue}, so a map that is being changed is
 * written as a weakly consistent view, and nothing is boxed. A subclass of the map is written the same way.
 */
class EclipseLongDoubleMapSerializer extends StdSerializer<EclipseLongDoubleConcurrentHashMap> {

    EclipseLongDoubleMapSerializer() {
        super(EclipseLongDoubleConcurrentHashMap.class);
    }

    @Override
    public void serialize(
            EclipseLongDoubleConcurrentHashMap value, JsonGenerator generator, SerializationContext context)
            throws JacksonException {
        generator.writeStartObject(value);
        writeEntries(value, generator);
        generator.writeEndObject();
    }

    @Override
    public void serializeWithType(
            EclipseLongDoubleConcurrentHashMap value, JsonGenerator generator, SerializationContext context,
            TypeSerializer typeSerializer) throws JacksonException {
        final WritableTypeId typeId = typeSerializer.writeTypePrefix(
                generator, context, typeSerializer.typeId(value, JsonToken.START_OBJECT));
        writeEntries(value, generator);
        typeSerializer.writeTypeSuffix(generator, context, typeId);
    }

    @Override
    public boolean isEmpty(SerializationContext context, EclipseLongDoubleConcurrentHashMap value) {
        return value.isEmpty();
    }

    private static void writeEntries(EclipseLongDoubleConcurrentHashMap value, JsonGenerator generator)
            throws JacksonException {
        value.forEachKeyValue((key, number) -> {
            generator.writePropertyId(key);
            generator.writeNumber(number);
        });
    }
}
