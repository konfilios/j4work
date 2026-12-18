package org.j4work.collections.eclipse.jackson2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.eclipsecollections.EclipseCollectionsModule;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectOutputStream;
import org.junit.jupiter.api.Test;

/**
 * Pins what happens when a Jackson 2 mapper that has {@link J4workCollectionsEclipseModule} registered is written to
 * an {@link ObjectOutputStream}. Jackson 2's mapper is serializable; writing the mapper with this module fails with a
 * {@link NotSerializableException} that names {@code J4workCollectionsEclipseDeserializers}, the class of the
 * module's deserializer lookup that the mapper holds. A mapper with this module cannot be written, so reading one back
 * is never reached. The same holds for a mapper that has only Jackson's own Eclipse Collections module registered:
 * writing it fails with a {@link NotSerializableException} that names a class of that module's package, so this
 * module does as the module that it stands beside.
 */
class MapperSerializationTest {

    @Test
    void aMapperWithTheModuleCannotBeWrittenToAnObjectOutputStream() throws IOException {
        final JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsEclipseModule()).build();
        try (ObjectOutputStream out = new ObjectOutputStream(new ByteArrayOutputStream())) {
            final NotSerializableException thrown = assertThrows(NotSerializableException.class,
                    () -> out.writeObject(mapper));
            assertEquals("org.j4work.collections.eclipse.jackson2.J4workCollectionsEclipseDeserializers",
                    thrown.getMessage());
        }
    }

    @Test
    void aMapperWithOnlyJacksonsOwnEclipseModuleCannotBeWrittenEither() throws IOException {
        final JsonMapper mapper = JsonMapper.builder().addModule(new EclipseCollectionsModule()).build();
        try (ObjectOutputStream out = new ObjectOutputStream(new ByteArrayOutputStream())) {
            final NotSerializableException thrown = assertThrows(NotSerializableException.class,
                    () -> out.writeObject(mapper));
            assertTrue(thrown.getMessage().startsWith("com.fasterxml.jackson.datatype.eclipsecollections."),
                    thrown.getMessage());
        }
    }
}
