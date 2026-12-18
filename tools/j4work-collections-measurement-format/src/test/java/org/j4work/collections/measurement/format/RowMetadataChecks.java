package org.j4work.collections.measurement.format;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The comparisons of the row metadata catalogue with its committed witnesses, the time and the space run files, each
 * returning the list of differences it finds so that a test can assert both that the real catalogue has none and that
 * an altered copy has some. The comparison with the factories of the measuring side is {@code RowFactoryChecks} in the
 * benchmarks module. Public so that the test of the incubator module, which has its own rows, can alter the same
 * facts.
 */
public final class RowMetadataChecks {

    private static final Path DATA = RepositoryRoot.resolve("data", "scorecard");

    /**
     * The rows that carry the primitive value kinds and the fastutil array classes of the long keys: the maps with
     * primitive values of j4work, fastutil and Eclipse Collections, and two linear-scan array classes.
     */
    public static final List<String> PRIMITIVE_VALUED_AND_LONG_ARRAY_ROWS = List.of(
            "j4work IntIntConcurrentHashMap", "j4work IntLongConcurrentHashMap", "j4work IntDoubleConcurrentHashMap",
            "j4work LongIntConcurrentHashMap", "j4work LongLongConcurrentHashMap",
            "j4work LongDoubleConcurrentHashMap",
            "fastutil Int2IntOpenHashMap", "fastutil Int2LongOpenHashMap", "fastutil Int2DoubleOpenHashMap",
            "fastutil Long2IntOpenHashMap", "fastutil Long2LongOpenHashMap", "fastutil Long2DoubleOpenHashMap",
            "Eclipse IntIntHashMap", "Eclipse IntLongHashMap", "Eclipse IntDoubleHashMap",
            "Eclipse LongIntHashMap", "Eclipse LongLongHashMap", "Eclipse LongDoubleHashMap",
            "fastutil Long2ObjectArrayMap (linear scan)", "fastutil LongArraySet (linear scan)");

    /**
     * One fact of a row, so that a test can alter exactly one.
     */
    public enum Fact {
        IMPLEMENTATION, NAME, FAMILY, KINDS, MAX_COUNT, CLEARABLE, THREAD_SAFE, SNAPSHOT_CAPABLE, LOOKUP_OBJECTS,
        MIN_CAPACITY, NOTE
    }

    private RowMetadataChecks() {
    }

    /**
     * The row with the one fact changed to a different value.
     */
    public static RowMetadata altered(RowMetadata row, Fact fact) {
        final Implementation other = row.implementation() == Implementation.FLOOR ? Implementation.JDK
                : Implementation.FLOOR;
        final Set<KeyKind> otherKinds = row.kinds().equals(EnumSet.of(KeyKind.ENUM)) ? EnumSet.of(KeyKind.OBJECT)
                : EnumSet.of(KeyKind.ENUM);
        return switch (fact) {
            case IMPLEMENTATION -> new RowMetadata(other, row.name(), row.family(), row.kinds(), row.maxCount(),
                    row.clearable(), row.threadSafe(), row.snapshotCapable(), row.lookupObjects(),
                    row.minCapacity(), row.note());
            case NAME -> new RowMetadata(row.implementation(), row.name() + "x", row.family(), row.kinds(),
                    row.maxCount(), row.clearable(), row.threadSafe(), row.snapshotCapable(), row.lookupObjects(),
                    row.minCapacity(), row.note());
            case FAMILY -> new RowMetadata(row.implementation(), row.name(), row.family() + "x", row.kinds(),
                    row.maxCount(), row.clearable(), row.threadSafe(), row.snapshotCapable(), row.lookupObjects(),
                    row.minCapacity(), row.note());
            case KINDS -> new RowMetadata(row.implementation(), row.name(), row.family(), otherKinds,
                    row.maxCount(), row.clearable(), row.threadSafe(), row.snapshotCapable(), row.lookupObjects(),
                    row.minCapacity(), row.note());
            case MAX_COUNT -> new RowMetadata(row.implementation(), row.name(), row.family(), row.kinds(),
                    row.maxCount() == Integer.MAX_VALUE ? 0 : Integer.MAX_VALUE, row.clearable(),
                    row.threadSafe(), row.snapshotCapable(), row.lookupObjects(), row.minCapacity(), row.note());
            case CLEARABLE -> new RowMetadata(row.implementation(), row.name(), row.family(), row.kinds(),
                    row.maxCount(), !row.clearable(), row.threadSafe(), row.snapshotCapable(), row.lookupObjects(),
                    row.minCapacity(), row.note());
            case THREAD_SAFE -> new RowMetadata(row.implementation(), row.name(), row.family(), row.kinds(),
                    row.maxCount(), row.clearable(), !row.threadSafe(), row.snapshotCapable(), row.lookupObjects(),
                    row.minCapacity(), row.note());
            case SNAPSHOT_CAPABLE -> new RowMetadata(row.implementation(), row.name(), row.family(), row.kinds(),
                    row.maxCount(), row.clearable(), row.threadSafe(), !row.snapshotCapable(),
                    row.lookupObjects(), row.minCapacity(), row.note());
            case LOOKUP_OBJECTS -> new RowMetadata(row.implementation(), row.name(), row.family(), row.kinds(),
                    row.maxCount(), row.clearable(), row.threadSafe(), row.snapshotCapable(),
                    row.lookupObjects() + "x", row.minCapacity(), row.note());
            case MIN_CAPACITY -> new RowMetadata(row.implementation(), row.name(), row.family(), row.kinds(),
                    row.maxCount(), row.clearable(), row.threadSafe(), row.snapshotCapable(), row.lookupObjects(),
                    row.minCapacity() + "x", row.note());
            case NOTE -> new RowMetadata(row.implementation(), row.name(), row.family(), row.kinds(),
                    row.maxCount(), row.clearable(), row.threadSafe(), row.snapshotCapable(), row.lookupObjects(),
                    row.minCapacity(), row.note() + "x");
        };
    }

