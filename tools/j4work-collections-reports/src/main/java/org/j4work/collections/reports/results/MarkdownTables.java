package org.j4work.collections.reports.results;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Finds the pipe tables of a Markdown page, table cell by table cell, with the line each one starts on.
 */
public final class MarkdownTables {

    private static final Pattern RULE = Pattern.compile("^\\|[-:| ]+\\|$");

    private MarkdownTables() {
    }

    /**
     * One table of a page.
     *
     * @param line    the zero-based line of the header table row
     * @param columns the header table cells
     * @param rows    the body table rows
     */
    public record PageTable(int line, List<String> columns, List<List<String>> rows) {
    }

    /**
     * The tables of the page, in order.
     */
    public static List<PageTable> parse(List<String> lines) {
        final List<PageTable> tables = new ArrayList<>();
        int index = 0;
        while (index < lines.size()) {
            final String line = lines.get(index);
            if (line.startsWith("|") && index + 1 < lines.size() && RULE.matcher(lines.get(index + 1)).matches()) {
                int next = index + 2;
                final List<List<String>> rows = new ArrayList<>();
                while (next < lines.size() && lines.get(next).startsWith("|")) {
                    rows.add(cells(lines.get(next)));
                    next++;
                }
                tables.add(new PageTable(index, cells(line), rows));
                index = next;
            } else {
                index++;
            }
        }
        return tables;
    }

    private static List<String> cells(String line) {
        final String inner = line.strip().substring(1, line.strip().length() - 1);
        final List<String> cells = new ArrayList<>();
        for (final String cell : inner.split("\\|", -1)) {
            cells.add(cell.strip());
        }
        return cells;
    }
}
