package org.j4work.collections.reports.scorecard.time;

import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.SchemaIds;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.RowFilter;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeCellResult;
import org.j4work.collections.measurement.format.TimeRowSet;
import org.j4work.collections.measurement.format.TimeSegments;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Restricts raw files of the time scorecard to the rows of the time row set that is on the class path. A published raw
 * file may be a restriction of a longer run: the cell lines of the other rows are left out and nothing else of a
 * measured line changes, and the header says so with the field {@code restrictedFrom} (the sha256 of the complete file
 * and the number of cells left out). A file with no cell to leave out is copied byte for byte, header included.
 *
 * <p>A published file carries no commit: the header fields {@code commit}, {@code commitRecorded} and
 * {@code commitCorrection} are left out, and the field {@code runId} stands where {@code commit} stood. The run id is
 * the header's own when the {@link RunLedger} has a row for it (or no ledger is given), else the one of the ledger row
 * that has the header's commit (exactly one must); the run id so resolved decides whether the run is public and is the
 * one the published header carries, in place of a different own run id. Nothing else of an unrestricted file
 * changes.
 *
 * <p>What changes besides the omitted lines: {@code cellCount} of the header becomes the number of planned cells of the
 * restricted run, the counts of the closing line are counted again over the cells kept, and in a file of a filtered run
 * ({@link RowFilter}) the {@code rows} of the header list only the rows kept, the file takes the name the runner would
 * give it for that list, and a file that keeps no row is not written. The other fields of the header, known or not,
 * are copied in their order. The {@code seconds} and the loads of the closing line describe the whole run and are kept.
 *
 * <p>Usage: {@code timescorecard restrict <raw directory> <output directory> [--ledger <file>]
 * [--overwrite]}. An output file that
 * already exists with other content is an error unless {@code --overwrite} is given.
 */
public final class TimeRawRestrict {

    /**
     * The header field that marks a restriction.
     */
    public static final String RESTRICTED_FROM = "restrictedFrom";

    private TimeRawRestrict() {
    }

    /**
     * What restricting one file did.
     *
     * @param output       the file written, or null when the file keeps no row
     * @param cellsOmitted the cell lines left out (each cell counted once, the later line of a repeated cell wins)
     * @param unchanged    whether the output is a byte-for-byte copy of the input
     */
    public record Outcome(Path output, long cellsOmitted, boolean unchanged) {
    }

    /**
     * The command {@code restrict} of the {@code timescorecard} tool.
     */
    public static void run(String[] args) throws IOException {
        final List<String> arguments = new ArrayList<>(Arrays.asList(args));
        final boolean overwrite = arguments.remove("--overwrite");
        RunLedger ledger = null;
        final int ledgerOption = arguments.indexOf("--ledger");
        if (ledgerOption >= 0 && ledgerOption + 1 < arguments.size()) {
            ledger = RunLedger.read(Path.of(arguments.get(ledgerOption + 1)));
            arguments.subList(ledgerOption, ledgerOption + 2).clear();
        }
        final List<String> paths = arguments;
        if (paths.size() != 2) {
            throw new IllegalArgumentException("usage: TimeScorecardTool restrict <raw directory> <output directory> "
                    + "[--ledger <file>] [--overwrite]");
        }
        final Set<String> universe = universeOnClassPath();
        for (final Path file : TimeScorecardMerge.rawFilesIn(Path.of(paths.get(0)))) {
            final Outcome outcome = restrict(file, Path.of(paths.get(1)), universe, ledger, overwrite);
            System.out.println(file.getFileName() + " -> " + (outcome.output() == null ? "(no row kept)"
                    : outcome.output().getFileName() + (outcome.unchanged() ? " (unchanged)" : ""))
                    + ", cells omitted: " + outcome.cellsOmitted());
        }
    }

    /**
     * The keys of the rows of the time row set on the class path.
     */
    public static Set<String> universeOnClassPath() {
        final Set<String> keys = new java.util.LinkedHashSet<>(TimeRowSet.mapKeys());
        keys.addAll(TimeRowSet.setKeys());
        return keys;
    }

