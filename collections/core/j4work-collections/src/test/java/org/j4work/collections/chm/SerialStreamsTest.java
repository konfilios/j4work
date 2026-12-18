package org.j4work.collections.chm;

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
import org.j4work.collections.chm.generic.map.AbstractJavaUtilConcurrentHashMap;
import org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import org.j4work.collections.chm.generic.set.AbstractObjectConcurrentHashSet;
import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
import org.j4work.collections.chm.internal.table.TableTuning;
import org.j4work.collections.chm.primitive.map.IntDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.j4work.collections.chm.primitive.set.LongConcurrentHashSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * A stream written by a release 1.x is readable by every later release 1.x. This test reads the streams recorded with
 * release 1.0, one file per serializable class of the library, and checks the content, the class and the table policy
 * of what comes back. It never compares freshly written bytes with the recorded ones: the promise is that the old
 * stream can be read, not that the new stream is the same.
 *
 * <p>
 * The recorded streams are text files of lowercase hexadecimal, 32 bytes to a line, in
 * {@code src/test/resources/serial-streams/1.0}. A recorded stream is never edited. To record them again, run this
 * class in the module with {@code -Dj4work.recordSerialStreams=true}; the files are then written to the directory
 * named by {@code -Dj4work.serialStreamsDirectory} (default {@code src/test/resources/serial-streams/1.0}, relative to
 * the module) before the tests read them. An existing recorded stream is never written again; to record a case anew its
 * file is deleted first, which is a deliberate change of recorded data.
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

    private static final List<String> CASE_NAMES = List.of("viewless-map", "object-set",
            "key-set-view-mapped-value", "key-set-view-new", "values-view", "entry-set-view", "table-policy",
            "int-int-map", "int-long-map", "int-double-map", "int-object-map", "long-int-map", "long-long-map",
            "long-double-map", "long-object-map", "int-set", "long-set");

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
    void aViewlessMapIsReadWithItsPolicy() throws Exception {
        final Object restored = read("viewless-map");

        assertEquals(ViewlessConcurrentHashMap.class, restored.getClass());
        assertEquals(CONTENT, restored);
        assertEquals(TablePolicy.DEFAULT, policyOf(restored));
    }

    @Test
    void anObjectSetIsReadWithItsPolicy() throws Exception {
        final Object restored = read("object-set");

        assertEquals(ObjectConcurrentHashSet.class, restored.getClass());
        assertEquals(KEYS, restored);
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

    @Test
    void aPolicyWithEverySettingOffItsDefaultIsRead() throws Exception {
        final Object restored = read("table-policy");

        assertEquals(TablePolicy.class, restored.getClass());
        assertEquals(nonDefaultPolicy(), restored);
    }

    @Test
    void aIntIntMapIsReadWithItsPolicy() throws Exception {
        final IntIntConcurrentHashMap restored = readAs("int-int-map", IntIntConcurrentHashMap.class);

        assertEquals(IntIntConcurrentHashMap.class, restored.getClass());
        assertEquals(3, restored.size());
        assertEquals(10, restored.getOrDefault(1, -1));
        assertEquals(20, restored.getOrDefault(2, -1));
        assertEquals(30, restored.getOrDefault(3, -1));
        assertEquals(nonDefaultPolicy(), restored.policy());
    }

    @Test
    void aIntLongMapIsReadWithItsPolicy() throws Exception {
        final IntLongConcurrentHashMap restored = readAs("int-long-map", IntLongConcurrentHashMap.class);

        assertEquals(IntLongConcurrentHashMap.class, restored.getClass());
        assertEquals(3, restored.size());
        assertEquals(10L, restored.getOrDefault(1, -1L));
        assertEquals(20L, restored.getOrDefault(2, -1L));
        assertEquals(30L, restored.getOrDefault(3, -1L));
        assertEquals(TablePolicy.DEFAULT, restored.policy());
    }

    @Test
    void aIntDoubleMapIsReadWithItsPolicy() throws Exception {
        final IntDoubleConcurrentHashMap restored = readAs("int-double-map", IntDoubleConcurrentHashMap.class);

        assertEquals(IntDoubleConcurrentHashMap.class, restored.getClass());
        assertEquals(3, restored.size());
        assertEquals(10.5, restored.getOrDefault(1, -1.0));
        assertEquals(20.5, restored.getOrDefault(2, -1.0));
        assertEquals(30.5, restored.getOrDefault(3, -1.0));
        assertEquals(TablePolicy.DEFAULT, restored.policy());
    }

    @Test
    void aIntObjectMapIsReadWithItsPolicy() throws Exception {
        final IntObjectConcurrentHashMap<?> restored = readAs("int-object-map", IntObjectConcurrentHashMap.class);

        assertEquals(IntObjectConcurrentHashMap.class, restored.getClass());
        assertEquals(3, restored.size());
        assertEquals("one", restored.get(1));
        assertEquals("two", restored.get(2));
        assertEquals("three", restored.get(3));
        assertEquals(TablePolicy.DEFAULT, restored.policy());
    }

    @Test
    void aLongIntMapIsReadWithItsPolicy() throws Exception {
        final LongIntConcurrentHashMap restored = readAs("long-int-map", LongIntConcurrentHashMap.class);

        assertEquals(LongIntConcurrentHashMap.class, restored.getClass());
        assertEquals(3, restored.size());
        assertEquals(10, restored.getOrDefault(1L, -1));
        assertEquals(20, restored.getOrDefault(2L, -1));
        assertEquals(30, restored.getOrDefault(3L, -1));
        assertEquals(TablePolicy.DEFAULT, restored.policy());
    }

    @Test
    void aLongLongMapIsReadWithItsPolicy() throws Exception {
        final LongLongConcurrentHashMap restored = readAs("long-long-map", LongLongConcurrentHashMap.class);

        assertEquals(LongLongConcurrentHashMap.class, restored.getClass());
        assertEquals(3, restored.size());
        assertEquals(10L, restored.getOrDefault(1L, -1L));
        assertEquals(20L, restored.getOrDefault(2L, -1L));
        assertEquals(30L, restored.getOrDefault(3L, -1L));
        assertEquals(TablePolicy.DEFAULT, restored.policy());
    }

    @Test
    void aLongDoubleMapIsReadWithItsPolicy() throws Exception {
        final LongDoubleConcurrentHashMap restored = readAs("long-double-map", LongDoubleConcurrentHashMap.class);

        assertEquals(LongDoubleConcurrentHashMap.class, restored.getClass());
        assertEquals(3, restored.size());
        assertEquals(10.5, restored.getOrDefault(1L, -1.0));
        assertEquals(20.5, restored.getOrDefault(2L, -1.0));
        assertEquals(30.5, restored.getOrDefault(3L, -1.0));
        assertEquals(TablePolicy.DEFAULT, restored.policy());
    }

    @Test
    void aLongObjectMapIsReadWithItsPolicy() throws Exception {
        final LongObjectConcurrentHashMap<?> restored = readAs("long-object-map", LongObjectConcurrentHashMap.class);

        assertEquals(LongObjectConcurrentHashMap.class, restored.getClass());
        assertEquals(3, restored.size());
        assertEquals("one", restored.get(1L));
        assertEquals("two", restored.get(2L));
        assertEquals("three", restored.get(3L));
        assertEquals(nonDefaultPolicy(), restored.policy());
    }

    @Test
    void aIntSetIsReadWithItsPolicy() throws Exception {
        final IntConcurrentHashSet restored = readAs("int-set", IntConcurrentHashSet.class);

        assertEquals(IntConcurrentHashSet.class, restored.getClass());
        assertEquals(3, restored.size());
        assertTrue(restored.contains(1) && restored.contains(2) && restored.contains(3));
        assertEquals(nonDefaultPolicy(), restored.policy());
    }

    @Test
    void aLongSetIsReadWithItsPolicy() throws Exception {
        final LongConcurrentHashSet restored = readAs("long-set", LongConcurrentHashSet.class);

        assertEquals(LongConcurrentHashSet.class, restored.getClass());
        assertEquals(3, restored.size());
        assertTrue(restored.contains(1L) && restored.contains(2L) && restored.contains(3L));
        assertEquals(TablePolicy.DEFAULT, restored.policy());
    }

    private static TablePolicy nonDefaultPolicy() {
        return TableTuning.withTransferStride(
                TableTuning.withTreeThresholds(
                        TablePolicy.DEFAULT.withInitialTableLength(4).withGrowthLoadFactor(0.5f), 4, 2, 16), 1)
                .withShrinkOnClear(true);
    }

    private static Map<String, Object> writtenCases() {
        final Map<String, Object> cases = new LinkedHashMap<>();
        final ViewlessConcurrentHashMap<String, Integer> viewless = new ViewlessConcurrentHashMap<>();
        viewless.putAll(CONTENT);
        final ObjectConcurrentHashSet<String> set = new ObjectConcurrentHashSet<>(nonDefaultPolicy());
        set.addAll(KEYS);
        final ViewlessConcurrentHashMap<String, Integer> viewed = new ViewlessConcurrentHashMap<>();
        viewed.putAll(CONTENT);
        final ConcurrentHashMapKeySetView<String, Boolean> newKeySet = ViewlessConcurrentHashMap.newKeySet();
        newKeySet.addAll(KEYS);
        cases.put("viewless-map", viewless);
        cases.put("object-set", set);
        cases.put("key-set-view-mapped-value", viewed.keySet(KEY_SET_MAPPED_VALUE));
        cases.put("key-set-view-new", newKeySet);
        cases.put("values-view", viewed.values());
        cases.put("entry-set-view", viewed.entrySet());
        cases.put("table-policy", nonDefaultPolicy());
        final IntIntConcurrentHashMap intIntMap = new IntIntConcurrentHashMap(nonDefaultPolicy());
        intIntMap.put(1, 10);
        intIntMap.put(2, 20);
        intIntMap.put(3, 30);
        cases.put("int-int-map", intIntMap);
        final IntLongConcurrentHashMap intLongMap = new IntLongConcurrentHashMap();
        intLongMap.put(1, 10L);
        intLongMap.put(2, 20L);
        intLongMap.put(3, 30L);
        cases.put("int-long-map", intLongMap);
        final IntDoubleConcurrentHashMap intDoubleMap = new IntDoubleConcurrentHashMap();
        intDoubleMap.put(1, 10.5);
        intDoubleMap.put(2, 20.5);
        intDoubleMap.put(3, 30.5);
        cases.put("int-double-map", intDoubleMap);
        final IntObjectConcurrentHashMap<String> intObjectMap = new IntObjectConcurrentHashMap<>();
        intObjectMap.put(1, "one");
        intObjectMap.put(2, "two");
        intObjectMap.put(3, "three");
        cases.put("int-object-map", intObjectMap);
        final LongIntConcurrentHashMap longIntMap = new LongIntConcurrentHashMap();
        longIntMap.put(1L, 10);
        longIntMap.put(2L, 20);
        longIntMap.put(3L, 30);
        cases.put("long-int-map", longIntMap);
        final LongLongConcurrentHashMap longLongMap = new LongLongConcurrentHashMap();
        longLongMap.put(1L, 10L);
        longLongMap.put(2L, 20L);
        longLongMap.put(3L, 30L);
        cases.put("long-long-map", longLongMap);
        final LongDoubleConcurrentHashMap longDoubleMap = new LongDoubleConcurrentHashMap();
        longDoubleMap.put(1L, 10.5);
        longDoubleMap.put(2L, 20.5);
        longDoubleMap.put(3L, 30.5);
        cases.put("long-double-map", longDoubleMap);
        final LongObjectConcurrentHashMap<String> longObjectMap = new LongObjectConcurrentHashMap<>(nonDefaultPolicy());
        longObjectMap.put(1L, "one");
        longObjectMap.put(2L, "two");
        longObjectMap.put(3L, "three");
        cases.put("long-object-map", longObjectMap);
        final IntConcurrentHashSet intSet = new IntConcurrentHashSet(nonDefaultPolicy());
        intSet.add(1);
        intSet.add(2);
        intSet.add(3);
        cases.put("int-set", intSet);
        final LongConcurrentHashSet longSet = new LongConcurrentHashSet();
        longSet.add(1L);
        longSet.add(2L);
        longSet.add(3L);
        cases.put("long-set", longSet);
        return cases;
    }

    private static TablePolicy policyOf(Object restored) {
        if (restored instanceof AbstractJavaUtilConcurrentHashMap<?, ?> map) {
            return map.policy();
        }
        if (restored instanceof AbstractObjectConcurrentHashSet<?> set) {
            return set.policy();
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

    private static <T> T readAs(String name, Class<T> type) throws IOException, ClassNotFoundException {
        return type.cast(read(name));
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
