package org.j4work.collections.reports.results;

import java.util.List;

/**
 * One table of a benchmark results page, transcribed cell by cell as the page prints it.
 *
 * @param index   the position of the table on its page, from 0
 * @param title   the heading the table sits under
 * @param kind    what the table measures: {@code ratio}, {@code ns}, {@code bytes}, {@code rounds}, {@code summary},
 *                {@code arm-ns}, {@code allocation}, {@code allocation-arms} (one ranked chart per thread count, bars
 *                by operation and arm), {@code comparison} (a ratio chart of the one column named by {@code chart}),
 *                or {@code text} for a table of no measurement (not charted)
 * @param arms    the ratio of arms the table's columns refer to when a column header does not name it, for example
 *                {@code j4work / pretask}; empty when the headers say it
 * @param columns the header table cells
 * @param rows    the body table rows, every table cell exactly as printed (bold marks, backticks and ranges
 *                included)
 * @param chart   for the kind {@code comparison} only: the header of the one numeric column that is charted, empty
 *                for every other kind
 * @param implementation for the kind {@code comparison} only: the implementation whose colour the bars take, named
 *                as an arm is ({@code j4work}), empty for every other kind
 */
public record ResultTable(int index, String title, String kind, String arms, List<String> columns,
        List<List<String>> rows, String chart, String implementation) {

    /**
     * A table of any kind but {@code comparison}: it names no charted column and no implementation.
     */
    public ResultTable(int index, String title, String kind, String arms, List<String> columns,
            List<List<String>> rows) {
        this(index, title, kind, arms, columns, rows, "", "");
    }
}
