package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * The run id rule: kind, a hyphen, twelve digits of the SHA-256 of the body as {@code MiniJson} writes it. The digits
 * below were computed outside the code under test, over the exact text the body is written as.
 */
class RunIdsTest {

    private static Map<String, Object> body(long number) {
        final Map<String, Object> body = new LinkedHashMap<>();
        body.put("schema", "s");
        body.put("n", number);
        return body;
    }

    @Test
    void theBodyIsWrittenTheWayTheDigitsWereComputed() {
        assertEquals("{\n  \"schema\": \"s\",\n  \"n\": 1\n}\n", MiniJson.write(body(1)));
    }

    @Test
    void theIdIsTheKindAHyphenAndTwelveDigitsOfTheSha256OfTheWrittenBody() {
        assertEquals("time-4448b9f3fc2d", RunIds.of("time", body(1)));
        assertEquals("space-4448b9f3fc2d", RunIds.of("space", body(1)));
        assertEquals("footprint-4448b9f3fc2d", RunIds.of("footprint", body(1)));
        assertEquals("narrowing-4448b9f3fc2d", RunIds.of("narrowing", body(1)));
    }

    @Test
    void aChangedBodyChangesTheDigits() {
        assertEquals("time-323ef190e130", RunIds.of("time", body(2)));
        assertNotEquals(RunIds.of("time", body(1)), RunIds.of("time", body(2)), "negative control");
    }

    @Test
    void theOrderOfTheFieldsIsPartOfTheBody() {
        final Map<String, Object> reversed = new LinkedHashMap<>();
        reversed.put("n", 1L);
        reversed.put("schema", "s");
        assertNotEquals(RunIds.of("time", body(1)), RunIds.of("time", reversed));
    }
}
