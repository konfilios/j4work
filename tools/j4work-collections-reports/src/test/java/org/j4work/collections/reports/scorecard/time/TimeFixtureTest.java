package org.j4work.collections.reports.scorecard.time;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.reports.RepositoryRoot;
import org.j4work.collections.measurement.format.TimeRawFile;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TimeFixtureTest {

    @Test
    void theCommittedFixtureEqualsItsRegeneration(@TempDir Path directory) throws IOException {
        TimeFixture.write(directory);

        try (Stream<Path> files = Files.list(TimeFixture.COMMITTED)) {
            assertEquals(TimeFixture.segmentIds().size(), files.count());
        }
        for (final String id : TimeFixture.segmentIds()) {
            assertEquals(Files.readString(directory.resolve(id + ".jsonl")),
                    Files.readString(TimeFixture.COMMITTED.resolve(id + ".jsonl")),
                    id + " differs from TimeFixture: regenerate with TimeFixture <directory>");
        }
    }

    @Test
    void everyFixtureFileSaysInItsHeaderThatItsNumbersAreInvented() throws IOException {
        for (final String id : TimeFixture.segmentIds()) {
            final TimeRawFile.Contents contents = TimeRawFile.read(TimeFixture.COMMITTED.resolve(id + ".jsonl"));

            assertEquals(Boolean.TRUE, contents.header().get("invented"), id);
            assertEquals(TimeFixture.MARKER, contents.header().get("note"), id);
        }
    }

    @Test
    void noPageOrDataFileUnderDocsCarriesTheInventedMarker() throws IOException {
        for (final Path directory : List.of(RepositoryRoot.resolve("docs"), RepositoryRoot.resolve("data"))) {
            try (Stream<Path> files = Files.walk(directory)) {
                for (final Path file : files.filter(Files::isRegularFile).toList()) {
                    final String name = file.getFileName().toString();
                    if (name.endsWith(".md") || name.endsWith(".json") || name.endsWith(".svg")
                            || name.endsWith(".jsonl")) {
                        assertFalse(Files.readString(file, StandardCharsets.UTF_8).contains(TimeFixture.MARKER),
                                file + " holds invented data");
                    }
                }
            }
            assertTrue(Files.isDirectory(directory));
        }
    }
}
