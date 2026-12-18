package org.j4work.collections.benchmarks.footprint;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.RunIds;
import org.j4work.collections.measurement.format.SchemaIds;

/**
 * The command {@code SpaceScorecardTool merge <baseline pass> <standard pass of the compact JDK> <compact pass>
 * <output-directory>}: joins three passes into the space run file {@code space-<run id>.json}. The baseline pass (the
 * JDK of the standard measurement, default headers) gives the {@code CURRENT} cells, the compact pass the
 * {@code COMPACT} cells, and the standard pass of the compact JDK (default headers) is the control that separates what
 * the JDK release changed from what the headers change. It refuses, naming the first difference: a baseline pass with
 * cells that JOL did not cross-check, passes of the wrong models, a standard and a compact pass of different JDK
 * versions or vendors, or, between those two, other rows, shapes, size classes, slots, object counts or options, or a
 * compact cell larger than its standard cell. The baseline and the standard pass must have the same rows, shapes and
 * size classes; their cells and instance sizes that differ are recorded in the run file, not refused.
 */
public final class SpacePassMerge {

    private static final String MODELS = "models";
    private static final String HEADER_MODELS = "headerModels";
    private static final String FLAG = "flag";
    private static final String STANDARD_PASS = "standardPass";
    private static final String DIFFERS_ON_COMPACT_JDK = "differsOnCompactJdk";
    private static final String INSTANCE_SIZES_DIFFER_ON_COMPACT_JDK = "instanceSizesDifferOnCompactJdk";

    private SpacePassMerge() {
    }

    /**
     * The command {@code merge} of the {@code spacescorecard} tool.
     */
    public static void run(String[] args) throws IOException {
        if (args.length != 4) {
            throw new IllegalArgumentException("usage: SpaceScorecardTool merge <baseline pass> <standard pass of the "
                    + "compact JDK> <compact pass> <output-directory>; got " + args.length + " arguments");
        }
        final Map<String, Object> merged = merge(read(Path.of(args[0])), read(Path.of(args[1])),
                read(Path.of(args[2])));
        final Path directory = Path.of(args[3]);
        Files.createDirectories(directory);
        final Path file = directory.resolve(merged.get("runId") + ".json");
        Files.writeString(file, MiniJson.write(merged), StandardCharsets.UTF_8);
        System.out.println(file + " " + merged.get("runId"));
    }

    private static Map<?, ?> read(Path file) throws IOException {
        final Object document = MiniJson.parse(Files.readString(file, StandardCharsets.UTF_8));
        if (!(document instanceof Map<?, ?> map)) {
            throw new IllegalArgumentException("merge refused: " + file + " is not a JSON object");
        }
        return map;
    }

    /**
     * The run document of the three passes.
     */
    public static Map<String, Object> merge(Map<?, ?> baseline, Map<?, ?> standard, Map<?, ?> compact) {
        expect(baseline, PassModel.CURRENT, "first");
        expect(standard, PassModel.CURRENT, "second");
        expect(compact, PassModel.COMPACT, "third");
        refuseCrossCheckGapsInTheBaselinePass(baseline);
        refuseOtherJdks(standard, compact);
        refuse(SpacePassDifference.first(standard, compact));
        refuse(SpacePassDifference.firstStructural(baseline, standard));
        final Map<String, Object> body = new LinkedHashMap<>();
        body.put(SpacePassFields.SCHEMA, SchemaIds.SPACE_SCORECARD_MEASURED);
        body.put(HEADER_MODELS, List.of(describedModel(baseline, PassModel.CURRENT),
                describedCompactModel(standard, compact)));
        for (final Map.Entry<?, ?> entry : baseline.entrySet()) {
            final String key = String.valueOf(entry.getKey());
            if (!SpacePassFields.DESCRIBES_THE_JVM.contains(key) && !SpacePassFields.SCHEMA.equals(key)) {
                body.put(key, SpacePassFields.INSTANCE_SIZES.equals(key)
                        ? unionPerClass((Map<?, ?>) entry.getValue(), (Map<?, ?>) compact.get(key))
                        : join(entry.getValue(), compact.get(key)));
            }
        }
        body.put(DIFFERS_ON_COMPACT_JDK, SpaceCompactJdkDifferences.cells(baseline, standard));
        body.put(INSTANCE_SIZES_DIFFER_ON_COMPACT_JDK, SpaceCompactJdkDifferences.instanceSizes(baseline, standard));
        final Map<String, Object> document = new LinkedHashMap<>();
        document.put("runId", RunIds.of("space", body));
        document.putAll(body);
        return document;
    }

    private static void refuse(Optional<String> difference) {
        if (difference.isPresent()) {
            throw new IllegalArgumentException("merge refused, " + difference.get());
        }
    }

