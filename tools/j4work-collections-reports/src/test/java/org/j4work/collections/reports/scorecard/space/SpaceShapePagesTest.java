package org.j4work.collections.reports.scorecard.space;

import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.reports.RepositoryRoot;
import org.j4work.collections.reports.chart.BarChart;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * The space pages are rendered in memory from the committed run: one map page per shape, each listing only the rows
 * that have cells of its shape, and every absence the run states.
 */
class SpaceShapePagesTest {

    private static final List<String> MAP_SHAPES = List.of("object-keys", "int-keys", "int-keys-int-values",
            "int-keys-long-values", "int-keys-double-values", "long-keys", "long-keys-int-values",
            "long-keys-long-values", "long-keys-double-values", "enum-keys");
    private static final Pattern TABLE_ROW = Pattern.compile("^\\| ([^|]+) \\| ([^|]+) \\|", Pattern.MULTILINE);

    private static ScorecardMarkdown.Site site;
    private static SpaceRun run;

    @BeforeAll
    static void renderTheCommittedRun() throws IOException {
        final Path data = RepositoryRoot.resolve("data", "scorecard");
        final Path file;
        try (Stream<Path> files = Files.list(data)) {
            file = files.filter(path -> path.getFileName().toString().startsWith("space-")).findFirst()
                    .orElseThrow(() -> new IllegalStateException("no committed space run file"));
        }
        final Object document = MiniJson.parse(LegacyNames.read(file));
        run = SpaceRunReader.read(document);
        site = ScorecardMarkdown.render(document, file.getFileName().toString());
    }

    @Test
    void theMapsHaveOnePagePerShapeNamedByTheShapeId() {
        final Set<String> mapPages = new TreeSet<>();
        site.pages().keySet().stream().filter(name -> name.startsWith("maps/") && !name.contains("figures"))
                .forEach(mapPages::add);
        for (final String shape : MAP_SHAPES) {
            assertTrue(mapPages.contains("maps/" + shape + ".md"), shape);
        }
        final String index = site.pages().get("maps/README.md");
        for (final String shape : MAP_SHAPES) {
            assertTrue(index.contains("(" + shape + ".md)"), "the index links " + shape);
        }
    }

    @Test
    void aPageListsOnlyRowsThatHaveCellsOfItsShape() {
        for (final String shape : MAP_SHAPES) {
            final String page = site.pages().get("maps/" + shape + ".md");
            final Matcher row = TABLE_ROW.matcher(page);
            while (row.find()) {
                final String implementation = row.group(1).trim();
                final String name = row.group(2).trim();
                run.row(implementation, name).ifPresent(found -> assertTrue(found.shapeIds().contains(shape),
                        implementation + " " + name + " is listed on " + shape));
            }
        }
    }

    @Test
    void aPrimitiveValuedPageHasOurClassTheOtherLibrariesAndTheGenericAlternative() {
        final String page = site.pages().get("maps/int-keys-int-values.md");

        assertTrue(page.contains("j4work | IntIntConcurrentHashMap"));
        assertTrue(page.contains("fastutil | Int2IntOpenHashMap"));
        assertTrue(page.contains("JDK | ConcurrentHashMap"));
        assertTrue(page.contains("`JDK ConcurrentHashMap` over boxed keys and values"), "the generic alternative");
        assertFalse(page.contains("LongIntConcurrentHashMap"));
    }

    @Test
    void everyAbsenceTheRunStatesIsSaidOnThePagesOfItsKeyKind() {
        assertTrue(site.pages().get("maps/int-keys.md").contains(
                "`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map."));
        assertTrue(site.pages().get("maps/int-keys-long-values.md").contains("`JCTools NonBlockingHashMapLong`"));
        assertFalse(site.pages().get("maps/long-keys.md").contains("NonBlockingHashMapLong` is not on this page"));
        assertTrue(site.pages().get("sets/long-keys.md").contains(
                "`JDK BitSet (dense: bit i for entry i)` is not on this page: BitSet is indexed by int."));
        assertTrue(site.pages().get("sets/long-keys.md").contains("`JCTools NonBlockingSetInt (dense bit set)`"));
        assertEquals(3, run.rows().stream().filter(row -> !row.noCounterpart().isEmpty()).count());
    }

    // ---- compact headers measured: the tick, the notes, the cleared pages ----

    private static final Pattern MARK = Pattern.compile(
            "<rect x=\"(\\d+)\" y=\"(\\d+)\" width=\"3\" height=\"22\" fill=\"#111827\"");
    private static final Pattern BAR = Pattern.compile(
            "<rect x=\"(\\d+)\" y=\"(\\d+)\" width=\"(\\d+)\" height=\"16\"");
    private static final int LABEL_BASELINE = 12;
    private static final int MARK_OVERHANG = 3;

