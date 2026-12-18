package org.j4work.collections.reports.scorecard.space;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.j4work.collections.measurement.format.FootprintDataFile;
import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.reports.RepositoryRoot;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * The recorded footprint data and the space run measure the same structures: every footprint cell that has a cell of
 * the same structure and entry count in the space run holds the same bytes as that cell's total under the default
 * headers. The pairs that are compared and the rows that cannot be compared are listed here as data, so that a row of
 * the footprint file that is on neither list fails the test.
 */
class FootprintAgainstSpaceRunTest {

    private static final String MODEL = "CURRENT";
    private static final String JDK = "JDK";
    private static final String J4WORK = "j4work";
    private static final String FASTUTIL = "fastutil";
    private static final String ECLIPSE = "Eclipse";
    private static final String KEY_SET = "ConcurrentHashMap.newKeySet()";
    private static final String CHM = "ConcurrentHashMap";
    private static final String OBJECT_OBJECT_CHM = "ObjectObjectConcurrentHashMap";
    private static final String INT_KEYS = "int-keys";
    private static final String LONG_KEYS = "long-keys";

    /**
     * The entry counts of the footprint file that are a size class of the space run, with that size class. The count
     * 1000 has no size class and the size class MEDIUM (256 entries) has no footprint count.
     */
    private static final Map<Long, String> SIZE_CLASS_OF_COUNT = Map.of(0L, "EMPTY", 1L, "ONE", 4L, "TINY",
            16L, "SMALL", 65_536L, "LARGE", 1_048_576L, "HUGE");

