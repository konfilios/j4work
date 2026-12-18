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
import org.j4work.collections.chm.eclipse.primitive.set.EclipseLongConcurrentHashSet;

/**
 * Writes an {@link EclipseLongConcurrentHashSet} as a JSON array of numbers. The elements are visited with the set's
 * own {@code each}, so a set that is being changed is written as a weakly consistent view, and nothing is boxed. A
 * subclass of the set is written the same way.
 */
class EclipseLongConcurrentHashSetSerializer extends StdSerializer<EclipseLongConcurrentHashSet> {

    EclipseLongConcurrentHashSetSerializer() {
        super(EclipseLongConcurrentHashSet.class);
    }

    @Override
    public void serialize(EclipseLongConcurrentHashSet value, JsonGenerator generator, SerializerProvider context)
            throws IOException {
        generator.writeStartArray(value);
        writeElements(value, generator);
        generator.writeEndArray();
    }

    @Override
    public void serializeWithType(
            EclipseLongConcurrentHashSet value, JsonGenerator generator, SerializerProvider context,
            TypeSerializer typeSerializer) throws IOException {
        generator.assignCurrentValue(value);
        final WritableTypeId typeId =
                typeSerializer.writeTypePrefix(generator, typeSerializer.typeId(value, JsonToken.START_ARRAY));
        writeElements(value, generator);
        typeSerializer.writeTypeSuffix(generator, typeId);
    }

    @Override
    public boolean isEmpty(SerializerProvider context, EclipseLongConcurrentHashSet value) {
        return value.isEmpty();
    }

    /**
     * Writes every element. The set's {@code each} takes an action that cannot throw a checked exception, so a failure
     * of the generator leaves the action as an {@code UncheckedIOException} and is thrown again here as the
     * {@code IOException} that it wraps.
     */
    private static void writeElements(EclipseLongConcurrentHashSet value, JsonGenerator generator)
            throws IOException {
        try {
            value.each(element -> writeElement(generator, element));
        } catch (UncheckedIOException exception) {
            throw exception.getCause();
        }
    }

    private static void writeElement(JsonGenerator generator, long element) {
        try {
            generator.writeNumber(element);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
