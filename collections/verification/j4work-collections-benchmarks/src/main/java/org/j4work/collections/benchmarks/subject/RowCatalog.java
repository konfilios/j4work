package org.j4work.collections.benchmarks.subject;

import org.j4work.collections.measurement.format.Anchored;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Every measured row of the space scorecard, in print order: JDK baseline, j4work, oracle, third-party.
 */
public final class RowCatalog {

    private RowCatalog() {
    }

    public static List<Row> all() {
        return withProviders(RowFactoryProviders.all());
    }

    /**
     * The built-in rows with the rows of these providers placed among them.
     */
    static List<Row> withProviders(List<RowFactoryProvider> providers) {
        List<Row> merged = builtIn();
        for (final RowFactoryProvider provider : providers) {
            merged = Anchored.merge(merged, provider.rows(), Row::key, "row");
        }
        return merged;
    }

    /**
     * The rows of the catalogue itself, without the rows that other modules on the class path contribute through
     * {@link RowFactoryProvider}.
     */
    public static List<Row> builtIn() {
        final List<Row> rows = new ArrayList<>();
        rows.addAll(JdkRows.all());
        rows.addAll(J4workRows.all());
        rows.addAll(OracleRows.all());
        rows.addAll(FastutilRows.all());
        rows.addAll(EclipseRows.all());
        rows.addAll(JctoolsRows.all());
        rows.addAll(ScalaRows.all());
        rows.addAll(ImmutableRows.all());
        return rows;
    }

    /**
     * The row of exactly this key: the implementation label, a space and the name, as in {@link Row#key()}.
     */
    public static Row byKey(String key) {
        return all().stream().filter(row -> row.key().equals(key)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no scorecard row with the key " + key));
    }

    /**
     * The rows whose key matches the regular expression (find, not full match).
     */
    public static List<Row> matching(String regex) {
        return matching(regex, all());
    }

    /**
     * The rows of the built-in catalogue with the rows of these providers placed among them whose key matches the
     * regular expression (find, not full match).
     */
    public static List<Row> matchingWithProviders(String regex, List<RowFactoryProvider> providers) {
        return matching(regex, withProviders(providers));
    }

    /**
     * The rows of the built-in catalogue alone whose key matches the regular expression (find, not full match).
     */
    public static List<Row> matchingBuiltIn(String regex) {
        return matching(regex, builtIn());
    }

    private static List<Row> matching(String regex, List<Row> candidates) {
        final Pattern pattern = Pattern.compile(regex);
        return candidates.stream().filter(row -> pattern.matcher(row.key()).find()).toList();
    }
}
