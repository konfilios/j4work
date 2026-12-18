package org.j4work.collections.reports.scorecard.time;

import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import org.j4work.collections.measurement.format.ValueKind;
import org.j4work.collections.reports.scorecard.space.ShapeSentences;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * What the pages of the time scorecard say about the shape of a page: which shapes a family has, how a shape is named
 * in a title, and the sentences of a page of a map with primitive values (its generic alternative, the overwrite of the
 * Eclipse Collections maps, the rows that are absent) and the table of the family page that lists those pages by key
 * kind and value kind. A page of an object-valued shape says none of this, as it never did.
 */
final class TimePageShapes {

    private static final String MAP = "map";
    private static final List<KeyKind> PAGE_KEY_KINDS = List.of(KeyKind.OBJECT, KeyKind.INT, KeyKind.LONG);
    private static final String NO_PAGE = "-";
    private static final String ABSENT_HEADING = "## Rows that are absent";
    private static final String ECLIPSE_PUT = "The put of an Eclipse Collections map with primitive values returns no "
            + "previous value, so its overwrite is timed without one.";

    /**
     * The stems of the pages of one shape and the words that name them in the table.
     */
    private static final List<String> PAGE_STEMS = List.of("lookup", "update", "structure", "threads", "tail",
            "radar");
    private static final List<String> PAGE_WORDS = List.of("lookups", "updates", "structure", "threads", "tail",
            "radar");

    private TimePageShapes() {
    }

    /**
     * The shapes a family can have pages for, in page order: every key kind with the object values, and for maps also
     * every primitive value kind of the int and long keys.
     */
    static List<MapShape> shapes(String family) {
        final List<MapShape> shapes = new ArrayList<>();
        for (final KeyKind keyKind : PAGE_KEY_KINDS) {
            for (final ValueKind valueKind : ValueKind.values()) {
                final boolean valueKindOfFamily = MAP.equals(family) || valueKind == ValueKind.OBJECT;
                if (valueKindOfFamily && MapShape.isAllowed(keyKind, valueKind)) {
                    shapes.add(new MapShape(keyKind, valueKind));
                }
            }
        }
        return shapes;
    }

    /**
     * Whether the shape has primitive values.
     */
    static boolean primitiveValued(MapShape shape) {
        return shape.valueKind() != ValueKind.OBJECT;
    }

    /**
     * The name of the shape in a title and a sentence: the key kind, and for primitive values also the value kind.
     */
    static String label(MapShape shape) {
        if (primitiveValued(shape)) {
            return shape.keyKind().label() + ", " + shape.valueKind().label();
        }
        return shape.keyKind().label();
    }

    /**
     * The lines that follow the opening of a page of a primitive-valued shape, empty for any other page: the generic
     * alternative and, on the page of the updates, what the overwrite of an Eclipse Collections map is.
     *
     * @param rows       the rows of the page
     * @param shape      the shape of the page
     * @param updatePage whether the page is the one of the update operations
     */
    static List<String> introLines(List<RowMetadata> rows, MapShape shape, boolean updatePage) {
        if (!primitiveValued(shape)) {
            return List.of();
        }
        final List<String> genericKeys = rows.stream().filter(row -> !row.primitiveKeyed()).map(RowMetadata::key)
                .toList();
        final List<String> lines = new ArrayList<>();
        lines.add(ShapeSentences.genericAlternative(shape, genericKeys));
        lines.add("");
        final boolean eclipse = rows.stream().anyMatch(row -> row.implementation() == Implementation.ECLIPSE
                && row.primitiveKeyed());
        if (updatePage && eclipse) {
            lines.add(ECLIPSE_PUT);
            lines.add("");
        }
        return lines;
    }

    /**
     * The section of the rows that are absent from a page of a primitive-valued shape, because their library has no
     * class of the page's key kind; empty for any other page, and for a page with nothing absent. A row for which
     * {@code onPages} answers false is not named.
     */
    static List<String> absenceLines(MapShape shape, Predicate<String> onPages) {
        final List<String> sentences = new ArrayList<>();
        if (primitiveValued(shape)) {
            for (final RowMetadata row : RowMetadataCatalog.all()) {
                if (MAP.equals(row.family()) && onPages.test(row.key())) {
                    ShapeSentences.absence(row.key(), row.noCounterpart(), shape.keyKind()).ifPresent(sentences::add);
                }
            }
        }
        if (sentences.isEmpty()) {
            return List.of();
        }
        final List<String> lines = new ArrayList<>();
        lines.add(ABSENT_HEADING);
        lines.add("");
        for (final String sentence : sentences) {
            lines.add(sentence);
            lines.add("");
        }
        return lines;
    }

    /**
     * The lines of the table of key kind by value kind on the page of a family, empty unless a primitive-valued shape
     * has pages: each cell links the pages of its shape.
     *
     * @param family     the family
     * @param pageNames  the file names of the pages of the family
     */
    static List<String> indexTable(String family, Set<String> pageNames) {
        final boolean any = shapes(family).stream().anyMatch(shape -> primitiveValued(shape)
                && pageNames.contains(PAGE_STEMS.get(0) + "-" + shape.id() + ".md"));
        if (!any) {
            return List.of();
        }
        final List<String> lines = new ArrayList<>();
        lines.add("The pages of each shape, by the kind of the keys and the kind of the values:");
        lines.add("");
        final StringBuilder head = new StringBuilder("| keys |");
        final StringBuilder rule = new StringBuilder("|---|");
        for (final ValueKind valueKind : ValueKind.values()) {
            head.append(' ').append(valueKind.label()).append(" |");
            rule.append("---|");
        }
        lines.add(head.toString());
        lines.add(rule.toString());
        for (final KeyKind keyKind : PAGE_KEY_KINDS) {
            final StringBuilder line = new StringBuilder("| " + keyKind.label() + " |");
            for (final ValueKind valueKind : ValueKind.values()) {
                line.append(' ').append(cell(keyKind, valueKind, pageNames)).append(" |");
            }
            lines.add(line.toString());
        }
        lines.add("");
        return lines;
    }

    private static String cell(KeyKind keyKind, ValueKind valueKind, Set<String> pageNames) {
        if (!MapShape.isAllowed(keyKind, valueKind)) {
            return NO_PAGE;
        }
        final String id = new MapShape(keyKind, valueKind).id();
        final List<String> links = new ArrayList<>();
        for (int index = 0; index < PAGE_STEMS.size(); index++) {
            final String file = PAGE_STEMS.get(index) + "-" + id + ".md";
            if (pageNames.contains(file)) {
                links.add("[" + PAGE_WORDS.get(index) + "](" + file + ")");
            }
        }
        return links.isEmpty() ? NO_PAGE : String.join(", ", links);
    }
}