    private static final List<FootprintPair> COMPARED = List.of(
            pair("maps", JDK, "HashMap", JDK, "HashMap", INT_KEYS),
            pair("maps", JDK, CHM, JDK, CHM, INT_KEYS),
            pair("maps", "extracted", CHM, "extracted", CHM, INT_KEYS),
            pair("maps", J4WORK, OBJECT_OBJECT_CHM, J4WORK, OBJECT_OBJECT_CHM, INT_KEYS),
            pair("maps", J4WORK, "ViewlessConcurrentHashMap", J4WORK, "ViewlessConcurrentHashMap", INT_KEYS),
            pair("sets", JDK, KEY_SET, JDK, KEY_SET, INT_KEYS),
            pair("sets", J4WORK, OBJECT_OBJECT_CHM + ".newKeySet()", J4WORK, OBJECT_OBJECT_CHM + ".newKeySet()",
                    INT_KEYS),
            pair("sets", J4WORK, "ObjectConcurrentHashSet", J4WORK, "ObjectConcurrentHashSet", INT_KEYS),
            pair("int-maps", JDK, "ConcurrentHashMap<Integer,Integer>", JDK, CHM, "int-keys-int-values"),
            pair("int-maps", JDK, "ConcurrentHashMap<Integer,Long>", JDK, CHM, "int-keys-long-values"),
            pair("int-maps", JDK, "ConcurrentHashMap<Integer,Double>", JDK, CHM, "int-keys-double-values"),
            pair("int-maps", J4WORK, "IntIntConcurrentHashMap", J4WORK, "IntIntConcurrentHashMap",
                    "int-keys-int-values"),
            pair("int-maps", J4WORK, "IntLongConcurrentHashMap", J4WORK, "IntLongConcurrentHashMap",
                    "int-keys-long-values"),
            pair("int-maps", J4WORK, "IntDoubleConcurrentHashMap", J4WORK, "IntDoubleConcurrentHashMap",
                    "int-keys-double-values"),
            pair("int-maps", J4WORK, "IntObjectConcurrentHashMap<Integer>", J4WORK, "IntObjectConcurrentHashMap",
                    INT_KEYS),
            pair("int-maps", FASTUTIL, "Int2IntOpenHashMap", FASTUTIL, "Int2IntOpenHashMap", "int-keys-int-values"),
            pair("int-maps", FASTUTIL, "Int2LongOpenHashMap", FASTUTIL, "Int2LongOpenHashMap",
                    "int-keys-long-values"),
            pair("int-maps", FASTUTIL, "Int2DoubleOpenHashMap", FASTUTIL, "Int2DoubleOpenHashMap",
                    "int-keys-double-values"),
            pair("int-maps", FASTUTIL, "Int2ObjectOpenHashMap<Integer>", FASTUTIL, "Int2ObjectOpenHashMap",
                    INT_KEYS),
            pair("int-maps", ECLIPSE, "IntIntHashMap", ECLIPSE, "IntIntHashMap", "int-keys-int-values"),
            pair("int-maps", ECLIPSE, "IntLongHashMap", ECLIPSE, "IntLongHashMap", "int-keys-long-values"),
            pair("int-maps", ECLIPSE, "IntDoubleHashMap", ECLIPSE, "IntDoubleHashMap", "int-keys-double-values"),
            pair("int-maps", ECLIPSE, "IntObjectHashMap<Integer>", ECLIPSE, "IntObjectHashMap", INT_KEYS),
            pair("long-maps", JDK, "ConcurrentHashMap<Long,Integer>", JDK, CHM, "long-keys-int-values"),
            pair("long-maps", JDK, "ConcurrentHashMap<Long,Long>", JDK, CHM, "long-keys-long-values"),
            pair("long-maps", JDK, "ConcurrentHashMap<Long,Double>", JDK, CHM, "long-keys-double-values"),
            pair("long-maps", J4WORK, "LongIntConcurrentHashMap", J4WORK, "LongIntConcurrentHashMap",
                    "long-keys-int-values"),
            pair("long-maps", J4WORK, "LongLongConcurrentHashMap", J4WORK, "LongLongConcurrentHashMap",
                    "long-keys-long-values"),
            pair("long-maps", J4WORK, "LongDoubleConcurrentHashMap", J4WORK, "LongDoubleConcurrentHashMap",
                    "long-keys-double-values"),
            pair("long-maps", FASTUTIL, "Long2IntOpenHashMap", FASTUTIL, "Long2IntOpenHashMap",
                    "long-keys-int-values"),
            pair("long-maps", FASTUTIL, "Long2LongOpenHashMap", FASTUTIL, "Long2LongOpenHashMap",
                    "long-keys-long-values"),
            pair("long-maps", FASTUTIL, "Long2DoubleOpenHashMap", FASTUTIL, "Long2DoubleOpenHashMap",
                    "long-keys-double-values"),
            pair("long-maps", ECLIPSE, "LongIntHashMap", ECLIPSE, "LongIntHashMap", "long-keys-int-values"),
            pair("long-maps", ECLIPSE, "LongLongHashMap", ECLIPSE, "LongLongHashMap", "long-keys-long-values"),
            pair("long-maps", ECLIPSE, "LongDoubleHashMap", ECLIPSE, "LongDoubleHashMap", "long-keys-double-values"),
            pair("int-sets", JDK, KEY_SET + "<Integer>", JDK, KEY_SET, INT_KEYS),
            pair("int-sets", JDK, "HashSet<Integer>", JDK, "HashSet", INT_KEYS),
            pair("int-sets", J4WORK, "IntConcurrentHashSet", J4WORK, "IntConcurrentHashSet", INT_KEYS),
            pair("int-sets", FASTUTIL, "IntOpenHashSet", FASTUTIL, "IntOpenHashSet", INT_KEYS),
            pair("int-sets", ECLIPSE, "IntHashSet", ECLIPSE, "IntHashSet", INT_KEYS),
            pair("int-sets", "JCTools", "NonBlockingSetInt (dense bit set)", "JCTools",
                    "NonBlockingSetInt (dense bit set)", INT_KEYS),
            pair("long-sets", JDK, KEY_SET + "<Long>", JDK, KEY_SET, LONG_KEYS),
            pair("long-sets", J4WORK, "LongConcurrentHashSet", J4WORK, "LongConcurrentHashSet", LONG_KEYS),
            pair("long-sets", FASTUTIL, "LongOpenHashSet", FASTUTIL, "LongOpenHashSet", LONG_KEYS),
            pair("long-sets", ECLIPSE, "LongHashSet", ECLIPSE, "LongHashSet", LONG_KEYS));

    /**
     * The rows of the footprint file that no shape of the space run measures the same way, as group, implementation
     * and name. They are maps with object values whose values are not the separate Integer objects that the shapes
     * of the space run hold (a plain object or a Long): compared with the nearest shape, their cells differ.
     */
    private static final List<String[]> NOT_COMPARABLE = List.of(
            new String[] {"int-maps", JDK, "ConcurrentHashMap<Integer,Object>"},
            new String[] {"long-maps", JDK, "ConcurrentHashMap<Long,Object>"},
            new String[] {"long-maps", J4WORK, "LongObjectConcurrentHashMap<Long>"},
            new String[] {"long-maps", FASTUTIL, "Long2ObjectOpenHashMap<Long>"},
            new String[] {"long-maps", ECLIPSE, "LongObjectHashMap<Long>"},
            new String[] {"long-maps", "JCTools", "NonBlockingHashMapLong<Long>"});

