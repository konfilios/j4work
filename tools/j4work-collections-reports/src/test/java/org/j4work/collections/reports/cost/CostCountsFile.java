package org.j4work.collections.reports.cost;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.j4work.collections.reports.RepositoryRoot;

/**
 * Reads the committed data file {@code data/cost/cost-counts.json} for the tests of the cost counts and of the pages
 * that quote it.
 */
final class CostCountsFile {

    static final Path DATA = Path.of("data", "cost", "cost-counts.json");

    private static final Pattern RECORD = Pattern.compile("\\{\"id\": \"([a-z-]+)\", \"classes\": (\\d+), "
            + "\"methods\": (\\d+), \"public\": (\\d+), \"protected\": (\\d+), \"packagePrivate\": (\\d+), "
            + "\"private\": (\\d+), \"constructors\": (\\d+), \"codeLines\": (\\d+)\\}");

    private CostCountsFile() {
    }

    /**
     * The text of the file.
     */
    static String text() throws IOException {
        return Files.readString(RepositoryRoot.resolve(DATA.toString()));
    }

    /**
     * The numbers of every scope in the order of the file: classes, methods, public, protected, package-private,
     * private, constructors, code lines.
     */
    static Map<String, List<Integer>> numbers() throws IOException {
        final Matcher matcher = RECORD.matcher(text());
        final Map<String, List<Integer>> scopes = new LinkedHashMap<>();
        while (matcher.find()) {
            final List<Integer> numbers = new ArrayList<>();
            for (int group = 2; group <= matcher.groupCount(); group++) {
                numbers.add(Integer.valueOf(matcher.group(group)));
            }
            scopes.put(matcher.group(1), numbers);
        }
        return scopes;
    }

    /**
     * The counts of every scope.
     */
    static List<ScopeCounts> scopes() throws IOException {
        final List<ScopeCounts> scopes = new ArrayList<>();
        for (final Map.Entry<String, List<Integer>> scope : numbers().entrySet()) {
            final List<Integer> n = scope.getValue();
            scopes.add(new ScopeCounts(scope.getKey(), n.get(0), n.get(2), n.get(3), n.get(4), n.get(5), n.get(6),
                    n.get(7)));
        }
        return scopes;
    }

    /**
     * One number of one scope; the column is one of the names of the data file.
     */
    static int number(String scope, String column) throws IOException {
        final List<String> columns = List.of("classes", "methods", "public", "protected", "packagePrivate", "private",
                "constructors", "codeLines");
        final int index = columns.indexOf(column);
        if (index < 0) {
            throw new IllegalArgumentException("no column " + column + " in " + columns);
        }
        final List<Integer> numbers = numbers().get(scope);
        if (numbers == null) {
            throw new IllegalArgumentException("no scope " + scope + " in " + DATA);
        }
        return numbers.get(index);
    }
}
