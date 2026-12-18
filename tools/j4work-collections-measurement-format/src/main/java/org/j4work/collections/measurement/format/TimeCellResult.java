package org.j4work.collections.measurement.format;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What one cell of a segment produced, or why it produced nothing. A cell that did not measure is a record with a
 * status and a reason, never a missing line, so a page can say why a chart has a gap.
 *
 * @param cell       the {@link TimeCell#id()}
 * @param status     how the cell ended
 * @param score      the mean over the forks, nanoseconds per operation (NaN unless {@link Status#OK})
 * @param error      the 99.9 per cent half-interval JMH reports, nanoseconds (NaN unless {@link Status#OK})
 * @param forkScores the mean of each fork, the spread between JVMs that dominates at nanosecond scale
 * @param iterations the measurement iterations behind the score, over all forks
 * @param reason     what went wrong, empty when {@link Status#OK}
 * @param detail     what a cell measures beyond one number (the tail cells: percentiles per run), empty for JMH cells
 */
public record TimeCellResult(String cell, Status status, double score, double error, List<Double> forkScores,
        int iterations, String reason, Map<String, Object> detail) {

    /**
     * How a cell ended.
     */
    public enum Status {
        OK("ok"),
        FAILED("failed"),
        NOT_APPLICABLE("not-applicable"),
        OUT_OF_MEMORY("out-of-memory");

        private final String id;

        Status(String id) {
            this.id = id;
        }

        /**
         * The word in the file.
         */
        public String id() {
            return id;
        }

        static Status ofId(String id) {
            for (final Status status : values()) {
                if (status.id.equals(id)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("unknown cell status " + id);
        }
    }

    /**
     * A measured cell.
     */
    public static TimeCellResult measured(String cell, double score, double error, List<Double> forkScores,
            int iterations) {
        return new TimeCellResult(cell, Status.OK, score, error, List.copyOf(forkScores), iterations, "", Map.of());
    }

    /**
     * A measured cell that carries more than one number, such as the percentiles of every run of a tail cell.
     */
    public static TimeCellResult measured(String cell, double score, List<Double> runScores,
            Map<String, Object> detail) {
        return new TimeCellResult(cell, Status.OK, score, Double.NaN, List.copyOf(runScores), runScores.size(), "",
                detail);
    }

    /**
     * A cell that produced no number.
     */
    public static TimeCellResult unmeasured(String cell, Status status, String reason) {
        return new TimeCellResult(cell, status, Double.NaN, Double.NaN, List.of(), 0, reason, Map.of());
    }

    /**
     * The JSON object of the cell's line.
     */
    public Map<String, Object> toJson() {
        final Map<String, Object> json = new LinkedHashMap<>();
        json.put("cell", cell);
        json.put("status", status.id());
        if (status == Status.OK) {
            json.put("score", score);
            json.put("error", Double.isFinite(error) ? (Object) error : null);
            json.put("forkScores", forkScores);
            json.put("iterations", (long) iterations);
            if (!detail.isEmpty()) {
                json.put("detail", detail);
            }
        } else {
            json.put("reason", reason);
        }
        return json;
    }

    /**
     * The cell of a parsed line.
     */
    public static TimeCellResult fromJson(Map<?, ?> json) {
        final String cell = (String) json.get("cell");
        final Status status = Status.ofId((String) json.get("status"));
        if (status != Status.OK) {
            return unmeasured(cell, status, String.valueOf(json.get("reason")));
        }
        final List<Double> forks = new ArrayList<>();
        for (final Object score : (List<?>) json.get("forkScores")) {
            forks.add(((Number) score).doubleValue());
        }
        final Object error = json.get("error");
        final TimeCellResult plain = measured(cell, ((Number) json.get("score")).doubleValue(),
                error == null ? Double.NaN : ((Number) error).doubleValue(), forks,
                ((Number) json.get("iterations")).intValue());
        if (!(json.get("detail") instanceof Map<?, ?> detail)) {
            return plain;
        }
        final Map<String, Object> copy = new LinkedHashMap<>();
        detail.forEach((key, value) -> copy.put(String.valueOf(key), value));
        return new TimeCellResult(cell, Status.OK, plain.score(), plain.error(), plain.forkScores(),
                plain.iterations(), "", copy);
    }
}
