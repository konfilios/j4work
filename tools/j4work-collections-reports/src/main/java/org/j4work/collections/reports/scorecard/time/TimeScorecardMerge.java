package org.j4work.collections.reports.scorecard.time;

import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.j4work.collections.measurement.format.LoadRule;
import org.j4work.collections.measurement.format.RunIds;
import org.j4work.collections.measurement.format.SchemaIds;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.RowFilter;
import org.j4work.collections.measurement.format.TailScenario;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeCellResult;
import org.j4work.collections.measurement.format.TimeRawFile;
import org.j4work.collections.measurement.format.TimeRowSet;
import org.j4work.collections.measurement.format.TimeSegment;
import org.j4work.collections.measurement.format.TimeSegments;

/**
 * Merges the raw segment files of a run into the one canonical file the pages are rendered from, as the space
 * scorecard's run file is: {@code data/time-<12 hex>.json}, the hash of its content. Every raw file must be complete
 * (it ends with its end line) and must belong to a segment of the plan; a cell that is in no raw file of a segment that
 * ran is recorded as {@code not-run}, a cell in a raw file that is not in the segment is an error, and a cell in two
 * files is an error that names both, except that a filtered file supersedes the complete run's cells of its rows
 * (below). A segment that does not meet the load rule ({@link LoadRule#ASSESSED_RULE}) is carried, not dropped, and
 * marked as not assessed (docs/measurements/method.md): its numbers are on the page as a smoke test, never as
 * evidence.
 *
 * <p>A segment has one raw file of the complete run and, besides it, any number of filtered raw files, whose header
 * lists the {@code rows} they were restricted to ({@link RowFilter}): rows that joined the time row set after the
 * complete run, measured alone, usually at a later commit. The complete run's file is then expected to hold the cells
 * of the other rows only, so the cells of the filtered rows that it lacks are not {@code not-run}; a segment document
 * is written for each file, with its own commit and, for a filtered file, its rows. Each row of the merged file lists
 * the commits its cells were measured at, which differ between rows in exactly this case.
 *
 * <p>A filtered file answers for every cell of the rows in its header, unless a later filtered file lists the row
 * too (below). The cells of those rows in the complete run's file of the segment are superseded: not merged, whatever
 * their status, and not an error. This is the case of a row that was in the complete run and is measured again later,
 * because cells exist for it that did not at the time of the run. The segment document of the complete run's file then
 * has a {@code superseded} field with the number of cells, their rows and the filtered files that answer instead, and
 * its counts are those of the cells it still answers for.
 *
 * <p>A row can be measured alone more than once, for instance again after a fix. When a row is listed in the header
 * of more than one filtered file of a segment, the file whose header {@code date} ({@code yyyy-MM-dd}, compared as
 * text) is the latest answers for every cell of that row, and the cells of the row in every earlier filtered file are
 * superseded in the same way, so the earlier file stays in the directory as it was recorded. A file some of whose rows
 * are superseded keeps answering for the others, and its {@code superseded} field says what it lost, possibly all of
 * its cells. Two files that list the row and share the latest date are ambiguous, and a missing or malformed date in
 * a file that takes part in such a conflict cannot be ordered: the merge refuses both, naming the row, the segment and
 * the files. The result does not depend on the order of the files given.
 *
 * <p>A segment may also have more than one complete raw file, each a run of the whole segment. The one with the
 * latest header {@code date} answers for the segment, a tie in the date is broken by the {@code runId} (text order),
 * and a tie in both is refused, naming the two files. Every earlier complete file stays in the merged document as a
 * segment entry with its cells' count in {@code superseded}, which covers all its cells, the rows that the later run
 * no longer has included, and names the later file in {@code by}. A filtered file supersedes rows of a complete file
 * only if its header date is later than the complete file's (or the two cannot be ordered, or are equal, as before);
 * a filtered file that is earlier than the answering complete file is superseded for the rows that file holds.
 */
public final class TimeScorecardMerge {

    private static final String LOAD_BEFORE = "loadBefore";

    /**
     * Header field of a raw file whose commit label was corrected: the value the runner recorded.
     */
    static final String COMMIT_RECORDED = "commitRecorded";

