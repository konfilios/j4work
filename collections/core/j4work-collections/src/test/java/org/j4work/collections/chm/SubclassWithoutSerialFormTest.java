package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectOutputStream;
import org.j4work.collections.chm.extension.PlainObjectSetSubclass;
import org.j4work.collections.chm.extension.PlainViewlessMapSubclass;
import org.junit.jupiter.api.Test;

/**
 * A subclass of a published generic class that declares no serial form of its own fails when it is written, with a
 * {@code NotSerializableException} whose message is the subclass's name, and not only when a stream is read back.
 */
class SubclassWithoutSerialFormTest {

    @Test
    void aPlainSubclassOfTheViewlessMapFailsAtWrite() throws IOException {
        assertFailsAtWriteNaming(new PlainViewlessMapSubclass(), PlainViewlessMapSubclass.class);
    }

    @Test
    void aPlainSubclassOfTheObjectSetFailsAtWrite() throws IOException {
        assertFailsAtWriteNaming(new PlainObjectSetSubclass(), PlainObjectSetSubclass.class);
    }

    private static void assertFailsAtWriteNaming(final Object subclassInstance, final Class<?> subclass)
            throws IOException {
        try (ObjectOutputStream stream = new ObjectOutputStream(new ByteArrayOutputStream())) {
            final NotSerializableException failure =
                    assertThrows(NotSerializableException.class, () -> stream.writeObject(subclassInstance));
            assertEquals(subclass.getName(), failure.getMessage(), "the message names the subclass");
        }
    }
}