    private static Map<?, ?> footprint;
    private static SpaceRun space;

    @BeforeAll
    static void readTheTwoFiles() throws IOException {
        footprint = (Map<?, ?>) MiniJson.parse(LegacyNames.read(onlyFile("footprint", FootprintDataFile.NAME_PREFIX)));
        space = SpaceRunReader.read(MiniJson.parse(LegacyNames.read(onlyFile("scorecard", "space-"))));
    }

    private static Path onlyFile(String directory, String prefix) throws IOException {
        try (Stream<Path> files = Files.list(RepositoryRoot.resolve("data").resolve(directory))) {
            final List<Path> found = files.filter(path -> path.getFileName().toString().startsWith(prefix)
                    && path.getFileName().toString().endsWith(".json")).toList();
            assertEquals(1, found.size(), directory + " " + found);
            return found.get(0);
        }
    }

    private static FootprintPair pair(String group, String implementation, String name, String spaceImplementation,
            String spaceName, String shapeId) {
        return new FootprintPair(group, implementation, name, spaceImplementation, spaceName, shapeId);
    }

    private static List<Long> counts() {
        return ((List<?>) footprint.get("entries")).stream().map(count -> (Long) count).toList();
    }

    private static long footprintBytes(String group, String implementation, String name, int column) {
        for (final Object candidate : (List<?>) footprint.get("groups")) {
            final Map<?, ?> found = (Map<?, ?>) candidate;
            if (group.equals(found.get("id"))) {
                for (final Object rowObject : (List<?>) found.get("rows")) {
                    final Map<?, ?> row = (Map<?, ?>) rowObject;
                    if (implementation.equals(row.get("implementation")) && name.equals(row.get("name"))) {
                        return (Long) ((List<?>) row.get("bytes")).get(column);
                    }
                }
            }
        }
        throw new IllegalArgumentException("the footprint file has no row " + group + " / " + implementation + " / "
                + name);
    }

    @Test
    void everyRecordedFootprintCellThatHasASizeClassEqualsTheTotalOfTheSpaceCell() {
        final List<Long> counts = counts();
        int compared = 0;
        for (final FootprintPair pair : COMPARED) {
            final SpaceRow row = space.row(pair.spaceImplementation(), pair.spaceName()).orElseThrow(
                    () -> new AssertionError("the space run has no row " + pair));
            for (int column = 0; column < counts.size(); column++) {
                final String sizeClass = SIZE_CLASS_OF_COUNT.get(counts.get(column));
                if (sizeClass != null) {
                    final long recorded = footprintBytes(pair.group(), pair.implementation(), pair.name(), column);
                    final long measured = row.cell(pair.shapeId(), sizeClass).orElseThrow(
                            () -> new AssertionError("the space run has no cell " + pair + " " + sizeClass))
                            .size(MODEL).totalBytes();
                    assertEquals(recorded, measured, pair + " at " + counts.get(column) + " entries");
                    compared++;
                }
            }
        }
        assertEquals(COMPARED.size() * SIZE_CLASS_OF_COUNT.size(), compared);
    }

    @Test
    void everyRowOfTheFootprintFileIsComparedOrListedAsNotComparable() {
        final Set<String> listed = new TreeSet<>();
        COMPARED.forEach(pair -> listed.add(pair.group() + " / " + pair.implementation() + " / " + pair.name()));
        NOT_COMPARABLE.forEach(row -> listed.add(String.join(" / ", row)));
        final Set<String> recorded = new TreeSet<>();
        for (final Object candidate : (List<?>) footprint.get("groups")) {
            final Map<?, ?> group = (Map<?, ?>) candidate;
            for (final Object rowObject : (List<?>) group.get("rows")) {
                final Map<?, ?> row = (Map<?, ?>) rowObject;
                recorded.add(group.get("id") + " / " + row.get("implementation") + " / " + row.get("name"));
            }
        }
        assertEquals(recorded, listed);
        assertEquals(COMPARED.size() + NOT_COMPARABLE.size(), listed.size(), "no row is listed twice");
    }
}
