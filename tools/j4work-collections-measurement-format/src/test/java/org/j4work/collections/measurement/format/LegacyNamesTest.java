package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The old names of a recorded file read as the current ones; the current names and the file itself are unchanged.
 */
class LegacyNamesTest {

    // The old names below are the data of the test: they are what the recorded files contain. Never rename them.
    private static final String[][] OLD_TO_CURRENT = {
        {"io.github.konfilios.javakit.chm.ConcurrentHashTable", "org.j4work.collections.chm.ConcurrentHashTable"},
        {"io.github.konfilios.javakit.chm.HashNode[]", "org.j4work.collections.chm.HashNode[]"},
        {"javakit-bench/src/main/java/io/github/konfilios/javakit/bench/scorecard/Row.java",
            "j4work-collections-benchmarks/src/main/java/org/j4work/collections/benchmarks/scorecard/Row.java"},
        {"j4work-collections-bench/src/main/java/org/j4work/collections/bench/scorecard/Row.java",
            "j4work-collections-benchmarks/src/main/java/org/j4work/collections/benchmarks/scorecard/Row.java"},
        {"javakit-bench/src/main/java/io/github/konfilios/javakit/bench/scorecard/TimeCohort.java",
            "j4work-collections-benchmarks/src/main/java/org/j4work/collections/benchmarks/scorecard/TimeRowSet.java"},
        {"j4work-collections-bench/src/main/java/org/j4work/collections/bench/scorecard/RadarCohorts.java",
            "j4work-collections-benchmarks/src/main/java/org/j4work/collections/benchmarks/scorecard/"
                + "RadarRowSets.java"},
        {"j4work-collections-bench-incubator", "j4work-collections-benchmarks-incubator"},
        {"org.j4work.collections.bench.report.LegacyNames", "org.j4work.collections.benchmarks.report.LegacyNames"},
        {"io.github.konfilios:javakit-chm-pretask", "org.j4work:j4work-collections-chm-pretask"},
        {"io.github.konfilios", "org.j4work"},
        {"javakit-time-raw-1", "j4work-collections-time-raw-1"},
        {"javakit-time-scorecard-1", "j4work-collections-time-scorecard-1"},
        {"javakit-space-scorecard-6", "j4work-collections-space-scorecard-6"},
        {"javakit-space-scorecard-4", "j4work-collections-space-scorecard-4"},
        {"javakit-footprint-2", "j4work-collections-footprint-2"},
        {"javakit-narrowing-audit-1", "j4work-collections-narrowing-audit-1"},
        {"javakit-results-transcription-1", "j4work-collections-results-transcription-1"},
        {"figures/results-t0-javakit-extracted-1t.svg", "figures/results-t0-j4work-extracted-1t.svg"},
        {"javakit ConcurrentHashMap", "j4work ObjectObjectConcurrentHashMap"},
        {"javakit ConcurrentHashMap(SMALL)", "j4work ObjectObjectConcurrentHashMap(SMALL)"},
        {"javakit ConcurrentHashMap.newKeySet()", "j4work ObjectObjectConcurrentHashMap.newKeySet()"},
        {"javakit ConcurrentHashSet", "j4work ObjectConcurrentHashSet"},
        {"javakit ConcurrentHashSet(shrink-on-clear)", "j4work ObjectConcurrentHashSet(shrink-on-clear)"},
        {"j4work ConcurrentHashMap", "j4work ObjectObjectConcurrentHashMap"},
        {"j4work ConcurrentHashMap(1)", "j4work ObjectObjectConcurrentHashMap(1)"},
        {"j4work ConcurrentHashMap(shrink-on-clear)", "j4work ObjectObjectConcurrentHashMap(shrink-on-clear)"},
        {"j4work ConcurrentHashMap keySet", "j4work ObjectObjectConcurrentHashMap keySet"},
        {"j4work ConcurrentHashMap|INT|ONE|getHit|1", "j4work ObjectObjectConcurrentHashMap|INT|ONE|getHit|1"},
        {"j4work ConcurrentHashSet", "j4work ObjectConcurrentHashSet"},
        {"j4work ConcurrentHashSet(SMALL)", "j4work ObjectConcurrentHashSet(SMALL)"},
        {"\"implementation\":\"javakit\",\"name\":\"ConcurrentHashMap\"",
            "\"implementation\":\"j4work\",\"name\":\"ObjectObjectConcurrentHashMap\""},
        {"\"implementation\":\"javakit\",\"name\":\"ConcurrentHashMap.newKeySet()\"",
            "\"implementation\":\"j4work\",\"name\":\"ObjectObjectConcurrentHashMap.newKeySet()\""},
        {"\"implementation\":\"j4work\",\"name\":\"ConcurrentHashSet\"",
            "\"implementation\":\"j4work\",\"name\":\"ObjectConcurrentHashSet\""},
        {"\"implementation\": \"javakit\",\n      \"name\": \"ConcurrentHashMap\"",
            "\"implementation\": \"j4work\",\n      \"name\": \"ObjectObjectConcurrentHashMap\""},
        {"io.github.konfilios.javakit.chm.generic.map.ConcurrentHashMap",
            "org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap"},
        {"io.github.konfilios.javakit.chm.generic.set.ConcurrentHashSet",
            "org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet"},
        {"org.j4work.collections.chm.generic.map.ConcurrentHashMap",
            "org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap"},
        {"org.j4work.collections.chm.generic.map.ObjectObjectConcurrentHashMap",
            "org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap"},
        {"org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap",
            "org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap"},
        {"org.j4work.collections.chm.generic.map.ObjectObjectConcurrentHashMapSerialForm",
            "org.j4work.collections.chm.generic.map.ObjectObjectConcurrentHashMapSerialForm"},
        {"org.j4work.collections.chm.generic.set.ConcurrentHashSet",
            "org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet"},
        {"javakit / jdk", "j4work / jdk"},
        {"javakit/extracted", "j4work/extracted"},
        {"javakit#2", "j4work#2"},
        {"javakitLong", "j4workLong"},
        {"\"arm\":\"javakit\"", "\"arm\":\"j4work\""},
        {"Javakit-Commit", "J4work-Commit"},
        {"JavakitRows", "J4workRows"},
        {"JAVAKIT_TRACES", "J4WORK_TRACES"},
        {"Implementation.JAVAKIT", "Implementation.J4WORK"},
    };

