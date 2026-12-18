package org.j4work.collections.reports.readme;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.Multiples;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.measurement.format.Unit;
import org.j4work.collections.measurement.format.ValueKind;

/**
 * The named figures of the README text, each read from the recorded data with its source. The template refers to a
 * figure as {@code {{name}}}; no figure is typed in the template. A figure is added by one call of {@link #bytes},
 * {@link #perEntry}, {@link #ratio} or {@link #timeRatio}, in {@link #memory} or {@link #timeFigures}. A time is
 * shown only as a ratio against the JDK baseline.
 */
public final class ReadmeFigures {

    /**
     * The entry count of the huge size class.
     */
    static final long MILLION = 1_048_576L;

    private static final String JDK_MAP_KEY = "JDK ConcurrentHashMap";
    private static final String JDK_SET_KEY = "JDK ConcurrentHashMap.newKeySet()";
    private static final String OBJECT_SET_KEY = "j4work ObjectConcurrentHashSet";
    private static final String JCTOOLS_SET_KEY = "JCTools NonBlockingHashSet";
    private static final String LONG_LONG_KEY = "j4work LongLongConcurrentHashMap";
    private static final String INT_INT_KEY = "j4work IntIntConcurrentHashMap";
    private static final String OBJECT_OBJECT_MAP = "ObjectObjectConcurrentHashMap";
    private static final String OBJECT_KEYS = MapShape.keysId(KeyKind.OBJECT);
    private static final String INT_KEYS = MapShape.keysId(KeyKind.INT);
    private static final String LONG_KEYS = MapShape.keysId(KeyKind.LONG);
    private static final String LONG_OBJECT_KEY = "j4work LongObjectConcurrentHashMap";
    private static final String JCTOOLS_LONG_KEY = "JCTools NonBlockingHashMapLong";
    private static final String LONG_LONG_SHAPE = new MapShape(KeyKind.LONG, ValueKind.LONG).id();
    private static final String INT_INT_SHAPE = new MapShape(KeyKind.INT, ValueKind.INT).id();

    private final ReadmeData data;
    private final Map<String, ReadmeFigure> figures = new LinkedHashMap<>();

    /**
     * The figures of the README over the recorded data.
     */
    public ReadmeFigures(ReadmeData data) {
        this.data = data;
        memory();
    }

    /**
     * The figures by name, in the order they were added.
     */
    public Map<String, ReadmeFigure> all() {
        return figures;
    }

    /**
     * The figure of a name; fails when there is none, so that a template cannot name a figure that does not exist.
     */
    public ReadmeFigure get(String name) {
        final ReadmeFigure figure = figures.get(name);
        if (figure == null) {
            throw new IllegalArgumentException("the README has no figure named " + name + "; the figures are "
                    + figures.keySet());
        }
        return figure;
    }

    private void memory() {
        perEntryFigures("long-long-per-entry", "jdk-long-long-per-entry", "long-long-ratio", LONG_LONG_KEY,
                JDK_MAP_KEY, LONG_LONG_SHAPE);
        perEntryFigures("int-int-per-entry", "jdk-int-int-per-entry", "int-int-ratio", INT_INT_KEY, JDK_MAP_KEY,
                INT_INT_SHAPE);
        longObjectFigures();
        setFigures();
        smallContainerFigures();
        timeFigures();
        put("space-run", data.spaceRunId(), "the id of the space run file");
        put("time-run", data.timeRunId(), "the id of the time run file");
    }

    /**
     * Bytes per entry of a row and of the JDK's map in the same shape at the huge size class, and the first over the
     * second.
     */
    private void perEntryFigures(String name, String jdkName, String ratioName, String rowKey, String jdkKey,
            String shapeId) {
        final long ours = data.spaceBytes(rowKey, shapeId, SizeClass.HUGE);
        final long jdk = data.spaceBytes(jdkKey, shapeId, SizeClass.HUGE);
        perEntry(name, ours, spaceShapeSource(rowKey, shapeId, SizeClass.HUGE));
        perEntry(jdkName, jdk, spaceShapeSource(jdkKey, shapeId, SizeClass.HUGE));
        ratio(ratioName, ours, jdk, rowKey + " over " + jdkKey + " " + shapeId);
    }

