package org.j4work.collections.reports.scorecard.time;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.SchemaIds;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.measurement.format.TailScenario;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeCellResult;
import org.j4work.collections.measurement.format.TimeSegment;
import org.j4work.collections.measurement.format.TimeSegments;
import org.j4work.collections.measurement.format.ValueKind;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * INVENTED time scorecard data, for the tests of the merge, the charts and the pages only. The numbers come from a
 * formula of the row, operation, size and thread count, not from any measurement, and carry a header that says so; no
 * page under docs/ is ever rendered from them (the page generator refuses a dataset marked {@code invented}, and
 * {@code TimeFixtureTest} checks that nothing under docs/ carries the marker). The fixture covers the object-key
 * segments of the maps and sets and the segments of the maps with int keys and int values; a few cells are
 * deliberately gaps (a failure, an exhausted heap, a cell that never ran) and one segment is deliberately above the
 * quiet load.
 *
 * <p>Regenerate the committed files with {@code TimeFixture <directory>}; {@code TimeFixtureTest} fails when they
 * differ from this class. The pages and charts rendered from them, which {@code TimeScorecardMarkdownTest} compares
 * byte for byte, are regenerated afterwards with {@code TimeFixtureGolden}.
 */
public final class TimeFixture {

    /**
     * The marker every invented header and every guard looks for.
     */
    static final String MARKER = "INVENTED NUMBERS FOR TESTS, NOT A MEASUREMENT";

    /**
     * Where the committed fixture lives, relative to the module directory.
     */
    static final Path COMMITTED = Path.of("src", "test", "resources", "time-fixture");

    private static final String HASH_ROW_FAILED = "Eclipse UnifiedMap|OBJECT|ONE|getMiss|1";
    private static final String HASH_ROW_OOM = "fastutil Object2ObjectOpenHashMap|OBJECT|HUGE|putNewChurn|1";
    private static final String NOT_RUN = "JDK HashMap|OBJECT|SMALL|getHit|1";
    private static final String UNASSESSED_SEGMENT = "maps-object-structure-t1";
    private static final int RUNS = 7;
    private static final MapShape OBJECT_SHAPE = new MapShape(KeyKind.OBJECT, ValueKind.OBJECT);

    /**
     * The one primitive-valued shape of the fixture.
     */
    static final MapShape PRIMITIVE_SHAPE = new MapShape(KeyKind.INT, ValueKind.INT);

    private TimeFixture() {
    }

    /**
     * The ids of the segments the fixture holds: every object-key segment of the core operation group, and the
     * segments of the maps with int keys and int values.
     */
    public static List<String> segmentIds() {
        return TimeSegments.all(true, 2).stream().filter(segment -> segment.shape().equals(OBJECT_SHAPE)
                || segment.shape().equals(PRIMITIVE_SHAPE)).map(TimeSegment::id).toList();
    }

    public static void write(Path directory) throws IOException {
        Files.createDirectories(directory);
        for (final String id : segmentIds()) {
            final TimeSegment segment = TimeSegments.byId(id, true, 2);
            final StringBuilder file = new StringBuilder();
            file.append(MiniJson.writeLine(header(segment))).append('\n');
            int ok = 0;
            int failed = 0;
            int notApplicable = 0;
            int exhausted = 0;
            for (final TimeCell cell : segment.cells()) {
                if (cell.id().equals(NOT_RUN)) {
                    continue;
                }
                final TimeCellResult result = result(cell);
                file.append(MiniJson.writeLine(result.toJson())).append('\n');
                switch (result.status()) {
                    case OK -> ok++;
                    case FAILED -> failed++;
                    case NOT_APPLICABLE -> notApplicable++;
                    case OUT_OF_MEMORY -> exhausted++;
                }
            }
            final Map<String, Object> end = new LinkedHashMap<>();
            end.put("end", Boolean.TRUE);
            end.put("ok", (long) ok);
            end.put("failed", (long) failed);
            end.put("notApplicable", (long) notApplicable);
            end.put("outOfMemory", (long) exhausted);
            end.put("skippedSettled", 0L);
            end.put("maxLoad1", id.equals(UNASSESSED_SEGMENT) ? 3.4 : 1.2);
            end.put("loadAfter", 0.5);
            end.put("seconds", 1000L);
            file.append(MiniJson.writeLine(end)).append('\n');
            Files.writeString(directory.resolve(id + ".jsonl"), file.toString());
        }
    }

