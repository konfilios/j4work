package org.j4work.collections.benchmarks.footprint;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.j4work.collections.measurement.format.RunIds;
import org.j4work.collections.measurement.format.SchemaIds;
import org.j4work.collections.measurement.format.AuditedClasses;
import org.j4work.collections.measurement.format.MiniJson;
import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.info.FieldLayout;

/**
 * The narrowing audit (docs/measurements/scorecard/narrowing-audit.md): for each object class a container allocates,
 * the field table under both header models (measured, JOL on the real class), and for each candidate change of its
 * fields the instance size after it (computed, JOL's HotSpot layouter on a described class), the bytes saved, whether
 * the instance actually shrinks (crosses an 8-byte boundary) and the restriction the change imposes. Read-only: no
 * class is changed. Usage: {@code SpaceScorecardTool narrowing-audit <output.json>}.
 */
public final class NarrowingAudit {


    private NarrowingAudit() {
    }

    /**
     * Command-line entry of the {@code spacescorecard} tool; {@link #run()} returns the audit.
     */
    public static void run(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("usage: SpaceScorecardTool narrowing-audit <output.json>");
        }
        final Map<String, Object> document = run();
        Files.writeString(Path.of(args[0]), MiniJson.write(document), StandardCharsets.UTF_8);
        System.out.println(args[0] + " " + document.get("runId"));
    }

    /**
     * Audits every class in {@link AuditedClasses} against every rule in the rules file.
     */
    public static Map<String, Object> run() {
        final List<NarrowingRule> rules = NarrowingRules.load();
        final List<Object> classes = new ArrayList<>();
        final Set<String> usedRules = new HashSet<>();
        for (final String name : AuditedClasses.names()) {
            classes.add(auditClass(load(name), rules, usedRules));
        }
        final Map<String, Object> body = new LinkedHashMap<>();
        body.put("schema", SchemaIds.NARROWING_AUDIT);
        body.put("java", System.getProperty("java.version"));
        body.put("jol", ScorecardRun.JOL_VERSION);
        body.put("classes", classes);
        final Map<String, Object> document = new LinkedHashMap<>();
        document.put("runId", RunIds.of("narrowing", body));
        document.putAll(body);
        return document;
    }

    private static Class<?> load(String name) {
        try {
            return Class.forName(name, false, NarrowingAudit.class.getClassLoader());
        } catch (ClassNotFoundException missing) {
            throw new IllegalStateException("audited class " + name + " is not on the class path", missing);
        }
    }

    private static Map<String, Object> auditClass(Class<?> type, List<NarrowingRule> rules, Set<String> usedRules) {
        LayoutSimulator.check(type);
        final Set<String> fieldKeys = fieldKeys(type);
        final List<Object> candidates = new ArrayList<>();
        final Set<String> covered = new HashSet<>();
        for (final NarrowingRule rule : rules) {
            if (appliesTo(rule, fieldKeys)) {
                candidates.add(candidate(type, rule));
                usedRules.add(rule.description());
                rule.changes().forEach(change -> covered.add(change.key()));
            }
        }
        for (final String key : fieldKeys) {
            if (!covered.contains(key)) {
                throw new IllegalStateException("no narrowing rule covers field " + key + " of " + type.getName());
            }
        }
        final Map<String, Object> document = new LinkedHashMap<>();
        document.put("name", type.getName());
        document.put("abstract", Modifier.isAbstract(type.getModifiers()));
        document.put("models", models(type));
        document.put("candidates", candidates);
        return document;
    }

    private static Set<String> fieldKeys(Class<?> type) {
        final Set<String> keys = new HashSet<>();
        for (final FieldLayout field : ClassLayout.parseClass(type).fields()) {
            keys.add(FieldKeys.keyOf(field.hostClass(), field.name()));
        }
        return keys;
    }

    private static boolean appliesTo(NarrowingRule rule, Set<String> fieldKeys) {
        return rule.changes().stream().allMatch(change -> fieldKeys.contains(change.key()));
    }

    private static Map<String, Object> models(Class<?> type) {
        final Map<String, Object> models = new LinkedHashMap<>();
        for (final HeaderModel model : HeaderModel.values()) {
            final ClassLayout layout = LayoutSimulator.measured(type, model);
            final Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("instanceSize", layout.instanceSize());
            entry.put("padding", layout.getLossesTotal());
            entry.put("fields", fields(layout));
            models.put(model.name(), entry);
        }
        return models;
    }

    private static List<Object> fields(ClassLayout layout) {
        final List<Object> fields = new ArrayList<>();
        for (final FieldLayout field : layout.fields()) {
            fields.add(List.of(field.offset(), field.size(), field.typeClass(),
                    FieldKeys.keyOf(field.hostClass(), field.name())));
        }
        return fields;
    }

    private static Map<String, Object> candidate(Class<?> type, NarrowingRule rule) {
        final Map<String, String> newTypeByKey = new LinkedHashMap<>();
        rule.changes().forEach(change -> newTypeByKey.put(change.key(), change.newType()));
        final Map<String, Object> saved = new LinkedHashMap<>();
        final Map<String, Object> after = new LinkedHashMap<>();
        for (final HeaderModel model : HeaderModel.values()) {
            final long before = LayoutSimulator.measured(type, model).instanceSize();
            final long computed = LayoutSimulator.computed(type, model, newTypeByKey).instanceSize();
            after.put(model.name(), computed);
            saved.put(model.name(), before - computed);
        }
        final Map<String, Object> candidate = new LinkedHashMap<>();
        candidate.put("change", rule.description());
        candidate.put("saved", saved);
        candidate.put("after", after);
        candidate.put("feasible", rule.feasible());
        candidate.put("restriction", rule.restriction());
        candidate.put("variant", rule.variant());
        return candidate;
    }
}
