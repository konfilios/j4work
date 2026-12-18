// Generated; do not edit by hand.

package org.j4work.collections.eclipse.jackson2;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.type.WritableTypeId;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongDoubleConcurrentHashMap;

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
            EclipseLongDoubleConcurrentHashMap value, JsonGenerator generator, SerializerProvider context)
            throws IOException {
        generator.writeStartObject(value);
        writeEntries(value, generator);
        generator.writeEndObject();
    }

    @Override
    public void serializeWithType(
            EclipseLongDoubleConcurrentHashMap value, JsonGenerator generator, SerializerProvider context,
            TypeSerializer typeSerializer) throws IOException {
        final WritableTypeId typeId =
                typeSerializer.writeTypePrefix(generator, typeSerializer.typeId(value, JsonToken.START_OBJECT));
        writeEntries(value, generator);
        typeSerializer.writeTypeSuffix(generator, typeId);
    }

    @Override
    public boolean isEmpty(SerializerProvider context, EclipseLongDoubleConcurrentHashMap value) {
        return value.isEmpty();
    }

    /**
     * Writes every entry. The map's {@code forEachKeyValue} takes an action that cannot throw a checked exception, so
     * a failure of the generator leaves the action as an {@code UncheckedIOException} and is thrown again here as the
     * {@code IOException} that it wraps.
     */
    private static void writeEntries(EclipseLongDoubleConcurrentHashMap value, JsonGenerator generator)
            throws IOException {
        try {
            value.forEachKeyValue((key, number) -> writeEntry(generator, key, number));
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