    private static void refuseOtherJdks(Map<?, ?> standard, Map<?, ?> compact) {
        for (final String field : List.of(SpacePassFields.JAVA, SpacePassFields.VENDOR)) {
            if (!Objects.equals(standard.get(field), compact.get(field))) {
                throw new IllegalArgumentException("merge refused, the standard pass and the compact pass must come "
                        + "from one JDK, and the standard pass has the " + field + " " + standard.get(field)
                        + ", the compact pass the " + field + " " + compact.get(field));
            }
        }
    }

    private static void refuseCrossCheckGapsInTheBaselinePass(Map<?, ?> baseline) {
        final List<?> gaps = notCrossChecked(baseline);
        if (!gaps.isEmpty()) {
            throw new IllegalArgumentException("merge refused, the baseline pass has " + gaps.size()
                    + " cells that JOL did not cross-check (the first: " + gaps.get(0) + "): the baseline pass must be "
                    + "checked in full");
        }
    }

    private static List<?> notCrossChecked(Map<?, ?> pass) {
        final Object gaps = pass.get(SpacePassFields.NOT_CROSS_CHECKED);
        return gaps instanceof List<?> list ? list : List.of();
    }

    private static void expect(Map<?, ?> pass, PassModel model, String position) {
        if (!SchemaIds.SPACE_PASS.equals(pass.get(SpacePassFields.SCHEMA))) {
            throw new IllegalArgumentException("merge refused, the " + position + " file has the schema "
                    + pass.get(SpacePassFields.SCHEMA) + ", not " + SchemaIds.SPACE_PASS);
        }
        if (!model.name().equals(pass.get(SpacePassFields.MODEL))) {
            throw new IllegalArgumentException("merge refused, the " + position + " pass must be a " + model
                    + " pass, and it is a " + pass.get(SpacePassFields.MODEL) + " pass: two passes of the same model "
                    + "cannot make a run");
        }
    }

    private static Map<String, Object> describedCompactModel(Map<?, ?> standard, Map<?, ?> compact) {
        final Map<String, Object> described = describedModel(compact, PassModel.COMPACT);
        final Map<String, Object> standardPass = new LinkedHashMap<>();
        standardPass.put(SpacePassFields.JAVA, standard.get(SpacePassFields.JAVA));
        standardPass.put(SpacePassFields.VENDOR, standard.get(SpacePassFields.VENDOR));
        standardPass.put(SpacePassFields.NOT_CROSS_CHECKED, notCrossChecked(standard));
        described.put(STANDARD_PASS, standardPass);
        return described;
    }

    private static Map<String, Object> describedModel(Map<?, ?> pass, PassModel model) {
        final Map<String, Object> described = new LinkedHashMap<>();
        described.put("id", model.name());
        described.put("label", model.label());
        described.put("measured", true);
        described.put(SpacePassFields.JAVA, pass.get(SpacePassFields.JAVA));
        described.put(SpacePassFields.VENDOR, pass.get(SpacePassFields.VENDOR));
        described.put(SpacePassFields.NOT_CROSS_CHECKED, notCrossChecked(pass));
        if (!model.flag().isEmpty()) {
            described.put(FLAG, model.flag());
        }
        return described;
    }

    /**
     * The two documents as one: the structure of the current pass, and wherever a map holds the numbers of a model
     * under {@code models} (or an instance size under its model), the entries of both passes.
     */
    private static Object join(Object current, Object compact) {
        if (current instanceof Map<?, ?> currentMap && compact instanceof Map<?, ?> compactMap) {
            return joinMaps(currentMap, compactMap);
        }
        if (current instanceof List<?> currentList && compact instanceof List<?> compactList) {
            final List<Object> joined = new ArrayList<>();
            for (int index = 0; index < currentList.size(); index++) {
                joined.add(join(currentList.get(index), compactList.get(index)));
            }
            return joined;
        }
        return current;
    }

    private static Map<String, Object> joinMaps(Map<?, ?> current, Map<?, ?> compact) {
        final Map<String, Object> joined = new LinkedHashMap<>();
        for (final Map.Entry<?, ?> entry : current.entrySet()) {
            final String key = String.valueOf(entry.getKey());
            joined.put(key, MODELS.equals(key) ? union((Map<?, ?>) entry.getValue(), (Map<?, ?>) compact.get(key))
                    : join(entry.getValue(), compact.get(key)));
        }
        return joined;
    }

    /**
     * The instance sizes of both passes: for each class, its size under the default and under the compact model.
     */
    private static Map<String, Object> unionPerClass(Map<?, ?> current, Map<?, ?> compact) {
        final Map<String, Object> joined = new LinkedHashMap<>();
        for (final Map.Entry<?, ?> entry : current.entrySet()) {
            joined.put(String.valueOf(entry.getKey()),
                    union((Map<?, ?>) entry.getValue(), (Map<?, ?>) compact.get(entry.getKey())));
        }
        return joined;
    }

    private static Map<String, Object> union(Map<?, ?> current, Map<?, ?> compact) {
        final Map<String, Object> union = new LinkedHashMap<>();
        current.forEach((key, value) -> union.put(String.valueOf(key), value));
        compact.forEach((key, value) -> union.put(String.valueOf(key), value));
        return union;
    }
}
