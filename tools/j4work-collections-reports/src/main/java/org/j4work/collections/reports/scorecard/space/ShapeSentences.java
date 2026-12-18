package org.j4work.collections.reports.scorecard.space;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The sentences about a map shape that the space pages and the time pages say in the same words: which row is the
 * generic alternative to the primitive-valued maps of a page, and which row is absent from a page because its library
 * has no class of the page's key kind. They are generated from the catalogue, never typed on a page.
 */
public final class ShapeSentences {

    private static final Pattern ABSENT_KEY_KIND = Pattern.compile("no counterpart for (\\w+) keys");
    private static final String SEPARATOR = ": ";

    private ShapeSentences() {
    }

    /**
     * The sentence that names the generic alternative of a primitive-valued page.
     *
     * @param shape       the shape of the page
     * @param genericKeys the rows of the page that box their keys, each written as the implementation label, a space
     *                    and the class name
     */
    public static String genericAlternative(MapShape shape, List<String> genericKeys) {
        return "The values are the same for every row: " + shape.valueKind().label() + ", boxed by the generic rows. "
                + "The generic alternative is " + genericRows(genericKeys) + ".";
    }

    /**
     * The rows that box their keys, named as the alternative one would use otherwise.
     */
    public static String genericRows(List<String> genericKeys) {
        final List<String> names = new ArrayList<>();
        for (final String key : genericKeys) {
            names.add("`" + key + "` over boxed keys and values");
        }
        return names.isEmpty() ? "not part of this page" : String.join(" and ", names);
    }

    /**
     * The sentence for a row that is not on the page of a key kind, empty when the row's statement of absence is not
     * about that key kind.
     *
     * @param rowKey         the implementation label, a space and the class name
     * @param noCounterpart  the statement of the catalogue, {@code no counterpart for <kind> keys: <reason>}
     * @param pageKeyKind    the key kind of the page
     */
    public static Optional<String> absence(String rowKey, String noCounterpart, KeyKind pageKeyKind) {
        final Matcher kind = ABSENT_KEY_KIND.matcher(noCounterpart);
        if (kind.find() && kind.group(1).equals(pageKeyKind.name().toLowerCase(Locale.ROOT))) {
            return Optional.of("`" + rowKey + "` is not on this page: " + reasonOf(noCounterpart) + ".");
        }
        return Optional.empty();
    }

    private static String reasonOf(String noCounterpart) {
        final int colon = noCounterpart.indexOf(SEPARATOR);
        return colon < 0 ? noCounterpart : noCounterpart.substring(colon + SEPARATOR.length());
    }
}
