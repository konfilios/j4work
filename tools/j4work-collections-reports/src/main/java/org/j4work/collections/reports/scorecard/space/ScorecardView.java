package org.j4work.collections.reports.scorecard.space;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Typed access to a parsed run document for the Markdown renderer.
 */
public final class ScorecardView {

    private final Map<String, Object> document;
    private final SpaceRun run;

    public ScorecardView(Object parsed) {
        this.document = asMap(parsed);
        this.run = SpaceRunReader.read(document);
    }

    /**
     * The run in the one in-memory form of both schemas: cells by map shape, rows with value kinds, header models
     * that say whether they were measured or simulated. Refuses a document of another schema, naming it.
     */
    public SpaceRun run() {
        return run;
    }

    public static Map<String, Object> asMap(Object value) {
        // MiniJson produces String-keyed maps for every JSON object; generics cannot say so
        @SuppressWarnings("unchecked") final Map<String, Object> map = (Map<String, Object>) value;
        return map;
    }

    public static List<Object> asList(Object value) {
        // MiniJson produces lists of values for every JSON array; generics cannot say so
        @SuppressWarnings("unchecked") final List<Object> list = (List<Object>) value;
        return list;
    }

    public String text(String key) {
        return String.valueOf(document.get(key));
    }

    /**
     * The sentence that says what the run measured, with what and where it is recorded: deep sizes by JOL, the JDK
     * they were measured on and the run's id. A run records no date: a deep size is computed from object layouts, so
     * the JVM version is what identifies it.
     */
    public String provenance() {
        final SpaceHeaderModel standard = run.headerModel("CURRENT");
        final SpaceHeaderModel compact = run.headerModel("COMPACT");
        if (!compact.measured()) {
            return "Deep sizes measured with JOL " + run.jol() + " on JDK " + standard.java() + ", run `"
                    + run.runId() + "`.";
        }
        return "Deep sizes measured with JOL " + run.jol() + " on JDK " + standard.java() + " with the default "
                + "headers and on JDK " + compact.java() + " with compact object headers, run `" + run.runId() + "`.";
    }

    public boolean flag(String key) {
        return Boolean.TRUE.equals(document.get(key));
    }

    List<Map<String, Object>> entries(String key) {
        final List<Map<String, Object>> result = new ArrayList<>();
        for (final Object element : asList(document.get(key))) {
            result.add(asMap(element));
        }
        return result;
    }
}