    @Test
    void everyKindOfOldNameMapsToItsCurrentName() {
        for (final String[] pair : OLD_TO_CURRENT) {
            assertEquals(pair[1], LegacyNames.map(pair[0]), pair[0]);
        }
    }

    @Test
    void aCurrentNameMapsToItself() {
        for (final String[] pair : OLD_TO_CURRENT) {
            assertEquals(pair[1], LegacyNames.map(pair[1]), pair[1]);
        }
        assertEquals("", LegacyNames.map(""));
        assertEquals("no name here: jdk, extracted, 12.5", LegacyNames.map("no name here: jdk, extracted, 12.5"));
    }

    @Test
    void aBenchInsideAnotherWordIsNotRewrittenAndABenchmarksNameIsNotRewrittenTwice() {
        final String unchanged = "workbench and benchmarks and j4work-collections-benchmarks and"
                + " org.j4work.collections.benchmarks.report and org/j4work/collections/benchmarks/x and"
                + " j4work-collections-benchmarks-incubator and org.j4work.collections.workbench";
        assertEquals(unchanged, LegacyNames.map(unchanged));
        assertEquals("workbench j4work-collections-benchmarks org.j4work.collections.benchmarks.x",
                LegacyNames.map("workbench j4work-collections-bench org.j4work.collections.bench.x"));
        assertEquals("j4work-collections-benchmarks/src/main/java/org/j4work/collections/benchmarks/scorecard/Row.java",
                LegacyNames.map(
                        "javakit-bench/src/main/java/io/github/konfilios/javakit/bench/scorecard/Row.java"));
    }