    private static Map<String, Object> header(TimeSegment segment) {
        final Map<String, Object> header = new LinkedHashMap<>();
        header.put("schema", "j4work-collections-time-raw-1");
        header.put("segment", segment.id());
        header.put(SchemaIds.OPERATION_GROUP_KEY, "core");
        header.put("invented", Boolean.TRUE);
        header.put("note", MARKER);
        header.put("host", "fixture");
        header.put("date", "2000-01-01");
        header.put("java", "21.0.0");
        header.put("cpus", 8L);
        header.put("memoryBytes", 7_900_000_000L);
        header.put("jvmArgs", "-Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch");
        header.put("commit", "fixture");
        header.put("forks", 2L);
        header.put("warmup", "3x1s");
        header.put("measurement", "5x1s");
        header.put("unit", "ns/op");
        header.put("tail", "3 warm-up and 7 recorded runs per tail cell");
        header.put("cellCount", (long) segment.cells().size());
        header.put("loadBefore", 0.4);
        return header;
    }

    /**
     * The invented result of a cell.
     */
    static TimeCellResult result(TimeCell cell) {
        if (cell.id().equals(HASH_ROW_FAILED)) {
            return TimeCellResult.unmeasured(cell.id(), TimeCellResult.Status.FAILED,
                    "java.lang.IllegalStateException: invented failure");
        }
        if (cell.id().equals(HASH_ROW_OOM)) {
            return TimeCellResult.unmeasured(cell.id(), TimeCellResult.Status.OUT_OF_MEMORY,
                    "the heap is too small for the cell: invented");
        }
        if (TailScenario.ofId(cell.operation()) != null) {
            return tail(cell);
        }
        final double score = inventedNanoseconds(cell);
        return TimeCellResult.measured(cell.id(), score, score * 0.01, List.of(score * 0.99, score * 1.01), 10);
    }

    private static double rowFactor(String row) {
        return 0.6 + Math.floorMod(row.hashCode(), 1000) / 1000.0 * 1.2;
    }

    private static boolean treeLike(String row) {
        return row.contains("Tree") || row.contains("SkipList");
    }

    private static double log2(int fill) {
        return Math.log(fill) / Math.log(2);
    }

    private static double inventedNanoseconds(TimeCell cell) {
        final int fill = SizeClass.valueOf(cell.sizeClass()).fillLevel();
        final double factor = rowFactor(cell.row());
        final double cache = 1 + 0.12 * log2(fill) + (fill >= SizeClass.HUGE.fillLevel() ? 2 : 0);
        final double order = treeLike(cell.row()) ? 1 + 0.35 * log2(fill) : 1;
        final double threads = cell.threads() == 1 ? 1 : 1 + 0.4 * factor;
        return switch (cell.operation()) {
            case "getHit", "containsHit" -> 14 * factor * cache * order * threads;
            case "getMiss", "containsMiss" -> 11 * factor * cache * order * threads;
            case "putNewChurn" -> 55 * factor * cache * order * (cell.threads() == 1 ? 1 : 1.5 + factor);
            case "putExisting" -> 24 * factor * cache * order;
            case "growFromEmpty" -> fill * 38 * factor * order + 80;
            case "mixed90To10" -> 17 * factor * cache * order * (cell.threads() == 1 ? 1 : 1.3 + 0.5 * factor);
            case "size" -> 2.5 + (cell.row().contains("ConcurrentLinked") ? fill * 3 : 0.4 * factor);
            case "isEmpty" -> 2 + 0.3 * factor;
            case "iterateKeys" -> fill * 4.5 * factor * order + 40;
            case "snapshot" -> 85 * factor;
            case "snapshotIterate" -> fill * 21 * factor + 60;
            case "chainOnly" -> 1.5 * (1 + 0.05 * log2(fill));
            default -> throw new IllegalArgumentException("no invented number for " + cell.operation());
        };
    }