    /**
     * Restricts one complete raw file to the rows of the universe and writes the result below the directory.
     */
    public static Outcome restrict(Path file, Path outputDirectory, Set<String> universe, RunLedger ledger,
            boolean overwrite) throws IOException {
        final byte[] bytes = Files.readAllBytes(file);
        final String text = new String(bytes, StandardCharsets.UTF_8);
        if (!text.endsWith("\n")) {
            throw new IllegalStateException(file + " does not end with a line break: it is not a complete raw file");
        }
        final String[] lines = text.substring(0, text.length() - 1).split("\n", -1);
        final Map<String, Object> header = parseObject(file, lines[0]);
        final Map<String, Object> end = lines.length > 1 ? parseObject(file, lines[lines.length - 1]) : null;
        if (end == null || !end.containsKey("end")) {
            throw new IllegalStateException(file + " has no end line: it is not a complete raw file");
        }
        final String runId = resolvedRunId(file, header, ledger);
        if (ledger != null && !ledger.isPublic(runId)) {
            System.out.println(file.getFileName() + " left out: its run " + runId + " is not public");
            return new Outcome(null, 0, false);
        }
        final List<String> kept = new ArrayList<>();
        final Set<String> omitted = new HashSet<>();
        final Map<String, TimeCellResult> keptCells = new LinkedHashMap<>();
        for (int number = 1; number < lines.length - 1; number++) {
            // a raw file written before the rename of the project holds the old names: the decision is taken on the
            // current names, and the line that is kept is the recorded one
            final TimeCellResult result = TimeCellResult.fromJson(parseObject(file, LegacyNames.map(lines[number])));
            if (universe.contains(TimeCell.parse(result.cell()).row())) {
                kept.add(lines[number]);
                keptCells.remove(result.cell());
                keptCells.put(result.cell(), result);
            } else {
                omitted.add(result.cell());
            }
        }
        final String segmentId = String.valueOf(header.get("segment"));
        final boolean core = !"extended".equals(header.get(SchemaIds.OPERATION_GROUP_KEY));
        final int forks = ((Number) header.get("forks")).intValue();
        List<String> rows = List.of();
        boolean rowsChanged = false;
        if (header.get("rows") instanceof List<?> listed) {
            rows = listed.stream().map(String::valueOf).filter(row -> universe.contains(LegacyNames.map(row)))
                    .toList();
            if (rows.isEmpty()) {
                return new Outcome(null, omitted.size(), false);
            }
            rowsChanged = rows.size() != listed.size();
        }
        final Map<String, Object> publicHeader = withoutCommit(header, runId);
        if (omitted.isEmpty() && !rowsChanged) {
            final boolean sameHeader = publicHeader.equals(header);
            final String copy = sameHeader ? text
                    : MiniJson.writeLine(publicHeader) + text.substring(lines[0].length());
            return write(outputDirectory.resolve(file.getFileName()), copy.getBytes(StandardCharsets.UTF_8), overwrite,
                    0, sameHeader);
        }
        final Map<String, Object> restrictedHeader = new LinkedHashMap<>(publicHeader);
        final String stem;
        final RowFilter filter;
        if (rows.isEmpty()) {
            filter = RowFilter.NONE;
            // a complete file keeps its own name: the later run of a segment is named <segment>--run-<run id>
            final String fileName = file.getFileName().toString();
            stem = fileName.substring(0, fileName.length() - ".jsonl".length());
        } else {
            restrictedHeader.put("rows", new ArrayList<Object>(rows));
            filter = RowFilter.parse(LegacyNames.map(String.join(",", rows)));
            stem = filter.stem(segmentId);
        }
        restrictedHeader.put("cellCount", TimeSegments.byId(segmentId, core, forks, filter).cells().stream()
                .filter(cell -> universe.contains(cell.row())).count());
        final Map<String, Object> origin = new LinkedHashMap<>();
        origin.put("sha256", sha256(bytes));
        origin.put("cellsOmitted", (long) omitted.size());
        restrictedHeader.put(RESTRICTED_FROM, origin);
        final Map<String, Object> restrictedEnd = new LinkedHashMap<>(end);
        final Map<TimeCellResult.Status, Long> counts = keptCells.values().stream()
                .collect(Collectors.groupingBy(TimeCellResult::status, Collectors.counting()));
        restrictedEnd.put("ok", counts.getOrDefault(TimeCellResult.Status.OK, 0L));
        restrictedEnd.put("failed", counts.getOrDefault(TimeCellResult.Status.FAILED, 0L));
        restrictedEnd.put("notApplicable", counts.getOrDefault(TimeCellResult.Status.NOT_APPLICABLE, 0L));
        restrictedEnd.put("outOfMemory", counts.getOrDefault(TimeCellResult.Status.OUT_OF_MEMORY, 0L));
        final StringBuilder out = new StringBuilder(MiniJson.writeLine(restrictedHeader)).append('\n');
        for (final String line : kept) {
            out.append(line).append('\n');
        }
        out.append(MiniJson.writeLine(restrictedEnd)).append('\n');
        return write(outputDirectory.resolve(stem + ".jsonl"), out.toString().getBytes(StandardCharsets.UTF_8),
                overwrite, omitted.size(), false);
    }

