package org.j4work.collections.reports.scorecard.time;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.j4work.collections.measurement.format.Unit;

/**
 * The sentence at the head of every page of the time scorecard that says what the numbers are: measured with JMH and a
 * tail recorder, on a host of the kind the segments record (processors, memory, JDK), between the first and the last
 * date of the segments, in the run of the given id, read with the given space run. Everything in it is read from the
 * run document; nothing is typed here but the words.
 */
final class TimeProvenance {

    private static final String SEGMENT_SUFFIX = ".json";

    private TimeProvenance() {
    }

    /**
     * The sentence for a run.
     *
     * @param time the merged time document
     * @param spaceFile the file name of the space run the pages are read with, with or without {@code .json}
     * @return one sentence that ends with a full stop
     */
    static String sentence(TimeView time, String spaceFile) {
        final String spaceRun = spaceFile.endsWith(SEGMENT_SUFFIX)
                ? spaceFile.substring(0, spaceFile.length() - SEGMENT_SUFFIX.length()) : spaceFile;
        final String reading = "run `" + time.runId() + "`, read with the space run `" + spaceRun + "`.";
        if (time.invented()) {
            return "INVENTED TEST DATA, NOT A MEASUREMENT: " + reading;
        }
        return "Measured with JMH and a tail recorder on a quiet host (" + hostKinds(time.segments()) + ") "
                + dates(time.segments()) + ", " + reading;
    }

    private static String hostKinds(List<Map<?, ?>> segments) {
        final Set<String> kinds = new LinkedHashSet<>();
        for (final Map<?, ?> segment : segments) {
            final long processors = ((Number) segment.get("cpus")).longValue();
            final double memory = ((Number) segment.get("memoryBytes")).doubleValue();
            kinds.add(processors + (processors == 1 ? " processor, " : " processors, ")
                    + Unit.BYTES.format(memory) + " of memory, JDK " + segment.get("java"));
        }
        return String.join("; ", kinds);
    }

    private static String dates(List<Map<?, ?>> segments) {
        final TreeSet<String> dates = new TreeSet<>();
        for (final Map<?, ?> segment : segments) {
            dates.add(String.valueOf(segment.get("date")));
        }
        return dates.first().equals(dates.last()) ? "on " + dates.first()
                : "from " + dates.first() + " to " + dates.last();
    }
}
