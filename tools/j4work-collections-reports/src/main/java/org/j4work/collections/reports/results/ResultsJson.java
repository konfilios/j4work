package org.j4work.collections.reports.results;

import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.SchemaIds;
import org.j4work.collections.measurement.format.LegacyNames;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads and writes the transcription of a results page, {@code data/experiments/<page-stem>.json}: an object
 * with the page file name and one object per table (title, kind, arms, columns, rows). The pages stay the reference
 * until a future run commits its raw data; {@code ResultsPageTest} proves the transcription equals the page.
 */
public final class ResultsJson {

    private ResultsJson() {
    }

    /**
     * The tables of the transcription.
     */
    public static List<ResultTable> read(String json) {
        final Map<?, ?> document = (Map<?, ?>) MiniJson.parse(LegacyNames.map(json));
        final List<ResultTable> tables = new ArrayList<>();
        for (final Object entry : (List<?>) document.get("tables")) {
            final Map<?, ?> table = (Map<?, ?>) entry;
            tables.add(new ResultTable(((Long) table.get("index")).intValue(), (String) table.get("title"),
                    (String) table.get("kind"), (String) table.get("arms"), strings(table.get("columns")),
                    rows(table.get("rows")), text(table.get("chart")), text(table.get("implementation"))));
        }
        return tables;
    }

    /**
     * The transcription as JSON text.
     */
    public static String write(String page, List<ResultTable> tables) {
        final Map<String, Object> document = new LinkedHashMap<>();
        document.put("schema", SchemaIds.RESULTS_TRANSCRIPTION);
        document.put("page", page);
        final List<Object> list = new ArrayList<>();
        for (final ResultTable table : tables) {
            final Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("index", (long) table.index());
            entry.put("title", table.title());
            entry.put("kind", table.kind());
            entry.put("arms", table.arms());
            entry.put("columns", table.columns());
            entry.put("rows", table.rows());
            if (!table.chart().isEmpty()) {
                entry.put("chart", table.chart());
                entry.put("implementation", table.implementation());
            }
            list.add(entry);
        }
        document.put("tables", list);
        return MiniJson.write(document);
    }

    /**
     * An optional string member: empty when the transcription does not have it.
     */
    private static String text(Object value) {
        return value == null ? "" : (String) value;
    }

    private static List<String> strings(Object value) {
        final List<String> result = new ArrayList<>();
        for (final Object element : (List<?>) value) {
            result.add((String) element);
        }
        return result;
    }

    private static List<List<String>> rows(Object value) {
        final List<List<String>> result = new ArrayList<>();
        for (final Object row : (List<?>) value) {
            result.add(strings(row));
        }
        return result;
    }
}
