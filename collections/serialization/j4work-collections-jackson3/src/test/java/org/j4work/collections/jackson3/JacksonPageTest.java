package org.j4work.collections.jackson3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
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
import org.j4work.collections.primitive.map.IntDoubleMap;
import org.j4work.collections.primitive.map.IntLongMap;
import org.j4work.collections.primitive.map.IntObjectMap;
import org.j4work.collections.primitive.set.IntSet;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Gate: the page {@code docs/using/jackson.md} shows the JSON that the module writes for each kind, the two ways of
 * registering the module, the version of {@code jackson-databind} that the root pom names, and states the behaviours
 * of reading that each test below checks against the code.
 *
 * <p>Each statement of the page is pinned to a constant here, so that the page cannot drift from what the module does.
 */
class JacksonPageTest {

    private static final String PAGE = "docs/using/jackson.md";

    private static final String REGISTER_EXPLICITLY =
            "JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsModule()).build();";

    private static final String REGISTER_BY_DISCOVERY =
            "JsonMapper mapper = JsonMapper.builder().findAndAddModules().build();";

    private static final String DATABIND_VERSION = "3.3.0";

    private static final String VERSION_SENTENCE =
            "The module is built and tested against `jackson-databind` " + DATABIND_VERSION + ".";

    private static final String DATABIND_PROPERTY =
            "<jackson-databind.version>" + DATABIND_VERSION + "</jackson-databind.version>";

    private static final String DUPLICATE_SENTENCE = "A key that occurs twice in the JSON object is refused";

    private static final String SAME_NUMBER_SENTENCE = "`{\"1\":10,\"01\":20}` is refused.";

    private static final String REPEATED_ELEMENT_SENTENCE =
            "A set accepts an element that occurs twice in the array";

    private static final String LAST_VALUE_SENTENCE = "the last value is kept";

    private static final String NOT_A_NUMBER_EXAMPLE = "`{\"1\":\"NaN\"}`";

    private static final Pattern TABLE_ROW = Pattern.compile("^\\| `([^`]+)` \\| `([^`]+)` \\|$", Pattern.MULTILINE);