    /**
     * The catalogue with the first row replaced by the same row with one fact altered.
     */
    public static List<RowMetadata> withFirstRowAltered(List<RowMetadata> catalogue, Fact fact) {
        return withRowAltered(catalogue, catalogue.get(0).key(), fact);
    }

    /**
     * The catalogue with the row of this key replaced by the same row with one fact altered.
     */
    public static List<RowMetadata> withRowAltered(List<RowMetadata> catalogue, String key, Fact fact) {
        final List<RowMetadata> copy = new ArrayList<>(catalogue);
        for (int index = 0; index < copy.size(); index++) {
            if (copy.get(index).key().equals(key)) {
                copy.set(index, altered(copy.get(index), fact));
                return copy;
            }
        }
        throw new IllegalArgumentException("no row with the key " + key);
    }

    /**
     * Every difference between the catalogue and the rows of the committed merged time file.
     */
    public static List<String> differencesToTimeFile(List<RowMetadata> catalogue) throws IOException {
        final Map<?, ?> document = (Map<?, ?>) MiniJson.parse(LegacyNames.read(committed("time-")));
        final Map<String, RowMetadata> byKey = byKey(catalogue);
        final List<String> found = new ArrayList<>();
        for (final Object recorded : (List<?>) document.get("rows")) {
            final Map<?, ?> row = (Map<?, ?>) recorded;
            final String key = (String) row.get("key");
            final RowMetadata meta = byKey.get(key);
            if (meta == null) {
                found.add("the time file has the row " + key + ", the catalogue has not");
                continue;
            }
            check(found, key, "implementation", row.get("implementation"), meta.implementation().label());
            check(found, key, "name", row.get("name"), meta.name());
            check(found, key, "family", row.get("family"), meta.family());
            check(found, key, "threadSafe", row.get("threadSafe"), meta.threadSafe());
            check(found, key, "kinds", kindNames((List<?>) row.get("kinds")), kindNames(meta.kinds()));
        }
        return found;
    }

