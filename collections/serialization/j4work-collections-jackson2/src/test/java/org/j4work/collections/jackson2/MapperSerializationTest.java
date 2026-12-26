package org.j4work.collections.jackson2;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectOutputStream;
import org.junit.jupiter.api.Test;

/**
 * Pins what happens when a Jackson 2 mapper that has {@link J4workCollectionsModule} registered is written to
 * an {@link ObjectOutputStream}. Jackson 2's mapper is serializable; writing the mapper with this module fails with a
 * {@link NotSerializableException} that names {@code J4workSortedCollectionsDeserializers}, the class of the first of
 * the module's deserializer lookups that the mapper holds. A mapper with this module cannot be written, so reading one
 * back is never reached.
 */
class MapperSerializationTest {

    @Test
    void aMapperWithTheModuleCannotBeWrittenToAnObjectOutputStream() throws IOException {
        final JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsModule()).build();
        try (ObjectOutputStream out = new ObjectOutputStream(new ByteArrayOutputStream())) {
            final NotSerializableException thrown = assertThrows(NotSerializableException.class,
                    () -> out.writeObject(mapper));
            assertEquals("org.j4work.collections.jackson2.J4workSortedCollectionsDeserializers",
                    thrown.getMessage());
        }
    }
}