    private final JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsModule()).build();

    @Test
    void theTableShowsTheJsonThatTheModuleWritesForEveryKind() throws IOException {
        final Map<String, Object> kinds = new LinkedHashMap<>();
        kinds.put("IntIntMap", withEntry(new IntIntConcurrentHashMap(), 1, 10));
        kinds.put("IntLongMap", withEntry(new IntLongConcurrentHashMap(), 1, 10L));
        kinds.put("IntDoubleMap", withEntry(new IntDoubleConcurrentHashMap(), 1, 1.5));
        kinds.put("IntObjectMap<String>", withEntry(new IntObjectConcurrentHashMap<String>(), 1, "one"));
        kinds.put("LongIntMap", withEntry(new LongIntConcurrentHashMap(), 10_000_000_000L, 1));
        kinds.put("LongLongMap", withEntry(new LongLongConcurrentHashMap(), 10_000_000_000L, 10L));
        kinds.put("LongDoubleMap", withEntry(new LongDoubleConcurrentHashMap(), 10_000_000_000L, 1.5));
        kinds.put("LongObjectMap<String>",
                withEntry(new LongObjectConcurrentHashMap<String>(), 10_000_000_000L, "one"));
        final IntConcurrentHashSet intSet = new IntConcurrentHashSet();
        intSet.add(1);
        kinds.put("IntSet", intSet);
        final LongConcurrentHashSet longSet = new LongConcurrentHashSet();
        longSet.add(10_000_000_000L);
        kinds.put("LongSet", longSet);

        final Map<String, String> pageRows = tableRows();
        assertEquals(kinds.keySet(), pageRows.keySet(), "the table of the page names the ten kinds");
        for (final Map.Entry<String, Object> kind : kinds.entrySet()) {
            final String json = mapper.writeValueAsString(kind.getValue());
            assertEquals(pageRows.get(kind.getKey()), json, "the page shows another JSON for " + kind.getKey());
            assertEquals(kind.getValue(), mapper.readValue(json, kind.getValue().getClass()));
        }
    }

    @Test
    void theExamplesOfRegisteringTheModuleWork() throws IOException {
        final String text = pageText();
        assertTrue(text.contains(REGISTER_EXPLICITLY), "the page lacks: " + REGISTER_EXPLICITLY);
        assertTrue(text.contains(REGISTER_BY_DISCOVERY), "the page lacks: " + REGISTER_BY_DISCOVERY);
        final JsonMapper explicit = JsonMapper.builder().addModule(new J4workCollectionsModule()).build();
        final JsonMapper discovered = JsonMapper.builder().findAndAddModules().build();
        for (final JsonMapper registered : new JsonMapper[] {explicit, discovered}) {
            final IntLongMap map = withEntry(new IntLongConcurrentHashMap(), 1, 10L);
            assertEquals("{\"1\":10}", registered.writeValueAsString(map));
        }
    }

    @Test
    void thePageNamesTheVersionOfDatabindThatTheRootPomNames() throws IOException {
        assertTrue(pageText().replace("\n", " ").contains(VERSION_SENTENCE), "the page lacks: " + VERSION_SENTENCE);
        assertTrue(Files.readString(root().resolve("pom.xml")).contains(DATABIND_PROPERTY),
                "the root pom does not name " + DATABIND_PROPERTY);
    }

    @Test
    void aDuplicateKeyIsRefusedAndTwoNamesOfOneNumberAreOneKey() throws IOException {
        assertTrue(pageText().replace("\n", " ").contains(DUPLICATE_SENTENCE), "the page lacks: " + DUPLICATE_SENTENCE);
        assertTrue(pageText().contains(SAME_NUMBER_SENTENCE), "the page lacks: " + SAME_NUMBER_SENTENCE);
        for (final String json : new String[] {"{\"1\":10,\"1\":20}", "{\"1\":10,\"01\":20}"}) {
            final JacksonException exception =
                    assertThrows(JacksonException.class, () -> mapper.readValue(json, IntLongMap.class));
            assertTrue(exception.getMessage().contains("Duplicate key 1"), exception.getMessage());
            assertTrue(exception.getMessage().contains("IntLongMap"), exception.getMessage());
        }
    }

    @Test
    void aSetAcceptsARepeatedElement() throws IOException {
        assertTrue(pageText().replace("\n", " ").contains(REPEATED_ELEMENT_SENTENCE),
                "the page lacks: " + REPEATED_ELEMENT_SENTENCE);
        final IntSet read = mapper.readValue("[1,1,2]", IntSet.class);
        assertEquals(2, read.size());
    }

    @Test
    void anObjectMapKeepsTheLastValueOfADuplicateKey() throws IOException {
        assertTrue(pageText().replace("\n", " ").contains(LAST_VALUE_SENTENCE),
                "the page lacks: " + LAST_VALUE_SENTENCE);
        final ViewlessConcurrentHashMap<String, Integer> read = mapper.readValue(
                "{\"a\":1,\"a\":2}", new TypeReference<ViewlessConcurrentHashMap<String, Integer>>() { });
        assertEquals(2, read.get("a"));
        final ObjectConcurrentHashSet<String> set = new ObjectConcurrentHashSet<>();
        set.add("a");
        assertEquals("[\"a\"]", mapper.writeValueAsString(set));
    }

    @Test
    void aDoubleThatIsNotANumberIsWrittenAsAStringAndReadBack() throws IOException {
        assertTrue(pageText().contains(NOT_A_NUMBER_EXAMPLE), "the page lacks: " + NOT_A_NUMBER_EXAMPLE);
        final IntDoubleMap map = new IntDoubleConcurrentHashMap();
        map.put(1, Double.NaN);
        assertEquals("{\"1\":\"NaN\"}", mapper.writeValueAsString(map));
        assertTrue(Double.isNaN(mapper.readValue("{\"1\":\"NaN\"}", IntDoubleMap.class).getOrDefault(1, 0.0)));
    }

    @Test
    void aNullForAnObjectValueFollowsTheContentNullsSetting() {
        assertEquals(0, mapper.readValue("{\"names\":{\"1\":null}}", Skipping.class).names().size());
        final Emptying emptied = mapper.readValue("{\"names\":{\"1\":null}}", Emptying.class);
        assertEquals("", emptied.names().getOrDefault(1, "absent"));
        final JacksonException failed =
                assertThrows(JacksonException.class, () -> mapper.readValue("{\"names\":{\"1\":null}}", Failing.class));
        assertTrue(failed.getMessage().contains("1"), failed.getMessage());
        final TypeReference<IntObjectMap<Object>> type = new TypeReference<>() { };
        assertThrows(JacksonException.class, () -> mapper.readValue("{\"1\":null}", type));
    }

    @Test
    void updatingAddsTheInputToTheExistingCollectionAndTheInputWinsForAKeyInBoth() {
        final IntLongMap existing = withEntry(new IntLongConcurrentHashMap(), 1, 10L);
        existing.put(3, 30L);
        mapper.readerForUpdating(existing).readValue("{\"2\":20,\"3\":31}");
        assertEquals(3, existing.size());
        assertEquals(31L, existing.getOrDefault(3, -1L));
        assertThrows(JacksonException.class, () -> mapper.readerForUpdating(existing).readValue("{\"4\":1,\"4\":2}"));
    }

    @Test
    void aCollectionThatIsChangedWhileItIsWrittenGivesWellFormedJson() throws InterruptedException {
        final IntLongMap map = new IntLongConcurrentHashMap();
        final AtomicBoolean done = new AtomicBoolean();
        final Thread writer = new Thread(() -> {
            for (int key = 0; key < 20_000; key++) {
                map.put(key, key * 10L);
            }
            done.set(true);
        });
        writer.start();
        while (!done.get()) {
            final String json = mapper.writeValueAsString(map);
            final Map<String, Object> written = mapper.readValue(json, new TypeReference<>() { });
            for (final Map.Entry<String, Object> entry : written.entrySet()) {
                assertEquals(Long.parseLong(entry.getKey()) * 10L, ((Number) entry.getValue()).longValue());
            }
        }
        writer.join();
        assertFalse(map.isEmpty());
    }

    private static <M extends IntLongMap> M withEntry(M map, int key, long value) {
        map.put(key, value);
        return map;
    }

    private static IntIntConcurrentHashMap withEntry(IntIntConcurrentHashMap map, int key, int value) {
        map.put(key, value);
        return map;
    }

    private static IntDoubleConcurrentHashMap withEntry(IntDoubleConcurrentHashMap map, int key, double value) {
        map.put(key, value);
        return map;
    }

    private static <V> IntObjectConcurrentHashMap<V> withEntry(IntObjectConcurrentHashMap<V> map, int key, V value) {
        map.put(key, value);
        return map;
    }

    private static LongIntConcurrentHashMap withEntry(LongIntConcurrentHashMap map, long key, int value) {
        map.put(key, value);
        return map;
    }

    private static LongLongConcurrentHashMap withEntry(LongLongConcurrentHashMap map, long key, long value) {
        map.put(key, value);
        return map;
    }

    private static LongDoubleConcurrentHashMap withEntry(LongDoubleConcurrentHashMap map, long key, double value) {
        map.put(key, value);
        return map;
    }

    private static <V> LongObjectConcurrentHashMap<V> withEntry(LongObjectConcurrentHashMap<V> map, long key, V value) {
        map.put(key, value);
        return map;
    }

    private static Map<String, String> tableRows() throws IOException {
        final Map<String, String> rows = new LinkedHashMap<>();
        final Matcher matcher = TABLE_ROW.matcher(pageText());
        while (matcher.find()) {
            rows.put(matcher.group(1), matcher.group(2));
        }
        return rows;
    }

    private static Path root() {
        final String root = System.getProperty("j4work.repo.root");
        assertFalse(root == null || root.isBlank(),
                "the system property j4work.repo.root is not set; the surefire configuration of the root pom sets it");
        return Path.of(root);
    }

    private static String pageText() throws IOException {
        return Files.readString(root().resolve(PAGE));
    }

    record Skipping(@JsonSetter(contentNulls = Nulls.SKIP) IntObjectMap<String> names) {
    }

    record Emptying(@JsonSetter(contentNulls = Nulls.AS_EMPTY) IntObjectMap<String> names) {
    }

    record Failing(@JsonSetter(contentNulls = Nulls.FAIL) IntObjectMap<String> names) {
    }
}