    /**
     * Every difference between the catalogue and the measured rows of the committed space file.
     */
    public static List<String> differencesToSpaceFile(List<RowMetadata> catalogue) throws IOException {
        final Map<?, ?> document = (Map<?, ?>) MiniJson.parse(LegacyNames.read(committed("space-")));
        final List<String> found = new ArrayList<>();
        check(found, "the space file", "hugeIncluded", Boolean.TRUE, document.get("hugeIncluded"));
        final List<Map<?, ?>> measured = new ArrayList<>();
        for (final Object recorded : (List<?>) document.get("rows")) {
            if (!Boolean.TRUE.equals(((Map<?, ?>) recorded).get("computed"))) {
                measured.add((Map<?, ?>) recorded);
            }
        }
        final List<String> recordedKeys = measured.stream()
                .map(row -> RowMetadata.keyOf((String) row.get("implementation"), (String) row.get("name"))).toList();
        final List<String> catalogueKeys = catalogue.stream().map(RowMetadata::key).toList();
        if (!recordedKeys.equals(catalogueKeys)) {
            found.add("the measured rows differ: catalogue-only " + minus(catalogueKeys, recordedKeys)
                    + ", file-only " + minus(recordedKeys, catalogueKeys));
            return found;
        }
        for (int index = 0; index < measured.size(); index++) {
            compareToSpaceRow(found, catalogue.get(index), measured.get(index));
        }
        return found;
    }

    private static void compareToSpaceRow(List<String> found, RowMetadata meta, Map<?, ?> row) {
        final String key = meta.key();
        check(found, key, "implementation", row.get("implementation"), meta.implementation().label());
        check(found, key, "name", row.get("name"), meta.name());
        check(found, key, "family", row.get("family"), meta.family());
        check(found, key, "lookupObjects", row.get("lookupObjects"), meta.lookupObjects());
        check(found, key, "minCapacity", row.get("minCapacity"), meta.minCapacity());
        check(found, key, "note", row.get("note"), meta.note());
        final Map<?, ?> cells = (Map<?, ?>) row.get("cells");
        check(found, key, "kinds", kindNames(cells.keySet()), kindNames(meta.kinds()));
        check(found, key, "primitiveKeys", row.get("primitiveKeys"), primitiveKeyed(meta));
        // the cleared-from cells are measured for every kind but the enum keys, so an enum-only row records none
        final boolean clearedMeasured = meta.clearable() && !meta.kinds().equals(EnumSet.of(KeyKind.ENUM));
        check(found, key, "clearable", !((Map<?, ?>) row.get("cleared")).isEmpty(), clearedMeasured);
        final Set<String> measuredClasses = new LinkedHashSet<>();
        for (final Object perKind : cells.values()) {
            for (final Object sizeClass : ((Map<?, ?>) perKind).keySet()) {
                measuredClasses.add((String) sizeClass);
            }
        }
        final Set<String> expectedClasses = new LinkedHashSet<>();
        for (final SizeClass sizeClass : SizeClass.values()) {
            if (sizeClass.fillLevel() <= meta.maxCount()) {
                expectedClasses.add(sizeClass.name());
            }
        }
        check(found, key, "maxCount (the size classes measured)", measuredClasses, expectedClasses);
    }

    private static boolean primitiveKeyed(RowMetadata meta) {
        return !meta.kinds().contains(KeyKind.OBJECT)
                && (meta.kinds().contains(KeyKind.INT) || meta.kinds().contains(KeyKind.LONG));
    }

    private static Set<String> kindNames(Iterable<?> kinds) {
        final Set<String> names = new LinkedHashSet<>();
        for (final Object kind : kinds) {
            names.add(kind instanceof KeyKind known ? known.name() : kindOfName((String) kind));
        }
        return names.stream().sorted().collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * The key kind name of a cell key: a key kind name as it is, a shape id such as {@code int-keys-long-values} by
     * its keys.
     */
    private static String kindOfName(String cellKey) {
        final int keys = cellKey.indexOf("-keys");
        return keys < 0 ? cellKey : cellKey.substring(0, keys).toUpperCase(Locale.ROOT);
    }

    private static Map<String, RowMetadata> byKey(List<RowMetadata> catalogue) {
        final Map<String, RowMetadata> byKey = new LinkedHashMap<>();
        for (final RowMetadata meta : catalogue) {
            byKey.put(meta.key(), meta);
        }
        return byKey;
    }

    private static Path committed(String prefix) throws IOException {
        try (Stream<Path> files = Files.list(DATA)) {
            return files.filter(path -> path.getFileName().toString().startsWith(prefix)
                    && path.getFileName().toString().endsWith(".json")).findFirst()
                    .orElseThrow(() -> new IllegalStateException("no committed " + prefix + " file in " + DATA));
        }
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
