package org.j4work.collections.reports.scorecard.time;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * The ledger of runs: a tab-separated file with a header line {@code run-id, date, commit, suite, what, public} and
 * one row per run. It maps the commit that a raw file records to the id of the run, so that a file of the public set
 * can name its run without naming the commit. The last column says whether the run belongs to the public set
 * ({@code yes}) or only to the internal pages ({@code no}); anything else is an error.
 */
public final class RunLedger {

    private static final int COLUMNS = 6;
    private static final int RUN_ID_COLUMN = 0;
    private static final int COMMIT_COLUMN = 2;
    private static final int PUBLIC_COLUMN = 5;

    private final Path file;
    private final List<String[]> rows;

    private RunLedger(Path file, List<String[]> rows) {
        this.file = file;
        this.rows = rows;
    }

    /**
     * Reads the ledger; the header line is skipped, and a row with fewer than six columns is an error.
     */
    public static RunLedger read(Path file) throws IOException {
        final List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        final List<String[]> rows = new ArrayList<>();
        for (int number = 1; number < lines.size(); number++) {
            if (lines.get(number).isBlank()) {
                continue;
            }
            final String[] columns = lines.get(number).split("\t", -1);
            if (columns.length < COLUMNS) {
                throw new IllegalStateException(file + " line " + (number + 1) + " has " + columns.length
                        + " columns, not " + COLUMNS + ": " + lines.get(number));
            }
            if (!"yes".equals(columns[PUBLIC_COLUMN]) && !"no".equals(columns[PUBLIC_COLUMN])) {
                throw new IllegalStateException(file + " line " + (number + 1) + " has the public value '"
                        + columns[PUBLIC_COLUMN] + "', which is neither yes nor no");
            }
            rows.add(columns);
        }
        return new RunLedger(file, rows);
    }

    /**
     * The run id of the one row that has this commit; no row, or more than one, is an error naming the file and the
     * commit.
     */
    public String runIdOf(String commit) {
        final List<String> matches = rows.stream().filter(row -> row[COMMIT_COLUMN].equals(commit))
                .map(row -> row[RUN_ID_COLUMN]).toList();
        if (matches.size() != 1) {
            throw new IllegalStateException(file + " has " + matches.size() + " rows for the commit " + commit
                    + ", not exactly one");
        }
        return matches.get(0);
    }

    /**
     * Whether the ledger has a row for this run id.
     */
    public boolean hasRun(String runId) {
        return rows.stream().anyMatch(row -> row[RUN_ID_COLUMN].equals(runId));
    }

    /**
     * Whether the run belongs to the public set. A run id that is in no row is an error naming the file and the id.
     */
    public boolean isPublic(String runId) {
        final List<String[]> matches = rows.stream().filter(row -> row[RUN_ID_COLUMN].equals(runId)).toList();
        if (matches.size() != 1) {
            throw new IllegalStateException(file + " has " + matches.size() + " rows for the run " + runId
                    + ", not exactly one");
        }
        return "yes".equals(matches.get(0)[PUBLIC_COLUMN]);
    }
}
