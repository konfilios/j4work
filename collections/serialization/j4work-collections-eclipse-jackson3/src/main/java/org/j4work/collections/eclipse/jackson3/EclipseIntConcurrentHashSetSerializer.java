// Generated; do not edit by hand.

package org.j4work.collections.eclipse.jackson3;

import org.j4work.collections.chm.eclipse.primitive.set.EclipseIntConcurrentHashSet;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonToken;
import tools.jackson.core.type.WritableTypeId;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.jsontype.TypeSerializer;
import tools.jackson.databind.ser.std.StdSerializer;

/**
 * Writes an {@link EclipseIntConcurrentHashSet} as a JSON array of numbers. The elements are visited with the set's
 * own {@code each}, so a set that is being changed is written as a weakly consistent view, and nothing is boxed. A
 * subclass of the set is written the same way.
 */
class EclipseIntConcurrentHashSetSerializer extends StdSerializer<EclipseIntConcurrentHashSet> {

    EclipseIntConcurrentHashSetSerializer() {
        super(EclipseIntConcurrentHashSet.class);
    }

    @Override
    public void serialize(EclipseIntConcurrentHashSet value, JsonGenerator generator, SerializationContext context)
            throws JacksonException {
        generator.writeStartArray(value);
        writeElements(value, generator);
        generator.writeEndArray();
    }

    @Override
    public void serializeWithType(
            EclipseIntConcurrentHashSet value, JsonGenerator generator, SerializationContext context,
            TypeSerializer typeSerializer) throws JacksonException {
        generator.assignCurrentValue(value);
        final WritableTypeId typeId = typeSerializer.writeTypePrefix(
                generator, context, typeSerializer.typeId(value, JsonToken.START_ARRAY));
        writeElements(value, generator);
        typeSerializer.writeTypeSuffix(generator, context, typeId);
    }

    @Override
    public boolean isEmpty(SerializationContext context, EclipseIntConcurrentHashSet value) {
        return value.isEmpty();
    }

    private static void writeElements(EclipseIntConcurrentHashSet value, JsonGenerator generator)
            throws JacksonException {
        value.each(element -> generator.writeNumber(element));
    }
}
