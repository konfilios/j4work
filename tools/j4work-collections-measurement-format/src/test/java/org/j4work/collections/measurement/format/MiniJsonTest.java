package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MiniJsonTest {

    @Test
    void writtenDocumentParsesBackToTheSameValues() {
        final Map<String, Object> document = new LinkedHashMap<>();
        document.put("text", "quote \" backslash \\ tab \t newline \n");
        document.put("integer", 42L);
        document.put("flag", true);
        document.put("nothing", null);
        document.put("list", List.of(1L, 2L, List.of(3L)));
        document.put("nested", Map.of("inner", List.of("a", "b")));

        final Object parsed = MiniJson.parse(MiniJson.write(document));

        assertEquals(document, parsed);
    }

    @Test
    void keyOrderIsPreservedAcrossWriteAndParse() {
        final Map<String, Object> document = new LinkedHashMap<>();
        document.put("zebra", 1L);
        document.put("apple", 2L);
        document.put("mango", 3L);

        final Object parsed = MiniJson.parse(MiniJson.write(document));

        assertEquals(List.of("zebra", "apple", "mango"), List.copyOf(((Map<?, ?>) parsed).keySet()));
    }

    @Test
    void trailingTextIsRejectedWithItsOffset() {
        final IllegalArgumentException failure =
                assertThrows(IllegalArgumentException.class, () -> MiniJson.parse("{} garbage"));

        assertEquals("unexpected text after the JSON value at offset 3", failure.getMessage());
    }
}
