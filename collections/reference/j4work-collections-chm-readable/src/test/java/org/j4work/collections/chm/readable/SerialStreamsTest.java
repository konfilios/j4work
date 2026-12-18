package org.j4work.collections.chm.readable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.generic.map.AbstractJavaUtilConcurrentHashMap;
import org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView;
import org.j4work.collections.chm.internal.table.TableTuning;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * A stream of the plain map written by a release 1.x is readable by every later release 1.x. This test reads the
 * streams recorded with release 1.0 (the plain map, its three views and the key set made by {@code newKeySet}) and
 * checks the content, the class and the table policy of what comes back. It never compares freshly written bytes with
 * the recorded ones.
 *
 * <p>
 * The recorded streams are text files of lowercase hexadecimal, 32 bytes to a line, in
 * {@code src/test/resources/serial-streams/1.0} of this module. A recorded stream is never edited. To record them,
 * run this class in the module with {@code -Dj4work.recordSerialStreams=true}; an existing file is never written
 * again.
 */
class SerialStreamsTest {

    private static final String RECORD_PROPERTY = "j4work.recordSerialStreams";

    private static final String DIRECTORY_PROPERTY = "j4work.serialStreamsDirectory";

    private static final String DEFAULT_DIRECTORY = "src/test/resources/serial-streams/1.0";

    private static final String EXTENSION = ".hex";

    private static final int BYTES_PER_LINE = 32;

    private static final int KEY_SET_MAPPED_VALUE = 7;

    private static final Map<String, Integer> CONTENT = Map.of("one", 1, "two", 2, "three", 3);

    private static final Set<String> KEYS = Set.of("one", "two", "three");

    private static final Set<Integer> VALUES = Set.of(1, 2, 3);

    private static final List<String> CASE_NAMES = List.of("object-object-map", "key-set-view-mapped-value",
            "key-set-view-new", "values-view", "entry-set-view");

    @BeforeAll
    static void recordWhenAsked() throws IOException {
        if (!Boolean.getBoolean(RECORD_PROPERTY)) {
            return;
        }
        final Path directory = recordedDirectory();
        Files.createDirectories(directory);
        for (final Map.Entry<String, Object> written : writtenCases().entrySet()) {
            recordUnlessRecorded(directory.resolve(written.getKey() + EXTENSION), written.getValue());
        }
    }

    private static void recordUnlessRecorded(Path file, Object original) throws IOException {
        if (Files.exists(file)) {
            return;
        }
        Files.writeString(file, toHexLines(serialize(original)), StandardCharsets.US_ASCII);
    }

    @Test
    void theDirectoryHoldsExactlyTheExpectedFiles() throws IOException {
        final Path directory = recordedDirectory();
        final Set<String> expected = new TreeSet<>();
        for (final String name : CASE_NAMES) {
            expected.add(name + EXTENSION);
        }
        final Set<String> found = new TreeSet<>();
        try (Stream<Path> files = Files.list(directory)) {
            files.forEach(file -> found.add(file.getFileName().toString()));
        }

        assertEquals(expected, found);
    }

    @Test
    void theWrittenCasesAreTheExpectedNames() {
        assertEquals(CASE_NAMES, List.copyOf(writtenCases().keySet()));
    }

    @Test
    void anObjectObjectMapIsReadWithItsPolicy() throws Exception {
        final Object restored = read("object-object-map");

        assertEquals(ObjectObjectConcurrentHashMap.class, restored.getClass());
        assertEquals(CONTENT, restored);
        assertEquals(nonDefaultPolicy(), policyOf(restored));
    }

    @Test
    void aKeySetViewWithAMappedValueIsReadWithIt() throws Exception {
        final Object restored = read("key-set-view-mapped-value");

        assertEquals(ConcurrentHashMapKeySetView.class, restored.getClass());
        assertEquals(KEYS, restored);
        assertEquals(Integer.valueOf(KEY_SET_MAPPED_VALUE), mappedValueOf(restored));
    }

