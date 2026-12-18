package org.j4work.collections.benchmarks.subject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.SizeClass;

/**
 * The comparisons of the row metadata catalogue with the factories of the measuring side ({@link Row}), which hold only
 * the key of a row and what builds it, each returning the list of differences it finds so that a test can assert both
 * that the real catalogue has none and that an altered copy has some. Public so that the test of the incubator module,
 * which has its own rows, can run the same comparisons. The comparisons with the committed run files are
 * {@code RowMetadataChecks} in the format module.
 */
public final class RowFactoryChecks {

    private RowFactoryChecks() {
    }

    /**
     * Every difference between the keys of the metadata catalogue and the keys of the factory catalogue: a key in one
     * and not in the other, in either direction, and the same keys in another order.
     */
    public static List<String> keyDifferences(List<RowMetadata> catalogue, List<Row> rows) {
        final List<String> found = new ArrayList<>();
        final List<String> catalogueKeys = catalogue.stream().map(RowMetadata::key).toList();
        final List<String> rowKeys = rows.stream().map(Row::key).toList();
        if (!catalogueKeys.equals(rowKeys)) {
            found.add("the keys differ: metadata-only " + minus(catalogueKeys, rowKeys) + ", factory-only "
                    + minus(rowKeys, catalogueKeys) + (new LinkedHashSet<>(catalogueKeys)
                    .equals(new LinkedHashSet<>(rowKeys)) ? ", same keys in another order" : ""));
        }
        return found;
    }

    /**
     * Every difference between the facts of the catalogue and what the factories of the same rows do: each declared
     * key kind builds a container, {@code snapshotCapable} is the timed adapter's own answer (and false for a row that
     * is not timed), and {@code clearable} is whether the row has a clearer. The rows are matched by key, so a key
     * that is in only one of the two is a difference as well.
     */
    public static List<String> differencesToFactories(List<RowMetadata> catalogue, List<Row> rows) {
        final List<String> found = new ArrayList<>(keyDifferences(catalogue, rows));
        final Map<String, Row> factories = new LinkedHashMap<>();
        for (final Row row : rows) {
            factories.put(row.key(), row);
        }
        for (final RowMetadata meta : catalogue) {
            final Row row = factories.get(meta.key());
            if (row != null) {
                compareToFactory(found, meta, row);
            }
        }
        return found;
    }

    private static void compareToFactory(List<String> found, RowMetadata meta, Row row) {
        final String key = meta.key();
        final int count = Math.min(SizeClass.SMALL.fillLevel(), meta.maxCount());
        for (final KeyKind kind : meta.kinds()) {
            try {
                if (row.builder().apply(Keys.create(kind, count, meta.primitiveKeyed())) == null) {
                    found.add(key + ": the factory builds nothing for the declared kind " + kind);
                }
            } catch (RuntimeException failure) {
                found.add(key + ": the factory cannot build for the declared kind " + kind + ": " + failure);
            }
        }
        check(found, key, "clearable", row.clearer() != Row.NOT_CLEARABLE, meta.clearable());
        try {
            check(found, key, "snapshotCapable", takesSnapshot(meta, row), meta.snapshotCapable());
        } catch (RuntimeException failure) {
            found.add(key + ": the timed adapter cannot be built for the first declared kind: " + failure);
        }
    }

    /**
     * The timed adapter's own answer for an empty container of the first declared kind; false when not timed.
     */
    private static boolean takesSnapshot(RowMetadata meta, Row row) {
        if (row.timedFactory() == null) {
            return false;
        }
        final KeyKind first = meta.kinds().iterator().next();
        return row.timed().apply(Keys.createForTime(first, 0, meta.primitiveKeyed(), 0, 0)).supportsSnapshot();
    }

    private static List<String> minus(List<String> from, List<String> take) {
        final List<String> rest = new ArrayList<>(from);
        rest.removeAll(take);
        return rest;
    }

    private static void check(List<String> found, String key, String fact, Object expected, Object actual) {
        if (!expected.equals(actual)) {
            found.add(key + ": " + fact + " is " + actual + " in the catalogue, " + expected + " in the witness");
        }
    }
}