    /**
     * Bytes per entry of the maps with {@code long} keys and object values at the huge size class: j4work's, the JDK's
     * map over boxed keys and JCTools', and the first and the last over the JDK's.
     */
    private void longObjectFigures() {
        perEntryFigures("long-object-per-entry", "jdk-long-object-per-entry", "long-object-ratio",
                LONG_OBJECT_KEY, JDK_MAP_KEY, LONG_KEYS);
        final long jctools = data.spaceBytes(JCTOOLS_LONG_KEY, LONG_KEYS, SizeClass.HUGE);
        perEntry("jctools-long-object-per-entry", jctools, spaceShapeSource(JCTOOLS_LONG_KEY, LONG_KEYS,
                SizeClass.HUGE));
        ratio("jctools-long-object-ratio", jctools, data.spaceBytes(JDK_MAP_KEY, LONG_KEYS, SizeClass.HUGE),
                JCTOOLS_LONG_KEY + " over " + JDK_MAP_KEY + " " + LONG_KEYS);
    }

    private void timeFigures() {
        final String jdk = JDK_MAP_KEY;
        final String jctools = "JCTools NonBlockingHashMap";
        final String ours = "j4work " + OBJECT_OBJECT_MAP;
        timeRatio("jctools-get-hit-huge-ratio", jctools, jdk, KeyKind.OBJECT, SizeClass.HUGE, "getHit");
        timeRatio("jctools-get-miss-huge-ratio", jctools, jdk, KeyKind.OBJECT, SizeClass.HUGE, "getMiss");
        timeRatio("ours-get-hit-huge-ratio", ours, jdk, KeyKind.OBJECT, SizeClass.HUGE, "getHit");
        longObjectTimeFigures();
    }

    /**
     * The lookups in the maps with {@code long} keys and object values, at one thread: j4work's and JCTools' over the
     * JDK's map with boxed keys, for a present and an absent key at the large and the huge size class.
     */
    private void longObjectTimeFigures() {
        for (final SizeClass sizeClass : List.of(SizeClass.LARGE, SizeClass.HUGE)) {
            final String size = sizeClass.name().toLowerCase(Locale.ROOT);
            timeRatio("long-get-hit-" + size + "-ours-ratio", LONG_OBJECT_KEY, JDK_MAP_KEY, KeyKind.LONG, sizeClass,
                    "getHit");
            timeRatio("long-get-hit-" + size + "-jctools-ratio", JCTOOLS_LONG_KEY, JDK_MAP_KEY, KeyKind.LONG,
                    sizeClass, "getHit");
            timeRatio("long-get-miss-" + size + "-ours-ratio", LONG_OBJECT_KEY, JDK_MAP_KEY, KeyKind.LONG, sizeClass,
                    "getMiss");
            timeRatio("long-get-miss-" + size + "-jctools-ratio", JCTOOLS_LONG_KEY, JDK_MAP_KEY, KeyKind.LONG,
                    sizeClass, "getMiss");
        }
    }

    /**
     * The figures of the sets: bytes per element of the generic sets over boxed Integer elements (the {@code int-keys}
     * cells at the huge size class), and the empty sets, which hold no element and so have one figure.
     */
    private void setFigures() {
        final long setBytes = data.spaceBytes(OBJECT_SET_KEY, INT_KEYS, SizeClass.HUGE);
        final long jdkSetBytes = data.spaceBytes(JDK_SET_KEY, INT_KEYS, SizeClass.HUGE);
        perEntry("set-per-element", setBytes, spaceShapeSource(OBJECT_SET_KEY, INT_KEYS, SizeClass.HUGE));
        perEntry("jdk-set-per-element", jdkSetBytes, spaceShapeSource(JDK_SET_KEY, INT_KEYS, SizeClass.HUGE));
        perEntry("jctools-set-per-element", data.spaceBytes(JCTOOLS_SET_KEY, INT_KEYS, SizeClass.HUGE),
                spaceShapeSource(JCTOOLS_SET_KEY, INT_KEYS, SizeClass.HUGE));
        final long setEmpty = data.spaceBytes(OBJECT_SET_KEY, OBJECT_KEYS, SizeClass.EMPTY);
        final long jdkSetEmpty = data.spaceBytes(JDK_SET_KEY, OBJECT_KEYS, SizeClass.EMPTY);
        bytes("set-empty", setEmpty, spaceShapeSource(OBJECT_SET_KEY, OBJECT_KEYS, SizeClass.EMPTY));
        bytes("jdk-set-empty", jdkSetEmpty, spaceShapeSource(JDK_SET_KEY, OBJECT_KEYS, SizeClass.EMPTY));
        ratio("set-empty-ratio", setEmpty, jdkSetEmpty, "set-empty over jdk-set-empty");
        ratio("set-per-element-ratio", setBytes, jdkSetBytes, "set-per-element over jdk-set-per-element");
    }