    private static long structure(SpaceRow row, String shape, String sizeClass, String model) {
        return row.cell(shape, sizeClass).orElseThrow().size(model).structureBytes();
    }

    private static int xOfBar(String svg, String label, int[] width) {
        final Matcher text = Pattern.compile("<text x=\"\\d+\" y=\"(\\d+)\"[^>]*>" + Pattern.quote(label) + "</text>")
                .matcher(svg);
        assertTrue(text.find(), label + " has a bar");
        final int barTop = Integer.parseInt(text.group(1)) - LABEL_BASELINE;
        final Matcher bar = BAR.matcher(svg);
        while (bar.find()) {
            if (Integer.parseInt(bar.group(2)) == barTop) {
                width[0] = Integer.parseInt(bar.group(3));
                return Integer.parseInt(bar.group(1));
            }
        }
        throw new AssertionError("no bar at " + barTop);
    }

    @Test
    void noCompactHeadersPageOrFigureIsGenerated() {
        assertTrue(site.pages().keySet().stream().noneMatch(name -> name.contains("compact-headers")));
        assertTrue(site.charts().keySet().stream().noneMatch(name -> name.contains("compact-headers")));
        assertFalse(site.pages().get("maps/README.md").contains("compact-headers.md"));
    }

    @Test
    void everyBytesBarHasATickAtItsCompactValueAndNotAtItsDefaultValue() {
        final String svg = site.charts().get("maps/figures/object-keys-structure-one.svg").svg();
        final SpaceRow row = run.row("JDK", "HashMap").orElseThrow();
        final long current = structure(row, "object-keys", "ONE", "CURRENT");
        final long compact = structure(row, "object-keys", "ONE", "COMPACT");
        assertTrue(compact < current);

        final int[] width = new int[1];
        final int barStart = xOfBar(svg, "HashMap", width);
        final Matcher mark = MARK.matcher(svg);
        int markX = -1;
        final Matcher text = Pattern.compile("<text x=\"\\d+\" y=\"(\\d+)\"[^>]*>HashMap</text>").matcher(svg);
        assertTrue(text.find());
        final int expectedY = Integer.parseInt(text.group(1)) - LABEL_BASELINE - MARK_OVERHANG;
        while (mark.find()) {
            if (Integer.parseInt(mark.group(2)) == expectedY) {
                markX = Integer.parseInt(mark.group(1)) + 1;
            }
        }
        assertTrue(markX > 0, "the bar of HashMap carries a tick");
        final double expected = barStart + (double) width[0] * compact / current;
        assertTrue(Math.abs(markX - expected) <= 2, "the tick is at the compact value: " + markX + " against "
                + expected + ", the bar ends at " + (barStart + width[0]));
        assertTrue(svg.contains(BarChart.TICK_LEGEND), "the legend line");
        assertTrue(site.pages().get("maps/object-keys.md").contains("tick on a bar marks the same structure on JDK 25"),
                "the alternative text");
    }

    @Test
    void aBarWithoutACompactCellHasNoTick() {
        final String svg = site.charts().get("maps/figures/object-keys-structure-one.svg").svg();
        final long bars = BAR.matcher(svg).results().count();
        final long marks = MARK.matcher(svg).results().count();
        final long withCompact = run.rows().stream().filter(row -> "map".equals(row.family()))
                .filter(row -> row.cell("object-keys", "ONE").map(cell -> cell.byModel().containsKey("COMPACT")
                        && cell.size("COMPACT").structureBytes() >= 0 && cell.size("CURRENT").structureBytes() >= 0)
                        .orElse(false))
                .count();

        assertEquals(withCompact, marks, "a tick for each bar that has a compact figure");
        assertTrue(marks <= bars);
    }

    @Test
    void theCompactBytesAreOnlyTheTickAndThePageSaysWhereTheExactFiguresAre() {
        final String page = site.pages().get("maps/object-keys.md");

        assertFalse(page.contains("The same cells on JDK 25 with compact object headers"), "no second table");
        assertTrue(page.contains("its exact bytes are in the run file linked as Data above"));
    }

    /**
     * The page with every run of white space, a wrapped line included, as one space: a note is wrapped at 120 columns,
     * and its words may be split by the wrap anywhere.
     */
    private static String singleLine(String page) {
        return page.replaceAll("\\s+", " ");
    }

    private static Set<String> rowsWithNote(String page, String marker) {
        final Set<String> found = new HashSet<>();
        final Matcher note = Pattern.compile("^- `([^`]+)`: " + Pattern.quote(marker), Pattern.MULTILINE).matcher(page);
        while (note.find()) {
            found.add(note.group(1));
        }
        return found;
    }

    private static String pageOf(String shape) {
        return site.pages().keySet().stream().filter(name -> name.endsWith("/" + shape + ".md")).findFirst()
                .orElseThrow();
    }

