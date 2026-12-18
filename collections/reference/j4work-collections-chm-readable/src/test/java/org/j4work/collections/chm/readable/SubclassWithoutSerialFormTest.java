package org.j4work.collections.chm.readable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectOutputStream;
import org.junit.jupiter.api.Test;

/**
 * A subclass of the plain map that declares no serial form of its own fails when it is written, with a
 * {@code NotSerializableException} whose message is the subclass's name, and not only when a stream is read back.
 */
class SubclassWithoutSerialFormTest {

    @Test
    void aPlainSubclassOfTheObjectObjectMapFailsAtWrite() throws IOException {
        try (ObjectOutputStream stream = new ObjectOutputStream(new ByteArrayOutputStream())) {
            final PlainObjectObjectMapSubclass subclassInstance = new PlainObjectObjectMapSubclass();
            final NotSerializableException failure =
                    assertThrows(NotSerializableException.class, () -> stream.writeObject(subclassInstance));
            assertEquals(PlainObjectObjectMapSubclass.class.getName(), failure.getMessage(),
                    "the message names the subclass");
        }
    }
}
