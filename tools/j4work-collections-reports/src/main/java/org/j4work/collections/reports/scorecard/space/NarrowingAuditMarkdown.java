package org.j4work.collections.reports.scorecard.space;

import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.AuditedClasses;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.reports.MarkdownProse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Renders docs/measurements/scorecard/narrowing-audit.md from the audit document. The instance sizes and field tables
 * are measured (JOL on the real classes); every size "after" a change is computed (JOL's HotSpot layouter on a
 * described class) and is labelled so. Usage: {@code SpaceScorecardTool narrowing-audit-page <audit.json> <page.md>
 * <data-file-name>}.
 */
public final class NarrowingAuditMarkdown {

    private static final String CURRENT = "CURRENT";
    private static final String COMPACT = "COMPACT";

    private final Map<String, Object> document;
    private final String dataFile;
    private final StringBuilder out = new StringBuilder();

    private NarrowingAuditMarkdown(Object document, String dataFile) {
        this.document = ScorecardView.asMap(document);
        this.dataFile = dataFile;
    }

    /**
     * The command {@code narrowing-audit-page} of the {@code spacescorecard} tool.
     */
    public static void run(String[] args) throws IOException {
        if (args.length != 3) {
            throw new IllegalArgumentException(
                    "usage: SpaceScorecardTool narrowing-audit-page <audit.json> <page.md> <data-file-name>");
        }
        final Object document = MiniJson.parse(LegacyNames.read(Path.of(args[0])));
        Files.writeString(Path.of(args[1]), render(document, args[2]), StandardCharsets.UTF_8);
    }

    public static String render(Object document, String dataFile) {
        final NarrowingAuditMarkdown renderer = new NarrowingAuditMarkdown(document, dataFile);
        renderer.page();
        return MarkdownProse.wrapPage(renderer.out.toString(), MarkdownProse.PAGE_WIDTH);
    }

    private void line(String text) {
        out.append(text).append('\n');
    }

    private List<Map<String, Object>> classes() {
        final List<Map<String, Object>> classes = new ArrayList<>();
        for (final Object entry : ScorecardView.asList(document.get("classes"))) {
            classes.add(ScorecardView.asMap(entry));
        }
        return classes;
    }

    private static List<Map<String, Object>> candidates(Map<String, Object> audited) {
        final List<Map<String, Object>> candidates = new ArrayList<>();
        for (final Object entry : ScorecardView.asList(audited.get("candidates"))) {
            candidates.add(ScorecardView.asMap(entry));
        }
        return candidates;
    }

    private static String implementation(Map<String, Object> audited) {
        return AuditedClasses.implementationOf((String) audited.get("name")).label();
    }

    private static long saved(Map<String, Object> candidate, String model) {
        return (Long) ScorecardView.asMap(candidate.get("saved")).get(model);
    }

    private static long after(Map<String, Object> candidate, String model) {
        return (Long) ScorecardView.asMap(candidate.get("after")).get(model);
    }

    private static Map<String, Object> model(Map<String, Object> audited, String model) {
        return ScorecardView.asMap(ScorecardView.asMap(audited.get("models")).get(model));
    }

    private static boolean feasible(Map<String, Object> candidate) {
        return Boolean.TRUE.equals(candidate.get("feasible"));
    }

    /**
     * True if a feasible change shrinks the instance under one header model and not under the other.
     */
    static boolean flips(Map<String, Object> candidate) {
        return feasible(candidate) && (saved(candidate, CURRENT) > 0) != (saved(candidate, COMPACT) > 0);
    }

    private void page() {
        header();
        summary();
        flipTable();
        for (final Map<String, Object> audited : classes()) {
            classSection(audited);
        }
        footer();
    }

    private void header() {
        line("# Narrowing audit");
        line("");
        line("Layouts measured with JOL " + document.get("jol") + " on JDK " + document.get("java")
                + ", changes computed from them; run `" + document.get("runId") + "`.");
        line("");
        line("Up: [scorecard](README.md).");
        line("");
        line("For each object class a container allocates: its field table under both header models, its instance "
                + "size and padding, and for every field (or small group of fields) a candidate change: drop it or "
                + "narrow it, the bytes that change saves, whether the instance **actually shrinks** (an instance is "
                + "a multiple of 8 bytes, so freeing 4 bytes inside padding saves nothing), and the restriction the "
                + "change imposes. Nothing here changes a class: the audit is read-only and the changes are "
                + "candidates for variants, not decisions.");
        line("");
        line("- **Measured**: the field tables, instance sizes and padding are JOL's layout of the real classes (the "
                + "default model on this page is the running JDK 21 and its compact figures are JOL's simulation; "
                + "the space scorecard pages for [maps](space/maps/README.md), [sets](space/sets/README.md) and "
                + "[lists](space/lists/README.md) show compact headers measured on JDK 25).");
        line("- **Computed**: every size after a change is JOL's HotSpot layouter applied to a description of the "
                + "class with the field removed or retyped; the class is never compiled. The generator first lays out "
                + "an unchanged description of every class and refuses to continue unless it equals the real class "
                + "under both models.");
        line("- **Saved** is the instance size before minus after. **Crosses** is yes when it is above zero. A row "
                + "in **bold** is a change whose gain **flips** between the two header models: it shrinks the "
                + "instance under one and not under the other.");
        line("- The restriction text is the cost of the change in words; it is not measured.");
        line("");
        line("Source: [" + dataFile + "](" + ScorecardMarkdown.DATA_FROM_SCORECARD + dataFile + ").");
        line("");
    }

