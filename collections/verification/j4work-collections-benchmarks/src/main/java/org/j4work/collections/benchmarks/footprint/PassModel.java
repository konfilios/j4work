package org.j4work.collections.benchmarks.footprint;

/**
 * The header model one measuring pass of the space scorecard reports under, and the one it was measured under: the
 * JVM the pass runs on decides it. A JVM that has compact object headers switched on measures {@link #COMPACT}, every
 * other JVM {@link #CURRENT}; the layouter is that of the running JVM in both cases ({@link HeaderModel#CURRENT}),
 * so no layout is simulated.
 */
public enum PassModel {
    CURRENT("default headers, measured (12 bytes; arrays 16)", ""),
    COMPACT("compact headers, measured (8 bytes; arrays 12)", "-XX:+UseCompactObjectHeaders");

    /**
     * The name of the JVM option that switches compact object headers on.
     */
    public static final String COMPACT_HEADERS_OPTION = "UseCompactObjectHeaders";

    private final String label;
    private final String flag;

    PassModel(String label, String flag) {
        this.label = label;
        this.flag = flag;
    }

    public String label() {
        return label;
    }

    /**
     * The command-line flag that makes a JVM measure under this model; empty for the default.
     */
    public String flag() {
        return flag;
    }

    /**
     * The model of the JVM that answers these options: {@link #COMPACT} when it has compact object headers on.
     */
    public static PassModel of(JvmOptions options) {
        return options.isOn(COMPACT_HEADERS_OPTION) ? COMPACT : CURRENT;
    }
}
