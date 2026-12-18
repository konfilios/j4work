package org.j4work.collections.eclipse.jackson3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.eclipse.collections.impl.map.mutable.primitive.IntLongHashMap;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntDoubleConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntIntConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntLongConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongDoubleConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongIntConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongLongConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseIntConcurrentHashSet;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseLongConcurrentHashSet;
import org.junit.jupiter.api.Test;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.datatype.eclipsecollections.EclipseCollectionsModule;
import tools.jackson.datatype.eclipsecollections.util.ImplementationTypes;

/**
 * Gate: the sections "Eclipse Collections adapters" and "fastutil adapters" of {@code docs/using/jackson-adapters.md}
 * and the page {@code docs/design/jackson-support.md} state what this test finds in the code. The table of ten classes
 * is executed row by row, the registration examples and the dependency are compared with the module, and what the pages
 * say about Jackson's own Eclipse Collections module is run against it. The behaviours of reading (a duplicate key, a
 * null value, the other kinds of input) are pinned by {@code EclipseKindsJsonTest}, {@code ObjectValuedMapJsonTest},
 * {@code WithoutTheModuleTest} and {@code BesideJacksonEclipseModuleTest}; this test ties the sentences of the pages
 * to them.
 */
class JacksonPagesTest {

    private static final String USING_PAGE = "docs/using/jackson-adapters.md";

    private static final String DESIGN_PAGE = "docs/design/jackson-support.md";

    private static final String REGISTER_EXPLICITLY =
            "JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsEclipseModule()).build();";

    private static final String ARTIFACT_ID = "j4work-collections-eclipse-jackson3";

    private static final Pattern TABLE_ROW =
            Pattern.compile("^\\| `(Eclipse[A-Za-z]+)(?:<String>)?` \\| [^|]+ \\| `([^`]+)` \\|$", Pattern.MULTILINE);

    private static final List<String> USING_SENTENCES = List.of(
            "A key that occurs twice in the JSON object keeps the last value, and a JSON `null` as the value of an "
                    + "object-valued map is stored.",
            "it differs on purpose from the primitive maps of this library, which refuse a duplicate key and never "
                    + "store a null",
            "Without this module, Jackson reads one of the ten classes as a bean.",
            "gives a map of size 0, and a primitive set read from `[1,2]` is refused",
            "This holds also when only Jackson's own Eclipse Collections module is registered, and a primitive map is "
                    + "written as `{\"empty\":false}`.",
            "they are a `java.util.Map` and a `java.util.Set`, which Jackson writes and reads as it does any other",
            "so both modules can be registered with one mapper, in either order",
            "A class is written when it is one of the ten or a subclass of one, and read only when exactly that "
                    + "class is asked for.",
            "neither needed reachability metadata from the jars of the library");

    private static final List<String> DESIGN_SENTENCES = List.of(
            "`jackson-datatype-eclipse-collections`, version 3.3.0",
            "`EclipseCollectionsSerializers` chooses a serializer by interface",
            "which accepts a class only if it is not an interface and its name begins with `org.eclipse.collections.`",
            "A primitive adapter map is therefore read from `{\"1\":10,\"2\":20}` as an empty map and no error is "
                    + "reported",
            "a primitive adapter set read from `[1,2]` is refused with a `MismatchedInputException`",
            "how much faster that is has not been measured, and this page makes no claim about it.",
            "Such an artifact can be added without changing the JSON",
            "The artifact does not depend on Jackson's Eclipse Collections module.",
            "A collection is written by matching its type, so a subclass of a supported class is written as its "
                    + "parent is",
            "A reader that wants another one constructs the collection with that policy and reads into it with "
                    + "`readerForUpdating`.");

    private final JsonMapper ours = JsonMapper.builder().addModule(new J4workCollectionsEclipseModule()).build();

    private final JsonMapper plain = JsonMapper.builder().build();

    private final JsonMapper jacksons = JsonMapper.builder().addModule(new EclipseCollectionsModule()).build();

    @Test
    void theTableShowsTheJsonOfEachOfTheTenClasses() throws IOException {
        final Map<String, Class<?>> classes = new LinkedHashMap<>();
        classes.put("EclipseIntIntConcurrentHashMap", EclipseIntIntConcurrentHashMap.class);
        classes.put("EclipseIntLongConcurrentHashMap", EclipseIntLongConcurrentHashMap.class);
        classes.put("EclipseIntDoubleConcurrentHashMap", EclipseIntDoubleConcurrentHashMap.class);
        classes.put("EclipseIntObjectConcurrentHashMap", EclipseIntObjectConcurrentHashMap.class);
        classes.put("EclipseLongIntConcurrentHashMap", EclipseLongIntConcurrentHashMap.class);
        classes.put("EclipseLongLongConcurrentHashMap", EclipseLongLongConcurrentHashMap.class);
        classes.put("EclipseLongDoubleConcurrentHashMap", EclipseLongDoubleConcurrentHashMap.class);
        classes.put("EclipseLongObjectConcurrentHashMap", EclipseLongObjectConcurrentHashMap.class);
        classes.put("EclipseIntConcurrentHashSet", EclipseIntConcurrentHashSet.class);
        classes.put("EclipseLongConcurrentHashSet", EclipseLongConcurrentHashSet.class);
        final Map<String, String> rows = new LinkedHashMap<>();
        final Matcher matcher = TABLE_ROW.matcher(page(USING_PAGE));
        while (matcher.find()) {
            rows.put(matcher.group(1), matcher.group(2));
        }
        assertEquals(classes.keySet(), rows.keySet(), "the table of the page names the ten classes");
        for (final Map.Entry<String, Class<?>> kind : classes.entrySet()) {
            final String json = rows.get(kind.getKey());
            final Object read = ours.readValue(json, kind.getValue());
            assertEquals(kind.getValue(), read.getClass(), kind.getKey());
            assertEquals(json, ours.writeValueAsString(read), kind.getKey());
        }
    }

