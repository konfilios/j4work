package org.j4work.collections.eclipse.jackson2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import java.io.Externalizable;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Gate: the only way a class of this module is {@link Serializable} is by inheriting it from Jackson's
 * {@code StdSerializer} or {@code StdDeserializer}, which implement it in Jackson 2. No class names
 * {@code Serializable} or {@code Externalizable} itself, none declares a {@code serialVersionUID} or a method of the
 * serial form, and the four hand-written classes are not serializable. The lint category {@code serial} is switched
 * off for the module because of that inheritance (see the lint policy); this test keeps it from hiding a serial form
 * that someone adds.
 */
class SerializableOnlyThroughJacksonTest {

    private static final int HAND_WRITTEN_CLASSES = 4;

    private static final int CLASSES_THROUGH_JACKSON = 20;

    private static final String SERIAL_VERSION_FIELD = "serialVersionUID";

    private static final Set<String> SERIAL_METHODS =
            Set.of("writeObject", "readObject", "readResolve", "writeReplace");

    @Test
    void aClassIsSerializableOnlyByInheritanceFromTheJacksonBaseClasses() {
        final List<Class<?>> classes = MainClasses.all();
        final List<String> offenders = new ArrayList<>();
        int notSerializable = 0;
        int throughJackson = 0;
        for (final Class<?> type : classes) {
            offenders.addAll(ownSerialForm(type));
            if (!Serializable.class.isAssignableFrom(type)) {
                notSerializable++;
            } else if (StdSerializer.class.isAssignableFrom(type) || StdDeserializer.class.isAssignableFrom(type)) {
                throughJackson++;
            } else {
                offenders.add(type.getName() + " is serializable but not through a Jackson base class");
            }
        }
        assertEquals(List.of(), offenders, "serial forms of the module");
        assertEquals(HAND_WRITTEN_CLASSES, notSerializable, "the hand-written classes are not serializable");
        assertEquals(CLASSES_THROUGH_JACKSON, throughJackson, "the classes that are serializable through Jackson");
    }

    private static List<String> ownSerialForm(Class<?> type) {
        final List<String> found = new ArrayList<>();
        for (final Class<?> declared : type.getInterfaces()) {
            if (declared == Serializable.class || declared == Externalizable.class) {
                found.add(type.getName() + " names " + declared.getName() + " itself");
            }
        }
        if (Arrays.stream(type.getDeclaredFields()).anyMatch(field -> field.getName().equals(SERIAL_VERSION_FIELD))) {
            found.add(type.getName() + " declares " + SERIAL_VERSION_FIELD);
        }
        Arrays.stream(type.getDeclaredMethods())
                .filter(method -> SERIAL_METHODS.contains(method.getName()))
                .forEach(method -> found.add(type.getName() + " declares " + method.getName()));
        return found;
    }
}