    /**
     * The header without the commit fields, with the resolved run id where the commit stood, or in place of the
     * header's own run id.
     */
    private static Map<String, Object> withoutCommit(Map<String, Object> header, String runId) {
        final Map<String, Object> result = new LinkedHashMap<>();
        for (final Map.Entry<String, Object> field : header.entrySet()) {
            final String name = field.getKey();
            if (name.equals(TimeScorecardMerge.RUN_ID)) {
                result.put(name, runId);
            } else if (name.equals("commit")) {
                if (!header.containsKey(TimeScorecardMerge.RUN_ID)) {
                    result.put(TimeScorecardMerge.RUN_ID, runId);
                }
            } else if (!name.equals("commitRecorded") && !name.equals("commitCorrection")) {
                // the commit fields are recorded history of our commits: not published
                result.put(name, field.getValue());
            }
        }
        return result;
    }

    /**
     * The run of a file: its own run id when the ledger has a row for it or there is no ledger, else the run id of
     * the ledger row of its commit. Null only for a file with neither a run id nor a commit and no ledger.
     */
    private static String resolvedRunId(Path file, Map<String, Object> header, RunLedger ledger) {
        final Object own = header.get(TimeScorecardMerge.RUN_ID);
        if (own != null && (ledger == null || ledger.hasRun(String.valueOf(own)))) {
            return String.valueOf(own);
        }
        if (ledger == null && !header.containsKey("commit")) {
            return null;
        }
        return runIdOfCommit(file, header.get("commit"), ledger);
    }

    private static String runIdOfCommit(Path file, Object commit, RunLedger ledger) {
        if (ledger == null) {
            throw new IllegalStateException(file + " records the commit " + commit + " and has no run id: give "
                    + "--ledger <file> with the row of that commit");
        }
        return ledger.runIdOf(String.valueOf(commit));
    }

    private static Outcome write(Path target, byte[] content, boolean overwrite, long omitted, boolean unchanged)
            throws IOException {
        if (Files.exists(target) && !Arrays.equals(Files.readAllBytes(target), content) && !overwrite) {
            throw new IllegalStateException(target + " exists with other content; give --overwrite to replace it");
        }
        Files.createDirectories(target.toAbsolutePath().getParent());
        Files.write(target, content);
        return new Outcome(target, omitted, unchanged);
    }

    private static Map<String, Object> parseObject(Path file, String line) {
        final Object parsed = MiniJson.parse(line);
        if (!(parsed instanceof Map<?, ?> map)) {
            throw new IllegalStateException(file + " holds a line that is not a JSON object: " + line);
        }
        final Map<String, Object> copy = new LinkedHashMap<>();
        map.forEach((key, value) -> copy.put(String.valueOf(key), value));
        return copy;
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException missing) {
            throw new IllegalStateException("SHA-256 is required by the JDK specification, but missing", missing);
        }
    }
}