    /**
     * Header field of a raw file that names the run it belongs to, and the field that carries it on in the merge.
     */
    static final String RUN_ID = "runId";
    private static final Set<String> OPTIONAL_SEGMENT_FIELDS = Set.of(RUN_ID, "commit", COMMIT_RECORDED,
            "commitCorrection");
    private static final String SETTLE_SECONDS = "settleSeconds";
    private static final String OWN_THREADS = "ownThreads";
    private static final String LOAD_AFTER = "loadAfter";
    private static final String MAX_LOAD = "maxLoad1";

    private TimeScorecardMerge() {
    }

    /**
     * The raw files of a directory, by name.
     */
    public static List<Path> rawFilesIn(Path directory) throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            return files.filter(file -> file.getFileName().toString().endsWith(".jsonl")).sorted().toList();
        }
    }

    /**
     * A raw file read and tied to the plan of its segment.
     */
    private record Raw(Path file, TimeRawFile.Contents contents, String segmentId, TimeSegment whole,
            RowFilter filter, TimeSegment scope, TimeSegment ran, Set<String> lost,
            Map<String, List<String>> claimedBy) {

        /**
         * The commit of the header, or null in a file of the public set, which does not carry one.
         */
        String commit() {
            return headerText("commit");
        }

        /**
         * The run id of the header, or null in a file that only records its commit.
         */
        String runId() {
            return headerText(RUN_ID);
        }

        private String headerText(String field) {
            final Object value = contents.header().get(field);
            return value == null ? null : String.valueOf(value);
        }

        /**
         * Whether another file of the same segment answers for the cell, so this file's cell is superseded.
         */
        boolean supersedes(TimeCellResult result) {
            return !lost.isEmpty() && lost.contains(TimeCell.parse(result.cell()).row());
        }

        /**
         * The cells of the file that another file of its segment answers for instead.
         */
        List<TimeCellResult> supersededCells() {
            return contents.cells().stream().filter(this::supersedes).toList();
        }
    }

    /**
     * Merges the raw files; the document is the content of the canonical file, its {@code runId} first.
     */
    public static Map<String, Object> merge(List<Path> rawFiles) throws IOException {
        return merge(rawFiles, List.of());
    }

    /**
     * As {@link #merge(List)}, recording the pairs of commits whose difference was reviewed ({@code reviewedDiffs},
     * after the commits, only when there is one, so a run without a reviewed pair is unchanged). When the raw files
     * carry run ids and no commits, the pairs are pairs of those run ids.
     */
    public static Map<String, Object> merge(List<Path> rawFiles, List<ReviewedDiff> reviewed) throws IOException {
        final List<Raw> raws = readAll(rawFiles);
        final List<Object> segments = new ArrayList<>();
        final CellTree cells = new CellTree();
        final Map<String, Path> cellFiles = new HashMap<>();
        final Map<String, Set<String>> commitsOfRows = new LinkedHashMap<>();
        final Map<String, Set<String>> runIdsOfRows = new LinkedHashMap<>();
        final Set<String> commits = new LinkedHashSet<>();
        final Set<String> runIds = new TreeSet<>();
        final Set<String> javas = new LinkedHashSet<>();
        boolean invented = false;
        for (final Raw raw : raws) {
            final Map<String, Object> header = raw.contents().header();
            addIfPresent(commits, raw.commit());
            addIfPresent(runIds, raw.runId());
            javas.add(String.valueOf(header.get("java")));
            invented |= Boolean.TRUE.equals(header.get("invented"));
            segments.add(segmentDocument(header, raw.contents().end(), counts(raw), raw.filter(), raw));
            final Set<String> allowed = new HashSet<>();
            (raw.filter().active() ? raw.ran() : raw.whole()).cells().forEach(cell -> allowed.add(cell.id()));
            for (final TimeCellResult result : raw.contents().cells()) {
                if (!allowed.contains(result.cell())) {
                    throw new IllegalStateException(raw.file() + " holds the cell " + result.cell()
                            + ", which is not in the segment " + raw.segmentId()
                            + (raw.filter().active() ? " for the rows " + raw.filter().rows() : ""));
                }
                if (raw.supersedes(result)) {
                    continue;
                }
                final Path earlier = cellFiles.put(result.cell(), raw.file());
                if (earlier != null) {
                    throw new IllegalStateException("the cell " + result.cell() + " is in two raw files: " + earlier
                            + " and " + raw.file());
                }
                final TimeCell cell = TimeCell.parse(result.cell());
                cells.place(cell, cellDocument(result, raw.segmentId()));
                addIfPresent(commitsOfRows.computeIfAbsent(cell.row(), ignored -> new TreeSet<>()), raw.commit());
                addIfPresent(runIdsOfRows.computeIfAbsent(cell.row(), ignored -> new TreeSet<>()), raw.runId());
            }
        }
        // a cell that no file of its segment answers for is not-run; a cell another file holds is not, whatever file
        // was expected to hold it
        for (final Raw raw : raws) {
            for (final TimeCell cell : raw.scope().cells()) {
                if (!cellFiles.containsKey(cell.id())) {
                    cells.place(cell, notRun(raw.segmentId()));
                    commitsOfRows.computeIfAbsent(cell.row(), ignored -> new TreeSet<>());
                    runIdsOfRows.computeIfAbsent(cell.row(), ignored -> new TreeSet<>());
                }
            }
        }
        final Map<String, Object> body = new LinkedHashMap<>();
        body.put("schema", SchemaIds.TIME_SCORECARD);
        body.put("invented", invented);
        body.put("java", new ArrayList<Object>(javas));
        if (!runIds.isEmpty()) {
            body.put("runIds", new ArrayList<Object>(runIds));
        }
        if (!commits.isEmpty()) {
            body.put("commits", new ArrayList<Object>(commits));
        }
        if (!reviewed.isEmpty()) {
            if (commits.isEmpty()) {
                requireRunIds(reviewed, runIds);
            }
            body.put("reviewedDiffs", reviewed.stream().map(ReviewedDiff::toJson).<Object>map(json -> json).toList());
        }
        body.put("segments", segments);
        body.put("rows", rowDocuments(commitsOfRows, runIdsOfRows, !commits.isEmpty(), !runIds.isEmpty()));
        body.put("cells", cells.toJson());
        final Map<String, Object> document = new LinkedHashMap<>();
        document.put("runId", RunIds.of("time", body));
        document.putAll(body);
        return document;
    }

    /**
     * A merge of files that carry run ids and no commits names each reviewed pair by two of its own run ids, so that
     * the merged file does not name a commit again; a pair of anything else is refused, naming the pair.
     */
    private static void requireRunIds(List<ReviewedDiff> reviewed, Set<String> runIds) {
        for (final ReviewedDiff pair : reviewed) {
            if (!runIds.contains(pair.from()) || !runIds.contains(pair.to())) {
                throw new IllegalArgumentException("the reviewed pair " + pair.pair() + " of a merge that names runs "
                        + "must consist of two of its run ids " + runIds + ", not commits");
            }
        }
    }

    /**
     * Reads every file, checks that it is complete and belongs to a segment of the plan, and works out which cells of
     * the segment each file answers for: all of them for the complete run's file except the rows that a filtered file
     * of the same segment lists, and for a filtered file the cells of its header's rows except the rows that a later
     * filtered file lists too.
     */
    private static List<Raw> readAll(List<Path> rawFiles) throws IOException {
        final List<Raw> raws = new ArrayList<>();
        for (final Path file : rawFiles) {
            final TimeRawFile.Contents contents = TimeRawFile.read(file);
            if (contents.end() == null) {
                throw new IllegalStateException(file + " is not complete (no end line): resume it or run it again");
            }
            final Map<String, Object> header = contents.header();
            final String segmentId = String.valueOf(header.get("segment"));
            final boolean core = !"extended".equals(header.get(SchemaIds.OPERATION_GROUP_KEY));
            final int forks = ((Number) header.get("forks")).intValue();
            final TimeSegment whole = TimeSegments.byId(segmentId, core, forks);
            final RowFilter filter = filterOf(file, header);
            raws.add(new Raw(file, contents, segmentId, whole, filter, null, null, Set.of(), Map.of()));
        }
        final Map<String, Raw> answering = answeringCompleteFiles(raws);
        final Map<Path, Set<String>> lostToLater = lostToLaterFiles(raws);
        final Map<Path, Set<String>> lostToComplete = lostToCompleteFiles(raws, answering);
        lostToComplete.forEach((file, rows) -> lostToLater.computeIfAbsent(file, ignored -> new LinkedHashSet<>())
                .addAll(rows));
        final Map<String, Map<String, List<String>>> answers = filteredFiles(raws, lostToLater);
        final List<Raw> scoped = new ArrayList<>();
        for (final Raw raw : raws) {
            final Raw complete = answering.get(raw.segmentId());
            final Map<String, List<String>> claimedBy = new java.util.TreeMap<>(
                    answers.getOrDefault(raw.segmentId(), Map.of()));
            final TimeSegment scope;
            final TimeSegment ran;
            final Set<String> lost;
            if (raw.filter().active()) {
                ran = TimeSegments.byId(raw.segmentId(), raw.whole().core(), forksOf(raw), raw.filter());
                lost = lostToLater.getOrDefault(raw.file(), Set.of());
                scope = withoutRows(ran, lost);
                if (!lostToComplete.getOrDefault(raw.file(), Set.of()).isEmpty()) {
                    claimedBy.put(complete.file().getFileName().toString(), List.copyOf(rowsOf(complete)));
                }
            } else if (raw != complete) {
                lost = rowsOf(raw);
                scope = withoutRows(raw.whole(), rowsOf(raw.whole()));
                ran = raw.whole();
                claimedBy.clear();
                claimedBy.put(complete.file().getFileName().toString(), List.copyOf(lost));
            } else {
                lost = claimedRows(raws, raw, lostToComplete);
                scope = withoutRows(raw.whole(), lost);
                ran = scope;
            }
            scoped.add(new Raw(raw.file(), raw.contents(), raw.segmentId(), raw.whole(), raw.filter(), scope, ran,
                    lost, claimedBy));
        }
        // the merge must not depend on the order the files are given in: by segment, the complete run's file first
        scoped.sort(Comparator.comparing(Raw::segmentId).thenComparing(raw -> raw.filter().active())
                .thenComparing(raw -> raw.file().getFileName().toString()));
        return scoped;
    }

    /**
     * For each filtered file, the rows of its header that a later filtered file of the same segment lists too. Of the
     * files that list a row, the one with the latest header date answers; a shared latest date, or a date that is
     * missing or is not an ISO date in a file of the conflict, is refused, naming the row, the segment and the files.
     */
    private static Map<Path, Set<String>> lostToLaterFiles(List<Raw> raws) {
        final Map<String, Map<String, List<Raw>>> listing = new java.util.TreeMap<>();
        for (final Raw raw : raws) {
            if (raw.filter().active()) {
                final Map<String, List<Raw>> rows = listing.computeIfAbsent(raw.segmentId(),
                        ignored -> new java.util.TreeMap<>());
                raw.filter().rows().forEach(row -> rows.computeIfAbsent(row, ignored -> new ArrayList<>()).add(raw));
            }
        }
        final Map<Path, Set<String>> lost = new HashMap<>();
        listing.forEach((segmentId, rows) -> rows.forEach((row, files) -> {
            if (files.size() < 2) {
                return;
            }
            final List<Raw> byName = files.stream()
                    .sorted(Comparator.comparing(raw -> raw.file().getFileName().toString())).toList();
            final Map<Path, String> dates = new HashMap<>();
            byName.forEach(raw -> dates.put(raw.file(), headerDate(raw, row, segmentId)));
            final String latest = dates.values().stream().max(Comparator.naturalOrder()).orElseThrow();
            final List<Raw> sharing = byName.stream().filter(raw -> dates.get(raw.file()).equals(latest)).toList();
            if (sharing.size() > 1) {
                throw new IllegalStateException("the row " + row + " of the segment " + segmentId
                        + " is in two raw files measured on the same date " + latest + ": "
                        + sharing.get(0).file() + " and " + sharing.get(1).file() + commonCell(sharing, row)
                        + "; remove the ambiguity");
            }
            for (final Raw raw : byName) {
                if (!dates.get(raw.file()).equals(latest)) {
                    lost.computeIfAbsent(raw.file(), ignored -> new LinkedHashSet<>()).add(row);
                }
            }
        }));
        return lost;
    }

    /**
     * The rows of the cells a file holds.
     */
    private static Set<String> rowsOf(Raw raw) {
        final Set<String> rows = new LinkedHashSet<>();
        raw.contents().cells().forEach(cell -> rows.add(TimeCell.parse(cell.cell()).row()));
        return rows;
    }

    private static Set<String> rowsOf(TimeSegment segment) {
        final Set<String> rows = new LinkedHashSet<>();
        segment.cells().forEach(cell -> rows.add(cell.row()));
        return rows;
    }

    /**
     * The rows that filtered files of the segment answer for instead of the complete file: the rows of every filtered
     * file that is not earlier than the complete file.
     */
    private static Set<String> claimedRows(List<Raw> raws, Raw complete, Map<Path, Set<String>> lostToComplete) {
        final Set<String> rows = new LinkedHashSet<>();
        for (final Raw raw : raws) {
            if (raw.filter().active() && raw.segmentId().equals(complete.segmentId())
                    && lostToComplete.getOrDefault(raw.file(), Set.of()).isEmpty()) {
                rows.addAll(raw.filter().rows());
            }
        }
        return rows;
    }

    /**
     * For each filtered file that is earlier than the complete file of its segment (the header dates compare, as
     * text), the rows of the file that the complete file holds: the complete file answers for them. A filtered file
     * on the same date, or one whose date or the complete file's cannot be ordered, is not earlier, so that it
     * supersedes the complete file's rows as it always did.
     */
    private static Map<Path, Set<String>> lostToCompleteFiles(List<Raw> raws, Map<String, Raw> answering) {
        final Map<Path, Set<String>> lost = new HashMap<>();
        for (final Raw raw : raws) {
            final Raw complete = answering.get(raw.segmentId());
            if (raw.filter().active() && complete != null && earlier(raw, complete)) {
                final Set<String> held = rowsOf(complete);
                final Set<String> rows = new LinkedHashSet<>(raw.filter().rows());
                rows.retainAll(held);
                if (!rows.isEmpty()) {
                    lost.put(raw.file(), rows);
                }
            }
        }
        return lost;
    }

    private static boolean earlier(Raw raw, Raw complete) {
        final Object date = raw.contents().header().get("date");
        final Object completeDate = complete.contents().header().get("date");
        return date instanceof String text && isIsoDate(text) && completeDate instanceof String completeText
                && isIsoDate(completeText) && text.compareTo(completeText) < 0;
    }

    /**
     * The complete file that answers for each segment. A segment may have several complete files, each a run of the
     * whole segment: the one with the latest header date answers, a tie in the date is broken by the run id (text
     * order), and a tie in both is an error that names the two files. The other complete files are superseded whole.
     */
    private static Map<String, Raw> answeringCompleteFiles(List<Raw> raws) {
        final Map<String, List<Raw>> bySegment = new java.util.TreeMap<>();
        for (final Raw raw : raws) {
            if (!raw.filter().active()) {
                bySegment.computeIfAbsent(raw.segmentId(), ignored -> new ArrayList<>()).add(raw);
            }
        }
        final Map<String, Raw> answering = new HashMap<>();
        bySegment.forEach((segmentId, files) -> {
            if (files.size() == 1) {
                answering.put(segmentId, files.get(0));
                return;
            }
            final List<Raw> ordered = files.stream().sorted(Comparator.comparing(
                    (Raw raw) -> orderKey(raw, segmentId)).thenComparing(raw -> raw.file().getFileName().toString()))
                    .toList();
            final Raw latest = ordered.get(ordered.size() - 1);
            final Raw before = ordered.get(ordered.size() - 2);
            if (orderKey(latest, segmentId).equals(orderKey(before, segmentId))) {
                throw new IllegalStateException("two raw files for the segment " + segmentId + ": " + before.file()
                        + " and " + latest.file() + " have the same header date and run id, so neither answers");
            }
            answering.put(segmentId, latest);
        });
        return answering;
    }

    private static String orderKey(Raw raw, String segmentId) {
        final Object date = raw.contents().header().get("date");
        if (date instanceof String text && isIsoDate(text)) {
            return text + "|" + Objects.toString(raw.runId(), "");
        }
        throw new IllegalStateException(raw.file() + " has no header date of the form yyyy-MM-dd (" + date
                + "), so it cannot be ordered against the other complete raw files of the segment " + segmentId);
    }

    /**
     * The first cell of the row that two files both hold, as a hint, or nothing when there is none.
     */
    private static String commonCell(List<Raw> files, String row) {
        final Set<String> first = new HashSet<>();
        files.get(0).contents().cells().forEach(cell -> first.add(cell.cell()));
        return files.get(1).contents().cells().stream().map(TimeCellResult::cell)
                .filter(cell -> TimeCell.parse(cell).row().equals(row) && first.contains(cell)).findFirst()
                .map(cell -> " (for example the cell " + cell + ")").orElse("");
    }

    private static String headerDate(Raw raw, String row, String segmentId) {
        final Object date = raw.contents().header().get("date");
        if (date instanceof String text && isIsoDate(text)) {
            return text;
        }
        throw new IllegalStateException(raw.file() + " has no header date of the form yyyy-MM-dd (" + date
                + "), so it cannot be ordered against the other raw files that list the row " + row
                + " of the segment " + segmentId);
    }

    private static boolean isIsoDate(String text) {
        try {
            return LocalDate.parse(text).toString().equals(text);
        } catch (DateTimeParseException malformed) {
            return false;
        }
    }

    /**
     * The filtered files of a segment, by name, each with the rows of its header that it answers for (the ones a later
     * file does not take over), in name order.
     */
    private static Map<String, Map<String, List<String>>> filteredFiles(List<Raw> raws,
            Map<Path, Set<String>> lostToLater) {
        final Map<String, Map<String, List<String>>> segments = new HashMap<>();
        for (final Raw raw : raws) {
            if (raw.filter().active()) {
                final Set<String> lost = lostToLater.getOrDefault(raw.file(), Set.of());
                segments.computeIfAbsent(raw.segmentId(), ignored -> new java.util.TreeMap<>())
                        .put(raw.file().getFileName().toString(),
                                raw.filter().rows().stream().filter(row -> !lost.contains(row)).toList());
            }
        }
        return segments;
    }

    private static int forksOf(Raw raw) {
        return ((Number) raw.contents().header().get("forks")).intValue();
    }

    private static RowFilter filterOf(Path file, Map<String, Object> header) {
        final Object rows = header.get("rows");
        if (rows == null) {
            return RowFilter.NONE;
        }
        if (!(rows instanceof List<?> names) || names.isEmpty()) {
            throw new IllegalStateException(file + " has a rows header that is not a list of row names: " + rows);
        }
        return RowFilter.parse(names.stream().map(String::valueOf).collect(Collectors.joining(",")));
    }

    private static TimeSegment withoutRows(TimeSegment segment, Set<String> rows) {
        if (rows.isEmpty()) {
            return segment;
        }
        return new TimeSegment(segment.id(), segment.family(), segment.shape(), segment.group(), segment.threads(),
                segment.core(), segment.cells().stream().filter(cell -> !rows.contains(cell.row())).toList());
    }

    /**
     * The counts of the cells the file still answers for: the ones a filtered file supersedes are not counted.
     */
    private static Map<String, Long> counts(Raw raw) {
        final List<TimeCellResult> answered = raw.contents().cells().stream().filter(cell -> !raw.supersedes(cell))
                .toList();
        final Set<String> inFile = new HashSet<>();
        answered.forEach(cell -> inFile.add(cell.cell()));
        final Map<String, Long> counts = new LinkedHashMap<>();
        for (final TimeCellResult.Status status : TimeCellResult.Status.values()) {
            counts.put(status.id(), answered.stream().filter(cell -> cell.status() == status).count());
        }
        counts.put("not-run", raw.scope().cells().stream().filter(cell -> !inFile.contains(cell.id())).count());
        return counts;
    }

    private static Map<String, Object> segmentDocument(Map<String, Object> header, Map<String, Object> end,
            Map<String, Long> counts, RowFilter filter, Raw raw) {
        final Map<String, Object> segment = new LinkedHashMap<>();
        for (final String field : List.of("segment", SchemaIds.OPERATION_GROUP_KEY, "host", "date", "java", "cpus",
                "memoryBytes", "jvmArgs", RUN_ID, "commit", COMMIT_RECORDED, "commitCorrection", "forks", "warmup",
                "measurement", "tail", LOAD_BEFORE)) {
            // the run id, the commit and a corrected commit label (the value the runner recorded and the reason) are
            // copied when the header has them: a file of the public set has a run id and no commit, and the other way
            // round for an internal one
            if (header.containsKey(field) || !OPTIONAL_SEGMENT_FIELDS.contains(field)) {
                segment.put(field, header.get(field));
            }
        }
        // the seconds the runner waited for the host to settle: absent from the header of a file of an older runner
        if (header.containsKey(SETTLE_SECONDS)) {
            segment.put(SETTLE_SECONDS, header.get(SETTLE_SECONDS));
        }
        if (filter.active()) {
            segment.put("rows", filter.headerRows());
        }
        segment.put(LOAD_AFTER, end.get(LOAD_AFTER));
        segment.put(MAX_LOAD, end.get(MAX_LOAD));
        final int ownThreads = ownThreads(raw.ran().cells());
        segment.put(OWN_THREADS, (long) ownThreads);
        segment.put("assessed", assessed(header.get(LOAD_BEFORE), end.get(LOAD_AFTER), end.get(MAX_LOAD), ownThreads));
        segment.put("seconds", end.get("seconds"));
        segment.put("cells", new LinkedHashMap<String, Object>(counts));
        final List<TimeCellResult> superseded = raw.supersededCells();
        if (!superseded.isEmpty()) {
            segment.put("superseded", supersededDocument(superseded, raw));
        }
        return segment;
    }

    /**
     * What other files took over from this one: the number of cells, their rows and the files that answer instead.
     */
    private static Map<String, Object> supersededDocument(List<TimeCellResult> superseded, Raw raw) {
        final Set<String> rows = new HashSet<>();
        superseded.forEach(cell -> rows.add(TimeCell.parse(cell.cell()).row()));
        final Map<String, Object> document = new LinkedHashMap<>();
        document.put("cells", (long) superseded.size());
        document.put("rows", TimeRowSet.rows().stream().map(RowMetadata::key).filter(rows::contains)
                .<Object>map(key -> key).toList());
        final List<Object> by = new ArrayList<>();
        raw.claimedBy().forEach((name, claimedRows) -> {
            if (claimedRows.stream().anyMatch(rows::contains)) {
                by.add(name);
            }
        });
        document.put("by", by);
        return document;
    }

    /**
     * The threads of the segment's own benchmark that run at once: the largest number over the cells, which is the
     * cell's threads and, for a tail scenario, the untimed writers and the snapshotter that run beside the timed
     * thread. A list without a cell has none.
     */
    public static int ownThreads(List<TimeCell> cells) {
        int most = 0;
        for (final TimeCell cell : cells) {
            final TailScenario scenario = TailScenario.ofId(cell.operation());
            most = Math.max(most, cell.threads() + (scenario == null ? 0 : scenario.companionThreads()));
        }
        return most;
    }

    /**
     * True when the three load readings are known, the load before is at most {@link LoadRule#QUIET_LOAD_BEFORE},
     * and the load after and the highest load are at most the segment's own threads plus
     * {@link LoadRule#FOREIGN_LOAD_ALLOWANCE}.
     * The bounds are inclusive; an unknown reading (absent or not a number) is not assessed.
     */
    public static boolean assessed(Object loadBefore, Object loadAfter, Object maxLoad1, int ownThreads) {
        final double ceiling = ownThreads + LoadRule.FOREIGN_LOAD_ALLOWANCE;
        return known(loadBefore) && ((Number) loadBefore).doubleValue() <= LoadRule.QUIET_LOAD_BEFORE
                && known(loadAfter) && ((Number) loadAfter).doubleValue() <= ceiling
                && known(maxLoad1) && ((Number) maxLoad1).doubleValue() <= ceiling;
    }

    private static boolean known(Object load) {
        return load instanceof Number number && !Double.isNaN(number.doubleValue());
    }

    private static Map<String, Object> cellDocument(TimeCellResult result, String segmentId) {
        final Map<String, Object> cell = new LinkedHashMap<>();
        cell.put("status", result.status().id());
        cell.put("segment", segmentId);
        if (result.status() == TimeCellResult.Status.OK) {
            cell.put("score", result.score());
            if (Double.isFinite(result.error())) {
                cell.put("error", result.error());
            }
            cell.put("forkScores", new ArrayList<Object>(result.forkScores()));
            if (!result.detail().isEmpty()) {
                cell.put("detail", result.detail());
            }
        } else {
            cell.put("reason", result.reason());
        }
        return cell;
    }

    private static Map<String, Object> notRun(String segmentId) {
        final Map<String, Object> cell = new LinkedHashMap<>();
        cell.put("status", "not-run");
        cell.put("segment", segmentId);
        cell.put("reason", "the segment ended without a line for the cell");
        return cell;
    }

    /**
     * The cells under row, key kind, size class, operation and thread count, as a typed tree so no node is read back
     * from a {@code Map<String, Object>}: inner nodes have children, a leaf has the cell's document.
     */
    private static final class CellTree {

        private final Map<String, CellTree> children = new LinkedHashMap<>();
        private Map<String, Object> leaf;

        void place(TimeCell cell, Map<String, Object> document) {
            CellTree node = this;
            for (final String key : new String[] {cell.row(), cell.kind(), cell.sizeClass(), cell.operation(),
                Integer.toString(cell.threads())}) {
                node = node.children.computeIfAbsent(key, ignored -> new CellTree());
            }
            if (node.leaf != null) {
                throw new IllegalStateException("the cell " + cell.id() + " is in two raw files");
            }
            node.leaf = document;
        }

        Map<String, Object> toJson() {
            final Map<String, Object> json = new LinkedHashMap<>();
            children.forEach((key, child) -> json.put(key, child.leaf != null ? child.leaf : child.toJson()));
            return json;
        }
    }

    private static void addIfPresent(Set<String> values, String value) {
        if (value != null) {
            values.add(value);
        }
    }

    private static List<Object> rowDocuments(Map<String, Set<String>> commitsOfRows,
            Map<String, Set<String>> runIdsOfRows, boolean withCommits, boolean withRunIds) {
        final List<Object> rows = new ArrayList<>();
        for (final RowMetadata row : RowMetadataCatalog.all()) {
            if (commitsOfRows.containsKey(row.key())) {
                final Map<String, Object> document = new LinkedHashMap<>();
                document.put("key", row.key());
                document.put("implementation", row.implementation().label());
                document.put("name", row.name());
                document.put("family", row.family());
                document.put("threadSafe", row.threadSafe());
                document.put("kinds", row.kinds().stream().map(Enum::name).sorted().map(Object.class::cast).toList());
                if (withRunIds) {
                    document.put("runIds", new ArrayList<Object>(runIdsOfRows.get(row.key())));
                }
                if (withCommits) {
                    document.put("commits", new ArrayList<Object>(commitsOfRows.get(row.key())));
                }
                rows.add(document);
            }
        }
        return rows;
    }

    /**
     * The command {@code merge} of the {@code timescorecard} tool. Arguments: the raw directory, the output directory
     * and any number of {@code --reviewed-diff A..B=files}; writes {@code time-<hash>.json} into the output directory
     * and prints its name. It deletes nothing: moving the previous merged file away is the caller's step, which
     * follows the superseded-run rule.
     */
    public static void run(String[] args) throws IOException {
        final List<ReviewedDiff> reviewed = new ArrayList<>();
        for (int index = 2; index < args.length; index++) {
            if ("--reviewed-diff".equals(args[index]) && index + 1 < args.length) {
                reviewed.add(ReviewedDiff.parse(args[++index]));
            } else {
                throw new IllegalArgumentException("unexpected argument " + args[index]);
            }
        }
        final Path directory = Path.of(args[1]);
        final Map<String, Object> document = merge(rawFilesIn(Path.of(args[0])), reviewed);
        Files.createDirectories(directory);
        final Path file = directory.resolve(document.get("runId") + ".json");
        Files.writeString(file, MiniJson.write(document), StandardCharsets.UTF_8);
        System.out.println(file.getFileName());
    }
}
