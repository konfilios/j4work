package org.j4work.collections.reports.scorecard.space;

import org.j4work.collections.measurement.format.AuditedClasses;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The hidden-decisions table rows for narrowings that name a variant and cross an 8-byte boundary (the instance
 * actually shrinks) under at least one header model, for classes that are instantiated. The saving is computed.
 */
public final class NarrowingVariants {

    private static final String CURRENT = "CURRENT";
    private static final String COMPACT = "COMPACT";

    private NarrowingVariants() {
    }

    /**
     * Table rows, one per class and variant-defining change, numbered from {@code firstNumber}.
     */
    public static String rows(Map<String, Object> audit, int firstNumber) {
        final List<String> rows = new ArrayList<>();
        int number = firstNumber;
        for (final Object classEntry : ScorecardView.asList(audit.get("classes"))) {
            final Map<String, Object> audited = ScorecardView.asMap(classEntry);
            if (Boolean.TRUE.equals(audited.get("abstract")) || isExtractedOracle(audited)) {
                continue;
            }
            for (final Object candidateEntry : ScorecardView.asList(audited.get("candidates"))) {
                final Map<String, Object> candidate = ScorecardView.asMap(candidateEntry);
                if (isVariantWithSaving(candidate)) {
                    rows.add(row(number++, audited, candidate));
                }
            }
        }
        return String.join("\n", rows);
    }

    /**
     * The extracted oracle is a verbatim copy of the JDK class, so its rows would repeat the JDK ones.
     */
    private static boolean isExtractedOracle(Map<String, Object> audited) {
        return String.valueOf(audited.get("name")).contains(".reference.");
    }

    private static boolean isVariantWithSaving(Map<String, Object> candidate) {
        if (String.valueOf(candidate.get("variant")).isEmpty() || !Boolean.TRUE.equals(candidate.get("feasible"))) {
            return false;
        }
        return saved(candidate, CURRENT) > 0 || saved(candidate, COMPACT) > 0;
    }

    private static long saved(Map<String, Object> candidate, String model) {
        return (Long) ScorecardView.asMap(candidate.get("saved")).get(model);
    }

    private static long after(Map<String, Object> candidate, String model) {
        return (Long) ScorecardView.asMap(candidate.get("after")).get(model);
    }

    private static long before(Map<String, Object> audited, String model) {
        final Map<String, Object> models = ScorecardView.asMap(audited.get("models"));
        return (Long) ScorecardView.asMap(models.get(model)).get("instanceSize");
    }

    private static String row(int number, Map<String, Object> audited, Map<String, Object> candidate) {
        final String className = String.valueOf(audited.get("name"));
        final int lastSeparator = Math.max(className.lastIndexOf('.'), className.lastIndexOf('$'));
        final String simpleName = className.substring(lastSeparator + 1);
        final String origin = AuditedClasses.implementationOf(className).label();
        return "| " + number + " | `Compact" + simpleName + "` " + candidate.get("variant") + " (" + origin
                + " class `" + className + "`) | "
                + saving(audited, candidate) + " | " + candidate.get("restriction") + " | not measured (the saving is "
                + "computed) | " + candidate.get("change") + ", in [the narrowing audit](narrowing-audit.md). Building "
                + "the variant and measuring it with the scorecard is what it would take. |";
    }

    private static String saving(Map<String, Object> audited, Map<String, Object> candidate) {
        return "Instance " + before(audited, CURRENT) + " to " + after(candidate, CURRENT) + " bytes with the default "
                + "header (" + saved(candidate, CURRENT) + " saved), " + before(audited, COMPACT) + " to "
                + after(candidate, COMPACT) + " with compact headers (" + saved(candidate, COMPACT) + " saved).";
    }
}
