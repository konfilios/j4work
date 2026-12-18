package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TimeRawFileTest {

    private static Map<String, Object> header() {
        final Map<String, Object> header = new LinkedHashMap<>();
        header.put("schema", "j4work-collections-time-raw-1");
        header.put("segment", "maps-object-lookup-t1");
        header.put("forks", 2L);
        header.put("jvmArgs", "-Xmx3g");
        header.put("commit", "abc123");
        header.put("warmup", "3x1s");
        header.put("measurement", "5x1s");
        header.put("cellCount", 3L);
        return header;
    }

    private static TimeCellResult ok(String cell, double score) {
        return TimeCellResult.measured(cell, score, 0.5, List.of(score - 1, score + 1), 10);
    }

    @Test
    void aWrittenFileReadsBackWithItsHeaderCellsAndEndLine(@TempDir Path directory) throws IOException {
        final Path file = directory.resolve("segment.jsonl");
        try (TimeRawFile.Writer writer = TimeRawFile.create(file, header())) {
            writer.append(ok("a|OBJECT|ONE|getHit|1", 12.5));
            writer.append(TimeCellResult.unmeasured("b|OBJECT|ONE|getHit|1", TimeCellResult.Status.FAILED, "boom"));
            writer.finish(Map.of("ok", 1L));
        }

        final TimeRawFile.Contents contents = TimeRawFile.read(file);

        assertEquals("maps-object-lookup-t1", contents.header().get("segment"));
        assertEquals(2, contents.cells().size());
        assertEquals(12.5, contents.cells().get(0).score());
        assertEquals(List.of(11.5, 13.5), contents.cells().get(0).forkScores());
        assertEquals(TimeCellResult.Status.FAILED, contents.cells().get(1).status());
        assertEquals("boom", contents.cells().get(1).reason());
        assertNotNull(contents.end());
        assertFalse(contents.tornTail());
        assertEquals(4, Files.readAllLines(file).size(), "one line per record, header and end included");
    }

    @Test
    void anExistingFileIsNeverOverwrittenByACreate(@TempDir Path directory) throws IOException {
        final Path file = directory.resolve("segment.jsonl");
        TimeRawFile.create(file, header()).close();

        assertThrows(FileAlreadyExistsException.class, () -> TimeRawFile.create(file, header()));
    }

    @Test
    void aKilledRunLeavesAValidPrefixAndAResumeKeepsWhatWasMeasuredAndRerunsFailures(@TempDir Path directory)
            throws IOException {
        final Path file = directory.resolve("segment.jsonl");
        try (TimeRawFile.Writer writer = TimeRawFile.create(file, header())) {
            writer.append(ok("a|OBJECT|ONE|getHit|1", 10));
            writer.append(TimeCellResult.unmeasured("b|OBJECT|ONE|getHit|1", TimeCellResult.Status.FAILED, "boom"));
            writer.append(TimeCellResult.unmeasured("c|OBJECT|ONE|getHit|1", TimeCellResult.Status.NOT_APPLICABLE,
                    "no"));
        }
        Files.writeString(file, "{\"cell\":\"d|OBJECT|ONE|getHit|1\",\"sta", StandardCharsets.UTF_8,
                java.nio.file.StandardOpenOption.APPEND);

        assertTrue(TimeRawFile.read(file).tornTail());
        try (TimeRawFile.Writer writer = TimeRawFile.resume(file, header())) {
            assertEquals(java.util.Set.of("a|OBJECT|ONE|getHit|1", "c|OBJECT|ONE|getHit|1"),
                    writer.existing().settledCells());
            writer.append(ok("b|OBJECT|ONE|getHit|1", 20));
            writer.finish(Map.of("ok", 2L));
        }

        final TimeRawFile.Contents contents = TimeRawFile.read(file);
        assertFalse(contents.tornTail());
        assertNotNull(contents.end());
        assertEquals(3, contents.cells().size());
        final TimeCellResult rerun = contents.cells().stream()
                .filter(cell -> cell.cell().startsWith("b|")).findFirst().orElseThrow();
        assertEquals(TimeCellResult.Status.OK, rerun.status(), "the later line replaces the failed one");
        assertEquals(10.0, contents.cells().stream().filter(cell -> cell.cell().startsWith("a|")).findFirst()
                .orElseThrow().score(), "a cell measured before the kill is untouched");
    }

    @Test
    void aResumeRefusesAFileOfAnotherSegmentConfigurationOrOneThatIsComplete(@TempDir Path directory)
            throws IOException {
        final Path file = directory.resolve("segment.jsonl");
        TimeRawFile.create(file, header()).close();
        final Map<String, Object> other = header();
        other.put("jvmArgs", "-Xmx1g");

        final IllegalStateException mixed = assertThrows(IllegalStateException.class,
                () -> TimeRawFile.resume(file, other));
        assertTrue(mixed.getMessage().contains("jvmArgs"), mixed.getMessage());

        try (TimeRawFile.Writer writer = TimeRawFile.resume(file, header())) {
            writer.finish(Map.of());
        }
        assertThrows(IllegalStateException.class, () -> TimeRawFile.resume(file, header()));
    }

    @Test
    void aResumeIgnoresSettleSecondsAndLoadBeforeWhetherTheFileHasThemOrNot(@TempDir Path directory)
            throws IOException {
        final Map<String, Object> started = header();
        started.put("settleSeconds", 35L);
        started.put("loadBefore", 0.8);
        final Path withField = directory.resolve("with.jsonl");
        TimeRawFile.create(withField, started).close();
        final Map<String, Object> now = header();
        now.put("settleSeconds", 0L);
        now.put("loadBefore", 0.2);
        try (TimeRawFile.Writer writer = TimeRawFile.resume(withField, now)) {
            writer.finish(Map.of());
        }
        assertEquals(35L, ((Number) TimeRawFile.read(withField).header().get("settleSeconds")).longValue(),
                "the header of the file stays as the first start wrote it");

        final Path without = directory.resolve("without.jsonl");
        TimeRawFile.create(without, header()).close();
        try (TimeRawFile.Writer writer = TimeRawFile.resume(without, now)) {
            writer.finish(Map.of());
        }
        assertFalse(TimeRawFile.read(without).header().containsKey("settleSeconds"));
    }

    @Test
    void aBrokenLineInTheMiddleIsAnErrorNamingTheLine(@TempDir Path directory) throws IOException {
        final Path file = directory.resolve("segment.jsonl");
        try (TimeRawFile.Writer writer = TimeRawFile.create(file, header())) {
            writer.append(ok("a|OBJECT|ONE|getHit|1", 10));
        }
        Files.writeString(file, "not json\n", StandardCharsets.UTF_8, java.nio.file.StandardOpenOption.APPEND);
        final IllegalArgumentException broken = assertThrows(IllegalArgumentException.class,
                () -> TimeRawFile.read(file));

        assertTrue(broken.getMessage().contains("line 3"), broken.getMessage());
    }

    @Test
    void anIncompleteFileHasNoEndLine(@TempDir Path directory) throws IOException {
        final Path file = directory.resolve("segment.jsonl");
        try (TimeRawFile.Writer writer = TimeRawFile.create(file, header())) {
            writer.append(ok("a|OBJECT|ONE|getHit|1", 10));
        }

        assertNull(TimeRawFile.read(file).end());
    }
}