    @Test
    void aFootnoteExistsExactlyForTheRowsOfTheTwoListsOfTheRun() {
        final Set<String> shapes = new HashSet<>();
        run.differsOnCompactJdk().forEach(entry -> shapes.add(entry.shape()));
        run.headerModel("COMPACT").notCrossChecked().forEach(entry -> shapes.add(entry.shape()));
        assertFalse(shapes.isEmpty());
        for (final String shape : shapes) {
            for (final String family : List.of("maps", "sets", "lists")) {
                final String file = family + "/" + shape + ".md";
                if (!site.pages().containsKey(file)) {
                    continue;
                }
                final Set<String> differing = new HashSet<>();
                run.differsOnCompactJdk().stream().filter(entry -> entry.shape().equals(shape)
                        && !entry.sizeClass().isEmpty() && onFamily(entry.row(), family)).forEach(
                        entry -> differing.add(entry.row()));
                final Set<String> unchecked = new HashSet<>();
                run.headerModel("COMPACT").notCrossChecked().stream().filter(entry -> entry.shape().equals(shape)
                        && !entry.sizeClass().isEmpty() && onFamily(entry.row(), family)).forEach(
                        entry -> unchecked.add(entry.row()));
                final String page = site.pages().get(file);
                assertEquals(differing, rowsWithNote(page, "On JDK 25 this class is laid out differently"), file);
                assertEquals(unchecked, rowsWithNote(page, "The compact figure of this row"), file);
            }
        }
    }

    private static boolean onFamily(String rowKey, String family) {
        return run.rows().stream().anyMatch(row -> (row.implementation() + " " + row.name()).equals(rowKey)
                && (row.family() + "s").equals(family));
    }

    @Test
    void theFootnotesOfTheRowsOfTheRunNameBothSizesAndTheReason() {
        final String page = singleLine(site.pages().get("maps/object-keys.md"));

        assertTrue(page.contains("- `JDK WeakHashMap`: On JDK 25 this class is laid out differently also without "
                + "compact headers: its structure is 56 B smaller there at every size"), "WeakHashMap");
        assertTrue(page.contains("its structure is 56 B smaller there at every size (176 B against 232 B on JDK 21 "
                + "at EMPTY)."), "a difference that is the same at every size is said once");
        assertTrue(page.contains("- `Scala TrieMap`: The compact figure of this row at EMPTY to MEDIUM has no second "
                + "measurement by JOL on JDK 25"), "TrieMap");
        assertEquals(1, page.split("`JDK WeakHashMap`: On JDK 25", -1).length - 1, "once per row");
        assertFalse(pageOf("long-keys").contains("WeakHashMap`: On JDK 25"), "a note stays on the pages of its row");
    }

    @Test
    void noNotePrintsTwoEqualFiguresAsADifference() {
        final Pattern pair = Pattern.compile("(\\d[\\d.,]* [KMGT]?B) against (\\d[\\d.,]* [KMGT]?B) on JDK 21");
        int notes = 0;
        for (final String page : site.pages().values()) {
            final Matcher matcher = pair.matcher(singleLine(page));
            while (matcher.find()) {
                notes++;
                assertFalse(matcher.group(1).equals(matcher.group(2)), matcher.group());
            }
        }
        assertTrue(notes > 0, "the pages carry such notes");
    }

    @Test
    void twoSizesThatPrintAsTheSameMultipleArePrintedInWholeBytes() {
        assertEquals("50,331,760 B against 50,331,816 B on JDK 21", SpaceJdkNotes.figures(50_331_760L, 50_331_816L));
        assertEquals("176 B against 232 B on JDK 21", SpaceJdkNotes.figures(176L, 232L));
    }

    @Test
    void theClearedPagesOfThePrimitiveValuedMapsHoldTheirShapesOnly() {
        for (final String kind : List.of("int", "long")) {
            final String file = "maps/cleared-" + kind + "-keys-primitive-values.md";
            final String page = site.pages().get(file);
            assertTrue(page != null, file);
            final long charts = Pattern.compile("\\]\\(figures/cleared-" + kind + "-keys-(int|long|double)-values-")
                    .matcher(page).results().count();
            assertTrue(charts > 0 && charts <= 9, file + " has " + charts + " charts");
            assertEquals(charts, Pattern.compile("\\]\\(figures/cleared-").matcher(page).results().count());
            assertTrue(site.pages().get("maps/README.md").contains("(" + file.substring("maps/".length()) + ")"),
                    "indexed in the maps README");
        }
        final String objects = site.pages().get("maps/cleared.md");
        assertFalse(objects.contains("-values-"), "the object-valued page keeps its shapes");
        assertFalse(site.pages().containsKey("sets/cleared-int-keys-primitive-values.md"));
    }
}
