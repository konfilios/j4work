package org.j4work.collections.eclipse.jackson2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.eclipsecollections.EclipseCollectionsModule;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.eclipse.collections.api.map.primitive.MutableIntLongMap;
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

    private static final String ARTIFACT_ID = "j4work-collections-eclipse-jackson2";

    private static final Pattern TABLE_ROW =
            Pattern.compile("^\\| `(Eclipse[A-Za-z]+)(?:<String>)?` \\| [^|]+ \\| `([^`]+)` \\|$", Pattern.MULTILINE);

    private static final List<String> USING_SENTENCES = List.of(
            "A key that occurs twice in the JSON object keeps the last value, and a JSON `null` as the value of an "
                    + "object-valued map is stored.",
            "A class is written when it is one of the ten or a subclass of one, and read only when exactly that "
                    + "class is asked for.",
            "That is the behaviour of Jackson 3. Jackson 2 refuses where Jackson 3 reads an empty map, because it "
                    + "fails on an unknown property by default:",
            "throws an `UnrecognizedPropertyException`, with a plain mapper and with only Jackson's own Eclipse "
                    + "Collections module.",
            "A primitive set read from `[1,2]` is refused with a `MismatchedInputException`, and a primitive map is "
                    + "written as `{\"empty\":false}`, as in Jackson 3.",
            "Jackson's module for 2.x reads the interfaces of Eclipse Collections, such as `MutableIntLongMap`, and "
                    + "refuses their concrete classes, such as `IntLongHashMap`.",
            "With the Jackson 2 artifact this module and Jackson's own can be registered with one mapper in either "
                    + "order, as with Jackson 3.",
            "The Jackson 2 artifacts need none either. The natively compiled tests round trip our own kinds with "
                    + "`J4workCollectionsModule` and the ten Eclipse adapter classes with "
                    + "`J4workCollectionsEclipseModule`, both found by `findAndAddModules()`, and the twenty-two "
                    + "fastutil classes with a plain Jackson 2 mapper, with no metadata from the jars of the library.");

    private static final List<String> DESIGN_SENTENCES = List.of(
            "Two things differ. Where Jackson 3 reads a primitive adapter map from `{\"1\":10,\"2\":20}` as an empty "
                    + "map, Jackson 2 refuses the input with an `UnrecognizedPropertyException`, because Jackson 2 "
                    + "fails on an unknown property by default and Jackson 3 does not.",
            "Jackson's Eclipse Collections module of the 2.x line reads the interfaces of Eclipse Collections only: it "
                    + "reads `MutableIntLongMap` and refuses the concrete class `IntLongHashMap`.",
            "Neither is a defect of the adapters, because Eclipse's own `IntLongHashMap` is refused in the same way.",
            "A primitive adapter set read from `[1,2]` and a primitive adapter map written without a module are the "
                    + "same in both lines: the set is refused with a `MismatchedInputException` and the map is "
                    + "written as `{\"empty\":false}`.",
            "The same holds for a mapper with only Jackson's own Eclipse Collections module, and we leave it so.");

    private final JsonMapper ours = JsonMapper.builder().addModule(new J4workCollectionsEclipseModule()).build();

    private final JsonMapper plain = JsonMapper.builder().build();

    private final JsonMapper jacksons = JsonMapper.builder().addModule(new EclipseCollectionsModule()).build();

    private final JsonMapper jacksonsThenOurs =
            JsonMapper.builder()
                    .addModules(new EclipseCollectionsModule(), new J4workCollectionsEclipseModule()).build();

    private final JsonMapper oursThenJacksons =
            JsonMapper.builder()
                    .addModules(new J4workCollectionsEclipseModule(), new EclipseCollectionsModule()).build();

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
    void theRegistrationOfThePageWorksWithTheModuleOfThisLine() throws IOException {
        final String text = page(USING_PAGE);
        assertTrue(text.contains(REGISTER_EXPLICITLY), "the page lacks: " + REGISTER_EXPLICITLY);
        assertTrue(text.contains("or by discovery with `findAndAddModules()`. Two instances of the module register "
                + "once."));
        assertTrue(Files.readString(root().resolve("collections/serialization/" + ARTIFACT_ID + "/pom.xml"))
                .contains("<artifactId>" + ARTIFACT_ID + "</artifactId>"));
        assertTrue(page("docs/using/jackson.md").contains("`" + ARTIFACT_ID + "`"));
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
        assertDifferencesBetweenTheLines();
        for (final JsonMapper both : List.of(jacksonsThenOurs, oursThenJacksons)) {
            assertEquals(10L, both.readValue("{\"1\":10}", EclipseIntLongConcurrentHashMap.class).get(1));
            assertEquals(1, both.readValue("{\"1\":10}", MutableIntLongMap.class).size());
        }
    }

    @Test
    void theSentencesOfTheDesignPageAreThereAndWhatTheyAssertAboutJacksonsModuleIsRun() throws IOException {
        assertContainsAll(page(DESIGN_PAGE), DESIGN_SENTENCES);
        assertDifferencesBetweenTheLines();
    }

    private void assertDifferencesBetweenTheLines() throws IOException {
        for (final JsonMapper without : List.of(plain, jacksons)) {
            assertThrows(UnrecognizedPropertyException.class,
                    () -> without.readValue("{\"1\":10,\"2\":20}", EclipseIntLongConcurrentHashMap.class));
            assertThrows(MismatchedInputException.class,
                    () -> without.readValue("[1,2]", EclipseIntConcurrentHashSet.class));
        }
        assertThrows(UnrecognizedPropertyException.class,
                () -> plain.readValue("{\"1\":10,\"2\":20}", IntLongHashMap.class));
        assertThrows(UnrecognizedPropertyException.class,
                () -> jacksons.readValue("{\"1\":10,\"2\":20}", IntLongHashMap.class));
        assertEquals(2, jacksons.readValue("{\"1\":10,\"2\":20}", MutableIntLongMap.class).size());
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap();
        map.put(1, 10L);
        assertEquals("{\"empty\":false}", plain.writeValueAsString(map));
    }

    @Test
    void aCollectionWithAnotherTablePolicyIsFilledThroughReaderForUpdating() throws IOException {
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
