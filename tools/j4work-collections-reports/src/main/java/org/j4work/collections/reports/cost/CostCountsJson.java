package org.j4work.collections.reports.cost;

import java.util.Comparator;
import java.util.List;

/**
 * The text of the data file {@code data/cost/cost-counts.json}: one record per scope, the scopes sorted by id, every
 * record with its fields in a fixed order, two spaces of indentation, a newline at the end, and nothing that depends on
 * the machine or the time.
 */
public final class CostCountsJson {

    /**
     * The schema name written into the file.
     */
    public static final String SCHEMA = "j4work-collections-cost-counts-1";

    private CostCountsJson() {
    }

    /**
     * Renders the counts.
     */
    public static String render(List<ScopeCounts> counts) {
        final List<ScopeCounts> sorted = counts.stream().sorted(Comparator.comparing(ScopeCounts::id)).toList();
        final StringBuilder text = new StringBuilder();
        text.append("{\n  \"schema\": \"").append(SCHEMA).append("\",\n  \"scopes\": [\n");
        for (int index = 0; index < sorted.size(); index++) {
            text.append(record(sorted.get(index)));
            text.append(index < sorted.size() - 1 ? ",\n" : "\n");
        }
        return text.append("  ]\n}\n").toString();
    }

    private static String record(ScopeCounts counts) {
        return "    {\"id\": \"" + counts.id() + "\", \"classes\": " + counts.classes()
                + ", \"methods\": " + counts.methods()
                + ", \"public\": " + counts.publicMethods()
                + ", \"protected\": " + counts.protectedMethods()
                + ", \"packagePrivate\": " + counts.packagePrivateMethods()
                + ", \"private\": " + counts.privateMethods()
                + ", \"constructors\": " + counts.constructors()
                + ", \"codeLines\": " + counts.codeLines() + "}";
    }
}