    @Test
    void theNamesThatKeepConcurrentHashMapAreNotTouched() {
        final String[] unchanged = {
            "JDK ConcurrentHashMap",
            "JDK ConcurrentHashMap.newKeySet()",
            "extracted ConcurrentHashMap",
            "extracted ConcurrentHashMap.newKeySet()",
            "ViewlessConcurrentHashMap",
            "j4work ViewlessConcurrentHashMap",
            "j4work IntObjectConcurrentHashMap",
            "j4work IntConcurrentHashSet",
            "org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView",
            "org.j4work.collections.chm.generic.map.ConcurrentHashMapSerializationProxy",
            "org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap",
            "org.j4work.collections.chm.generic.set.ConcurrentHashSetSerializationProxy",
            "java.util.concurrent.ConcurrentHashMap",
            "java.util.concurrent.ConcurrentHashMap$KeySetView",
            "org.j4work.collections.reference.chm.ConcurrentHashMap",
            "org.j4work.collections.pretask.chm.ConcurrentHashMap",
            "\"implementation\":\"JDK\",\"name\":\"ConcurrentHashMap\"",
            "\"implementation\":\"extracted\",\"name\":\"ConcurrentHashMap\"",
            "\"implementation\":\"j4work\",\"name\":\"ConcurrentHashMapKeySetView\"",
            "drop ConcurrentHashMap.keySet",
            "ConcurrentHashMap.Node.hash",
        };
        for (final String name : unchanged) {
            assertEquals(name, LegacyNames.map(name), name);
        }
    }

    @Test
    void theGenericNamesAreMappedOnceWhateverTheNumberOfPasses() {
        for (final String[] pair : OLD_TO_CURRENT) {
            assertEquals(LegacyNames.map(pair[0]), LegacyNames.map(LegacyNames.map(pair[0])), pair[0]);
        }
    }

    @Test
    void severalOldNamesInOneTextAreAllMapped() {
        final String text = "{\"schema\":\"javakit-time-raw-1\",\"key\":\"javakit ConcurrentHashMap\","
                + "\"class\":\"io.github.konfilios.javakit.chm.HashNode\"}";
        assertEquals("{\"schema\":\"j4work-collections-time-raw-1\","
                + "\"key\":\"j4work ObjectObjectConcurrentHashMap\","
                + "\"class\":\"org.j4work.collections.chm.HashNode\"}", LegacyNames.map(text));
    }

    @Test
    void theFileIsReadMappedAndNotChanged(@TempDir Path directory) throws IOException {
        final Path file = directory.resolve("record.jsonl");
        final String recorded = "{\"schema\":\"javakit-time-raw-1\"}\n{\"implementation\":\"javakit\"}\n";
        Files.writeString(file, recorded, StandardCharsets.UTF_8);

        assertEquals("{\"schema\":\"j4work-collections-time-raw-1\"}\n{\"implementation\":\"j4work\"}\n",
                LegacyNames.read(file));
        assertEquals(recorded, Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void theCommittedRawRecordsKeepTheNamesTheyWereRecordedWithAndReadWithTheCurrentOnes() throws IOException {
        final Path raw = RepositoryRoot.resolve("data", "scorecard", "time-raw");
        final List<Path> files;
        try (Stream<Path> list = Files.list(raw)) {
            files = list.filter(path -> path.toString().endsWith(".jsonl")).sorted().toList();
        }
        int recordedUnderTheOldId = 0;
        int recordedUnderTheCurrentId = 0;
        for (final Path file : files) {
            final String recorded = Files.readString(file, StandardCharsets.UTF_8);
            if (recorded.contains("\"schema\":\"javakit-time-raw-1\"")) {
                recordedUnderTheOldId++;
            } else {
                assertTrue(recorded.contains("\"schema\":\"j4work-collections-time-raw-1\""),
                        file + " is recorded under the old id or the current one");
                assertFalse(recorded.toLowerCase(java.util.Locale.ROOT).contains("javakit"),
                        file + " is recorded under the current id and holds no old name");
                recordedUnderTheCurrentId++;
            }
            final String read = LegacyNames.read(file);
            assertTrue(read.contains("\"schema\":\"j4work-collections-time-raw-1\""), file.toString());
            assertFalse(read.toLowerCase(java.util.Locale.ROOT).contains("javakit"), file.toString());
        }
        assertTrue(recordedUnderTheOldId > 0, "the files of the first run are recorded under the old id");
        assertTrue(recordedUnderTheCurrentId > 0, "the files of the later runs are recorded under the current id");
    }
}