    private static TimeCellResult tail(TimeCell cell) {
        final int fill = SizeClass.valueOf(cell.sizeClass()).fillLevel();
        final double factor = rowFactor(cell.row());
        final TailScenario scenario = TailScenario.ofId(cell.operation());
        final boolean growth = scenario.growth();
        final boolean cooperative = cell.row().contains("Concurrent") || cell.row().contains("NonBlocking");
        final double spike = (treeLike(cell.row()) ? 4_000 * factor
                : fill * (cooperative ? 3 : 18) * factor) * (scenario.snapshotter() ? 2 : 1);
        final List<Double> perRun = new ArrayList<>();
        final Map<String, List<Object>> lists = new LinkedHashMap<>();
        for (final String key : List.of("p50", "p99", "p999", "p9999", "max", "argMax", "gcCount", "gcMillis")) {
            lists.put(key, new ArrayList<>());
        }
        final List<Object> means = new ArrayList<>();
        for (int run = 0; run < RUNS; run++) {
            final long max = Math.round(spike * (1 + 0.03 * run));
            final long p50 = Math.round(40 * factor);
            final long p999 = growth ? Math.round(300 * factor) : Math.round(150 * factor + run);
            lists.get("p50").add(p50);
            lists.get("p99").add(Math.round(120 * factor));
            lists.get("p999").add(p999);
            lists.get("p9999").add(Math.round(p999 * 3.0));
            lists.get("max").add(max);
            lists.get("argMax").add((long) (fill * 3 / 4 + run));
            lists.get("gcCount").add(0L);
            lists.get("gcMillis").add(0L);
            means.add(p50 * 1.2);
            perRun.add(growth ? (double) max : (double) p999);
        }
        final Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("warmupRuns", 3L);
        detail.put("recordedRuns", (long) RUNS);
        detail.putAll(lists);
        detail.put("meanNs", means);
        final Map<String, Object> overhead = new LinkedHashMap<>();
        overhead.put("p50Before", 24L);
        overhead.put("p99Before", 31L);
        overhead.put("p50After", 24L);
        overhead.put("p99After", 30L);
        detail.put("timerOverheadNs", overhead);
        if (scenario.snapshotter()) {
            detail.putAll(snapshotDetail(scenario, factor, fill));
        }
        return TimeCellResult.measured(cell.id(), perRun.get(RUNS / 2), perRun, detail);
    }

    /**
     * The invented detail of a cell under snapshots: the snapshotter's numbers and the writers' operations.
     */
    private static Map<String, Object> snapshotDetail(TailScenario scenario, double factor, int fill) {
        final Map<String, List<Object>> lists = new LinkedHashMap<>();
        for (final String key : List.of("snapshotCount", "snapshotP50", "snapshotP99", "snapshotP999", "snapshotMax",
                "writerOperations")) {
            lists.put(key, new ArrayList<>());
        }
        for (int run = 0; run < RUNS; run++) {
            lists.get("snapshotCount").add((long) (fill / 400 + 50 + run));
            lists.get("snapshotP50").add(Math.round(900 * factor));
            lists.get("snapshotP99").add(Math.round(2_500 * factor));
            lists.get("snapshotP999").add(Math.round(6_000 * factor));
            lists.get("snapshotMax").add(Math.round(15_000 * factor) + run);
            lists.get("writerOperations").add((long) (fill / 2 + 1_000 * run));
        }
        final Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("snapshotPeriodNs", 1_000_000L);
        for (final Map.Entry<String, List<Object>> entry : lists.entrySet()) {
            if (scenario.writers() > 0 || !entry.getKey().equals("writerOperations")) {
                detail.put(entry.getKey(), entry.getValue());
            }
        }
        return detail;
    }

    public static void main(String[] args) throws IOException {
        write(Path.of(args[0]));
    }
}
