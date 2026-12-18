package org.j4work.collections.jackson2;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.junit.jupiter.api.Test;

/**
 * Documents what Jackson does with this library's own primitive maps WITHOUT the module, on which the design of the
 * module rests: they implement no JDK collection interface, so a plain mapper treats them as beans. A map is not
 * written as its entries, and a JSON object read into it either leaves it empty or is refused. Each assertion is
 * Jackson's behaviour, read from a run.
 */
class WithoutTheModuleTest {

    private static final int REFUSED = -1;

    private final JsonMapper plain = JsonMapper.builder().build();

    @Test
    void aPrimitiveMapIsNotWrittenAsItsEntriesWithAPlainMapper() throws IOException {
        final IntLongConcurrentHashMap map = new IntLongConcurrentHashMap();
        map.put(1, 10L);
        assertNotEquals("{\"1\":10}", plain.writeValueAsString(map));
    }

    @Test
    void aJsonObjectReadIntoAPrimitiveMapLeavesItEmptyOrIsRefused() {
        final int sizeAfterReading = sizeOrRefused("{\"1\":10,\"2\":20}");
        assertTrue(sizeAfterReading <= 0, "size after reading, or -1 when refused: " + sizeAfterReading);
    }

    private int sizeOrRefused(String json) {
        try {
            return plain.readValue(json, IntLongConcurrentHashMap.class).size();
        } catch (IOException refused) {
            return REFUSED;
        }
    }
}
