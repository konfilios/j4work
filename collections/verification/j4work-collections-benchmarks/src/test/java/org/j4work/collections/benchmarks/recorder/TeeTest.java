package org.j4work.collections.benchmarks.recorder;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class TeeTest {

    @Test
    void everythingWrittenReachesBothStreams() {
        final ByteArrayOutputStream first = new ByteArrayOutputStream();
        final ByteArrayOutputStream second = new ByteArrayOutputStream();
        final PrintStream tee = new PrintStream(new Tee(first, second), true, StandardCharsets.UTF_8);

        tee.println("cell 1");
        tee.write(new byte[] {'x', 'y', 'z'}, 1, 2);

        assertEquals("cell 1\nyz", first.toString(StandardCharsets.UTF_8).replace("\r", ""));
        assertEquals(first.toString(StandardCharsets.UTF_8), second.toString(StandardCharsets.UTF_8));
    }
}