    private void smallContainerFigures() {
        final String viewless = "j4work ViewlessConcurrentHashMap(SMALL)";
        final long viewlessEmpty = data.spaceBytes(viewless, KeyKind.OBJECT, SizeClass.EMPTY);
        final long jdkEmpty = data.spaceBytes(JDK_MAP_KEY, KeyKind.OBJECT, SizeClass.EMPTY);
        final long smallOne = data.spaceBytes(viewless, KeyKind.OBJECT, SizeClass.ONE);
        final long jdkOne = data.spaceBytes(JDK_MAP_KEY, KeyKind.OBJECT, SizeClass.ONE);
        final String jdkSized = "JDK ConcurrentHashMap(1)";
        bytes("viewless-empty", viewlessEmpty, spaceSource(viewless, KeyKind.OBJECT, SizeClass.EMPTY));
        bytes("jdk-map-empty", jdkEmpty, spaceSource(JDK_MAP_KEY, KeyKind.OBJECT, SizeClass.EMPTY));
        bytes("small-map-one", smallOne, spaceSource(viewless, KeyKind.OBJECT, SizeClass.ONE));
        bytes("jdk-map-one", jdkOne, spaceSource(JDK_MAP_KEY, KeyKind.OBJECT, SizeClass.ONE));
        bytes("jdk-sized-map-one", data.spaceBytes(jdkSized, KeyKind.OBJECT, SizeClass.ONE),
                spaceSource(jdkSized, KeyKind.OBJECT, SizeClass.ONE));
        bytes("jctools-map-empty", data.spaceBytes("JCTools NonBlockingHashMap", KeyKind.OBJECT, SizeClass.EMPTY),
                spaceSource("JCTools NonBlockingHashMap", KeyKind.OBJECT, SizeClass.EMPTY));
        ratio("map-empty-ratio", viewlessEmpty, jdkEmpty, "viewless-empty over jdk-map-empty");
        ratio("small-map-one-ratio", smallOne, jdkOne, "small-map-one over jdk-map-one");
    }

    private String spaceSource(String rowKey, KeyKind kind, SizeClass sizeClass) {
        return spaceShapeSource(rowKey, MapShape.keysId(kind), sizeClass);
    }

    private String spaceShapeSource(String rowKey, String shapeId, SizeClass sizeClass) {
        return data.spaceRunId() + " " + rowKey + " " + shapeId + " " + sizeClass;
    }

    private void bytes(String name, long bytes, String source) {
        put(name, Unit.BYTES.format((double) bytes), source);
    }

    private void perEntry(String name, long bytes, String source) {
        put(name, Unit.BYTES_PER_ENTRY.format((double) bytes / MILLION), source);
    }

    private void ratio(String name, long ours, long theirs, String source) {
        put(name, Multiples.ratio((double) ours / theirs), source);
    }

    /**
     * Adds the time of an operation as a ratio against a baseline row of the same cell, in the form ours over the
     * baseline's, one thread. Both cells must be of assessed segments, or the data refuses and the render fails.
     */
    void timeRatio(String name, String rowKey, String baselineKey, KeyKind kind, SizeClass sizeClass,
            String operation) {
        final ReadmeTimeValue value = data.timeCell(rowKey, kind, sizeClass, operation);
        final ReadmeTimeValue baseline = data.timeCell(baselineKey, kind, sizeClass, operation);
        put(name, Multiples.ratio(value.nanoseconds() / baseline.nanoseconds()), data.timeRunId() + " " + rowKey
                + " over " + baselineKey + " " + kind + " " + sizeClass + " " + operation + " " + value.segment());
    }

    private void put(String name, String text, String source) {
        if (figures.put(name, new ReadmeFigure(text, source)) != null) {
            throw new IllegalArgumentException("the README figure " + name + " is defined twice");
        }
    }
}
