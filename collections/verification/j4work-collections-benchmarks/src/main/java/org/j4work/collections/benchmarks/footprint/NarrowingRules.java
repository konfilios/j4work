package org.j4work.collections.benchmarks.footprint;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Loads the narrowing rules from the resource {@code /scorecard/narrowing-rules.tsv}.
 */
public final class NarrowingRules {

    private static final String RESOURCE = "/scorecard/narrowing-rules.tsv";
    private static final int COLUMNS = 3;
    private static final Pattern LINES = Pattern.compile("\n");
    private static final Pattern PLUS = Pattern.compile("\\+");
    private static final Pattern TAB = Pattern.compile("\t");

    private NarrowingRules() {
    }

    public static List<NarrowingRule> load() {
        try (InputStream stream = NarrowingRules.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("resource " + RESOURCE + " is missing from the benchmarks classes");
            }
            return parse(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException failure) {
            throw new IllegalStateException("cannot read " + RESOURCE, failure);
        }
    }

    static List<NarrowingRule> parse(String text) {
        final List<NarrowingRule> rules = new ArrayList<>();
        for (final String line : LINES.split(text)) {
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            final String[] columns = TAB.split(line, -1);
            if (columns.length != COLUMNS) {
                throw new IllegalArgumentException("a rule line needs " + COLUMNS + " tab-separated columns, but had "
                        + columns.length + ": " + line);
            }
            final List<FieldChange> changes = new ArrayList<>();
            for (final String part : PLUS.split(columns[0])) {
                changes.add(FieldChange.parse(part));
            }
            rules.add(new NarrowingRule(List.copyOf(changes), columns[1], columns[2]));
        }
        return List.copyOf(rules);
    }
}