    @Test
    void theRegistrationAndTheDependencyOfThePageAreTheOnesOfTheModule() throws IOException {
        final String text = page(USING_PAGE);
        assertTrue(text.contains(REGISTER_EXPLICITLY), "the page lacks: " + REGISTER_EXPLICITLY);
        assertTrue(text.contains("<artifactId>" + ARTIFACT_ID + "</artifactId>"));
        assertTrue(text.contains("or by discovery with `findAndAddModules()`. Two instances of the module register "
                + "once."));
        assertTrue(Files.readString(root().resolve("collections/serialization/" + ARTIFACT_ID + "/pom.xml"))
                .contains("<artifactId>" + ARTIFACT_ID + "</artifactId>"));
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap();
        map.put(1, 10L);
        for (final JsonMapper registered : List.of(ours, JsonMapper.builder().findAndAddModules().build())) {
            assertEquals("{\"1\":10}", registered.writeValueAsString(map));
        }
    }

    @Test
    void theSentencesOfTheUsingPageAreThereAndTheirBehaviourIsRun() throws IOException {
        assertContainsAll(page(USING_PAGE), USING_SENTENCES);
        final EclipseIntObjectConcurrentHashMap<String> read = ours.readValue("{\"1\":\"a\",\"1\":null,\"2\":\"b\"}",
                new TypeReference<EclipseIntObjectConcurrentHashMap<String>>() { });
        assertEquals(2, read.size());
        assertNull(read.get(1));
        assertTrue(read.containsKey(1));
        for (final JsonMapper without : List.of(plain, jacksons)) {
            assertEquals(0, without.readValue("{\"1\":10,\"2\":20}", EclipseIntLongConcurrentHashMap.class).size());
        }
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap();
        map.put(1, 10L);
        assertEquals("{\"empty\":false}", plain.writeValueAsString(map));
    }

    @Test
    void theSentencesOfTheDesignPageAreThereAndWhatTheyAssertAboutJacksonsModuleIsRun() throws IOException {
        assertContainsAll(page(DESIGN_PAGE).replace("\n", " "), DESIGN_SENTENCES);
        assertTrue(Files.readString(root().resolve("pom.xml"))
                .contains("<jackson-datatypes-collections.version>3.3.0</jackson-datatypes-collections.version>"));
        assertFalse(ImplementationTypes.isEclipseImplementationClass(EclipseIntLongConcurrentHashMap.class));
        assertTrue(ImplementationTypes.isEclipseImplementationClass(IntLongHashMap.class));
        assertTrue(EclipseIntLongConcurrentHashMap.class.getName().startsWith("org.j4work.collections.chm.eclipse."));
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap();
        map.put(1, 10L);
        map.put(2, 20L);
        assertEquals(ours.readTree(ours.writeValueAsString(map)), jacksons.readTree(jacksons.writeValueAsString(map)));
        assertNotEquals(ours.writeValueAsString(map), plain.writeValueAsString(map));
    }

    @Test
    void aCollectionWithAnotherTablePolicyIsFilledThroughReaderForUpdating() {
        final EclipseIntLongConcurrentHashMap existing = new EclipseIntLongConcurrentHashMap(TablePolicy.SMALL);
        final EclipseIntLongConcurrentHashMap result =
                (EclipseIntLongConcurrentHashMap) ours.readerForUpdating(existing).readValue("{\"1\":10,\"2\":20}");
        assertSame(existing, result);
        assertEquals(2, existing.size());
        assertEquals(10L, existing.get(1));
        assertEquals(20L, existing.get(2));
    }

    @Test
    void theUsingPageLinksTheDesignPageAndTheDesignPageIsLinkedFromTheOthers() throws IOException {
        assertTrue(page(USING_PAGE).contains("(../design/jackson-support.md)"));
        assertTrue(page("docs/design/README.md").contains("[Jackson support](jackson-support.md)"));
        assertTrue(page("docs/design/eclipse-collections-adapters.md").contains("(jackson-support.md)"));
        assertTrue(page("docs/design/fastutil-adapters.md").contains("(jackson-support.md)"));
    }

    private static void assertContainsAll(String text, List<String> sentences) {
        final String flat = text.replace("\n", " ");
        for (final String sentence : sentences) {
            assertTrue(flat.contains(sentence), "the page lacks: " + sentence);
        }
    }

    private static String page(String relative) throws IOException {
        final String root = System.getProperty("j4work.repo.root");
        assertFalse(root == null || root.isBlank(), "the system property j4work.repo.root is not set");
        return Files.readString(Path.of(root).resolve(relative));
    }

    private static Path root() {
        return Path.of(System.getProperty("j4work.repo.root"));
    }
}
