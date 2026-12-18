package org.j4work.collections.reports.scorecard.time;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A pair of commits whose difference in the code that decides a time was read by a person and accepted, so the rows
 * measured at the two commits are merged into one run. It is recorded in the merged file and printed on the README of
 * the pages, so a reader sees that rows were measured at different commits and that the difference was reviewed.
 *
 * @param from  the commit of the first raw file
 * @param to    the commit of the other
 * @param files the files that differ between them, among the paths the guard of bin/scorecard-time.sh compares
 */
public record ReviewedDiff(String from, String to, List<String> files) {

    private static final String PAIR_SEPARATOR = "..";

    /**
     * The pair as written on the command line: {@code A..B=file1,file2}.
     */
    public static ReviewedDiff parse(String argument) {
        final int equals = argument.indexOf('=');
        final String pair = equals < 0 ? argument : argument.substring(0, equals);
        final int dots = pair.indexOf(PAIR_SEPARATOR);
        if (dots < 0) {
            throw new IllegalArgumentException("a reviewed diff is A..B[=file,file], but was " + argument);
        }
        final String list = equals < 0 ? "" : argument.substring(equals + 1);
        return new ReviewedDiff(pair.substring(0, dots), pair.substring(dots + PAIR_SEPARATOR.length()),
                list.isEmpty() ? List.of() : List.of(list.split(",")));
    }

    /**
     * The pair, {@code A..B}.
     */
    public String pair() {
        return from + PAIR_SEPARATOR + to;
    }

    /**
     * The document of the merged file.
     */
    public Map<String, Object> toJson() {
        final Map<String, Object> json = new LinkedHashMap<>();
        json.put("from", from);
        json.put("to", to);
        json.put("files", new ArrayList<Object>(files));
        return json;
    }
}