    private void summary() {
        line("## Instance sizes");
        line("");
        line("| implementation | class | Default header (B) | Padding (B) | Compact headers (B) | Padding (B) | "
                + "Changes that cross a boundary (default / compact) |");
        line("|----------------|-------|-------------------:|------------:|--------------------:|------------:|"
                + "----------------------------------------:|");
        for (final Map<String, Object> audited : classes()) {
            long crossDefault = 0;
            long crossCompact = 0;
            for (final Map<String, Object> candidate : candidates(audited)) {
                crossDefault += feasible(candidate) && saved(candidate, CURRENT) > 0 ? 1 : 0;
                crossCompact += feasible(candidate) && saved(candidate, COMPACT) > 0 ? 1 : 0;
            }
            final String name = "`" + audited.get("name") + "`"
                    + (Boolean.TRUE.equals(audited.get("abstract")) ? " (abstract)" : "");
            line("| " + implementation(audited) + " | " + name + " | "
                    + model(audited, CURRENT).get("instanceSize") + " | "
                    + model(audited, CURRENT).get("padding") + " | " + model(audited, COMPACT).get("instanceSize")
                    + " | " + model(audited, COMPACT).get("padding") + " | " + crossDefault + " / " + crossCompact
                    + " |");
        }
        line("");
    }

    private void flipTable() {
        line("## Changes whose gain flips between the header models");
        line("");
        line("Only changes the structure can survive are listed. Each row shrinks the instance under exactly one "
                + "model. These are the changes whose value depends on whether the JVM runs with compact object "
                + "headers.");
        line("");
        line("| implementation | class | Change | Saved, default (B) | Saved, compact (B) |");
        line("|----------------|-------|--------|-------------------:|-------------------:|");
        for (final Map<String, Object> audited : classes()) {
            for (final Map<String, Object> candidate : candidates(audited)) {
                if (flips(candidate)) {
                    line("| " + implementation(audited) + " | `" + audited.get("name") + "` | "
                            + candidate.get("change") + " | "
                            + saved(candidate, CURRENT) + " | " + saved(candidate, COMPACT) + " |");
                }
            }
        }
        line("");
    }

    private void classSection(Map<String, Object> audited) {
        line("## `" + audited.get("name") + "`");
        line("");
        line("Instance size " + model(audited, CURRENT).get("instanceSize") + " bytes with the default header ("
                + model(audited, CURRENT).get("padding") + " bytes of padding), "
                + model(audited, COMPACT).get("instanceSize") + " bytes with compact headers ("
                + model(audited, COMPACT).get("padding") + " bytes of padding). Header: 12 bytes default, 8 compact.");
        line("");
        fieldTable(audited);
        candidateTable(audited);
    }

    private void fieldTable(Map<String, Object> audited) {
        final Map<String, long[]> offsets = new LinkedHashMap<>();
        final Map<String, String> types = new LinkedHashMap<>();
        collectFields(audited, CURRENT, 0, offsets, types);
        collectFields(audited, COMPACT, 1, offsets, types);
        line("| Field | Type | Size (B) | Offset, default | Offset, compact |");
        line("|-------|------|---------:|----------------:|----------------:|");
        for (final Map.Entry<String, long[]> entry : offsets.entrySet()) {
            final long[] values = entry.getValue();
            line("| `" + entry.getKey() + "` | `" + types.get(entry.getKey()) + "` | " + values[2] + " | " + values[0]
                    + " | " + values[1] + " |");
        }
        line("");
    }

    private static void collectFields(Map<String, Object> audited, String modelId, int column,
            Map<String, long[]> offsets, Map<String, String> types) {
        for (final Object entry : ScorecardView.asList(model(audited, modelId).get("fields"))) {
            final List<Object> field = ScorecardView.asList(entry);
            final String key = (String) field.get(3);
            offsets.computeIfAbsent(key, ignored -> new long[3])[column] = (Long) field.get(0);
            offsets.get(key)[2] = (Long) field.get(1);
            types.put(key, shortType((String) field.get(2)));
        }
    }

    private static String shortType(String typeName) {
        final int lastDot = typeName.lastIndexOf('.');
        return lastDot < 0 ? typeName : typeName.substring(lastDot + 1);
    }

    private void candidateTable(Map<String, Object> audited) {
        line("Changes (sizes after the change are computed; a - means the structure cannot do without the field, "
                + "so no size is given):");
        line("");
        line("| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | "
                + "Crosses a boundary (default / compact) | Restriction |");
        line("|--------|-------------------:|-------------------:|-------------------:|------------------:|"
                + "---------------------------------------|-------------|");
        for (final Map<String, Object> candidate : candidates(audited)) {
            if (!feasible(candidate)) {
                line("| " + candidate.get("change") + " | - | - | - | - | - | " + candidate.get("restriction")
                        + " |");
                continue;
            }
            final boolean flips = flips(candidate);
            final String described = String.valueOf(candidate.get("change"));
            final String change = flips ? "**" + described + "**" : described;
            line("| " + change + " | " + saved(candidate, CURRENT) + " | " + after(candidate, CURRENT) + " | "
                    + saved(candidate, COMPACT) + " | " + after(candidate, COMPACT) + " | "
                    + yesNo(saved(candidate, CURRENT)) + " / " + yesNo(saved(candidate, COMPACT))
                    + (flips ? " **flips**" : "") + " | " + candidate.get("restriction") + " |");
        }
        line("");
    }

    private static String yesNo(long saved) {
        return saved > 0 ? "yes" : "no";
    }

    private void footer() {
        line("## What this means for the code");
        line("");
        line("- A field is worth narrowing only where the table shows a crossing under the header model the code "
                + "will run with; under the other model the same work may buy nothing.");
        line("- Every crossing change with a variant name is listed as a candidate in [hidden decisions]"
                + "(hidden-decisions.md), together with the restriction it imposes.");
    }
}
