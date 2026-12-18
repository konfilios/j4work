package org.j4work.collections.benchmarks.footprint;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Finds the first difference between two passes of one space run that makes them unmergeable. Strictly, the passes
 * must hold the same rows, shapes, size classes, slot counts, object counts and options, and differ only in the bytes,
 * which under compact headers may not exceed those under default headers: that is the proof that the difference
 * between the two is an effect of the headers. Leniently, the passes of two JDK releases must hold the same rows,
 * shapes, size classes and options; the numbers of a cell may differ, and are recorded elsewhere.
 */
public final class SpacePassDifference {

    private static final String MODELS = "models";
    private static final String NAME = "name";
    private static final String SLOTS = "slots";
    private static final int TOTAL_BYTES = 0;
    private static final int STRUCTURE_BYTES = 1;
    private static final int TOTAL_OBJECTS = 2;
    private static final int STRUCTURE_OBJECTS = 3;

    private final String firstName;
    private final String secondName;
    private final boolean cellNumbersMayDiffer;

    private SpacePassDifference(String firstName, String secondName, boolean cellNumbersMayDiffer) {
        this.firstName = firstName;
        this.secondName = secondName;
        this.cellNumbersMayDiffer = cellNumbersMayDiffer;
    }

    /**
     * The first difference of the standard pass and the compact pass of one JDK, named by its path, or empty when they
     * can be merged. The fields that describe the JVM (model, version, vendor) and the instance size numbers are not
     * compared, only the classes.
     */
    public static Optional<String> first(Map<?, ?> standard, Map<?, ?> compact) {
        return new SpacePassDifference("standard", "compact", false).between(standard, compact);
    }

    /**
     * The first difference in the structure of the baseline pass and the standard pass of the compact JDK: rows,
     * shapes, size classes and options must be the same, while the slots, the bytes and the object counts of a cell
     * may differ.
     */
    public static Optional<String> firstStructural(Map<?, ?> baseline, Map<?, ?> standard) {
        return new SpacePassDifference("baseline", "standard", true).between(baseline, standard);
    }

    private Optional<String> between(Map<?, ?> current, Map<?, ?> compact) {
        for (final Map.Entry<?, ?> entry : current.entrySet()) {
            final String key = String.valueOf(entry.getKey());
            if (SpacePassFields.DESCRIBES_THE_JVM.contains(key)) {
                continue;
            }
            if (!compact.containsKey(key)) {
                return Optional.of(key + ": the " + secondName + " pass has no such field");
            }
            final Optional<String> found = key.equals(SpacePassFields.INSTANCE_SIZES)
                    ? sameKeys(key, entry.getValue(), compact.get(key))
                    : node(key, entry.getValue(), compact.get(key));
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    private Optional<String> node(String path, Object current, Object compact) {
        if (current instanceof Map<?, ?> currentMap && compact instanceof Map<?, ?> compactMap) {
            return map(path, currentMap, compactMap);
        }
        if (current instanceof List<?> currentList && compact instanceof List<?> compactList) {
            return list(path, currentList, compactList);
        }
        if (!Objects.equals(current, compact)) {
            return Optional.of(path + ": the " + firstName + " pass has " + current + ", the " + secondName
                    + " pass has " + compact);
        }
        return Optional.empty();
    }

    private Optional<String> map(String path, Map<?, ?> current, Map<?, ?> compact) {
        final Optional<String> keys = sameKeys(path, current, compact);
        if (keys.isPresent()) {
            return keys;
        }
        for (final Map.Entry<?, ?> entry : current.entrySet()) {
            final String key = String.valueOf(entry.getKey());
            final Object other = compact.get(key);
            if (cellNumbersMayDiffer && (MODELS.equals(key) || SLOTS.equals(key))) {
                continue;
            }
            final Optional<String> found = MODELS.equals(key)
                    ? cell(path, entry.getValue(), other)
                    : node(path + "/" + key, entry.getValue(), other);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    private Optional<String> sameKeys(String path, Object current, Object compact) {
        final List<String> currentKeys = keysOf(current);
        final List<String> compactKeys = keysOf(compact);
        if (!currentKeys.equals(compactKeys)) {
            return Optional.of(path + ": the " + firstName + " pass has " + currentKeys + ", the " + secondName
                    + " pass has " + compactKeys);
        }
        return Optional.empty();
    }

    private static List<String> keysOf(Object map) {
        final List<String> keys = new ArrayList<>();
        for (final Object key : ((Map<?, ?>) map).keySet()) {
            keys.add(String.valueOf(key));
        }
        return keys;
    }

    private Optional<String> list(String path, List<?> current, List<?> compact) {
        if (current.size() != compact.size()) {
            return Optional.of(path + ": the " + firstName + " pass has " + current.size() + " entries, the "
                    + secondName + " pass has " + compact.size());
        }
        for (int index = 0; index < current.size(); index++) {
            final Optional<String> found = node(path + "[" + labelOf(current.get(index), index) + "]",
                    current.get(index), compact.get(index));
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    private static String labelOf(Object entry, int index) {
        if (entry instanceof Map<?, ?> map && map.get(NAME) != null) {
            return String.valueOf(map.get(NAME));
        }
        return String.valueOf(index);
    }

    private Optional<String> cell(String path, Object current, Object compact) {
        final List<?> currentSizes = (List<?>) ((Map<?, ?>) current).get(PassModel.CURRENT.name());
        final List<?> compactSizes = (List<?>) ((Map<?, ?>) compact).get(PassModel.COMPACT.name());
        if (currentSizes == null || compactSizes == null) {
            return Optional.of(path + ": a cell lacks the numbers of the " + (currentSizes == null
                    ? PassModel.CURRENT : PassModel.COMPACT) + " model");
        }
        for (final int objects : new int[] {TOTAL_OBJECTS, STRUCTURE_OBJECTS}) {
            if (!currentSizes.get(objects).equals(compactSizes.get(objects))) {
                return Optional.of(path + ": the object counts differ, " + currentSizes + " under default headers, "
                        + compactSizes + " under compact headers");
            }
        }
        for (final int bytes : new int[] {TOTAL_BYTES, STRUCTURE_BYTES}) {
            if ((Long) compactSizes.get(bytes) > (Long) currentSizes.get(bytes)) {
                return Optional.of(path + ": the compact cell " + compactSizes + " is larger than the default cell "
                        + currentSizes);
            }
        }
        return Optional.empty();
    }
}