    @Test
    void aNewKeySetIsReadWithTheValueThatMarksPresence() throws Exception {
        final Object restored = read("key-set-view-new");

        assertEquals(ConcurrentHashMapKeySetView.class, restored.getClass());
        assertEquals(KEYS, restored);
        assertEquals(Boolean.TRUE, mappedValueOf(restored));
    }

    @Test
    void aValuesViewIsReadWithTheValues() throws Exception {
        final Object restored = read("values-view");

        assertEquals("ValuesView", restored.getClass().getSimpleName());
        assertEquals(VALUES, new HashSet<>(collectionOf(restored)));
    }

    @Test
    void anEntrySetViewIsReadWithTheEntries() throws Exception {
        final Object restored = read("entry-set-view");

        assertEquals("EntrySetView", restored.getClass().getSimpleName());
        assertEquals(CONTENT.entrySet(), new HashSet<>(collectionOf(restored)));
    }

    private static TablePolicy nonDefaultPolicy() {
        return TableTuning.withTransferStride(
                TableTuning.withTreeThresholds(
                        TablePolicy.DEFAULT.withInitialTableLength(4).withGrowthLoadFactor(0.5f), 4, 2, 16), 1)
                .withShrinkOnClear(true);
    }

    private static Map<String, Object> writtenCases() {
        final Map<String, Object> cases = new LinkedHashMap<>();
        final ObjectObjectConcurrentHashMap<String, Integer> map =
                new ObjectObjectConcurrentHashMap<>(nonDefaultPolicy());
        map.putAll(CONTENT);
        final ObjectObjectConcurrentHashMap<String, Integer> viewed = new ObjectObjectConcurrentHashMap<>();
        viewed.putAll(CONTENT);
        final ConcurrentHashMapKeySetView<String, Boolean> newKeySet = ObjectObjectConcurrentHashMap.newKeySet();
        newKeySet.addAll(KEYS);
        cases.put("object-object-map", map);
        cases.put("key-set-view-mapped-value", viewed.keySet(KEY_SET_MAPPED_VALUE));
        cases.put("key-set-view-new", newKeySet);
        cases.put("values-view", viewed.values());
        cases.put("entry-set-view", viewed.entrySet());
        return cases;
    }

    private static TablePolicy policyOf(Object restored) {
        if (restored instanceof AbstractJavaUtilConcurrentHashMap<?, ?> map) {
            return map.policy();
        }
        throw new AssertionError("no table policy in " + restored.getClass().getName());
    }

    private static Object mappedValueOf(Object restored) {
        if (restored instanceof ConcurrentHashMapKeySetView<?, ?> view) {
            return view.getMappedValue();
        }
        throw new AssertionError("not a key set view: " + restored.getClass().getName());
    }

    private static Collection<?> collectionOf(Object restored) {
        if (restored instanceof Collection<?> collection) {
            return collection;
        }
        throw new AssertionError("not a collection: " + restored.getClass().getName());
    }

    private static Object read(String name) throws IOException, ClassNotFoundException {
        final byte[] bytes = fromHexLines(recordedText(name));
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return in.readObject();
        }
    }

    private static Path recordedDirectory() {
        return Path.of(System.getProperty(DIRECTORY_PROPERTY, DEFAULT_DIRECTORY));
    }

    private static String recordedText(String name) throws IOException {
        return Files.readString(recordedDirectory().resolve(name + EXTENSION), StandardCharsets.US_ASCII);
    }

    private static byte[] serialize(Object original) throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(original);
        }
        return bytes.toByteArray();
    }

    private static String toHexLines(byte[] bytes) {
        final HexFormat hex = HexFormat.of();
        final StringBuilder text = new StringBuilder();
        for (int from = 0; from < bytes.length; from += BYTES_PER_LINE) {
            final int to = Math.min(bytes.length, from + BYTES_PER_LINE);
            text.append(hex.formatHex(bytes, from, to)).append('\n');
        }
        return text.toString();
    }

    private static byte[] fromHexLines(String text) {
        final String digits = text.replaceAll("\\s", "");
        assertTrue(digits.matches("[0-9a-f]+"), "a recorded stream is lowercase hexadecimal");
        return HexFormat.of().parseHex(digits);
    }
}
