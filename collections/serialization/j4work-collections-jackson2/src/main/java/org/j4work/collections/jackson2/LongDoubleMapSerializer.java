// Generated; do not edit by hand.

package org.j4work.collections.jackson2;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.type.WritableTypeId;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.j4work.collections.primitive.map.LongDoubleMap;

/**
 * Writes an {@link LongDoubleMap} as a JSON object: the keys are the field names and the values are numbers. The
 * entries are visited with the map's own {@code forEach}, so a map that is being changed is written as a weakly
 * consistent view, and nothing is boxed.
 */
class LongDoubleMapSerializer extends StdSerializer<LongDoubleMap> {

    LongDoubleMapSerializer() {
        super(LongDoubleMap.class);
    }

    @Override
    public void serialize(LongDoubleMap value, JsonGenerator generator, SerializerProvider context)
            throws IOException {
        generator.writeStartObject(value);
        writeEntries(value, generator);
        generator.writeEndObject();
    }

    @Override
    public void serializeWithType(
            LongDoubleMap value, JsonGenerator generator, SerializerProvider context, TypeSerializer typeSerializer)
            throws IOException {
        final WritableTypeId typeId =
                typeSerializer.writeTypePrefix(generator, typeSerializer.typeId(value, JsonToken.START_OBJECT));
        writeEntries(value, generator);
        typeSerializer.writeTypeSuffix(generator, typeId);
    }

    @Override
    public boolean isEmpty(SerializerProvider context, LongDoubleMap value) {
        return value.isEmpty();
    }

    /**
     * Writes every entry. The map's {@code forEach} takes an action that cannot throw a checked exception, so a
     * failure of the generator leaves the action as an {@code UncheckedIOException} and is thrown again here as the
     * {@code IOException} that it wraps.
     */
    private static void writeEntries(LongDoubleMap value, JsonGenerator generator) throws IOException {
        try {
            value.forEach((key, number) -> writeEntry(generator, key, number));
        } catch (UncheckedIOException exception) {
            throw exception.getCause();
        }
    }

    private static void writeEntry(JsonGenerator generator, long key, double number) {
        try {
            generator.writeFieldId(key);
            generator.writeNumber(number);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
