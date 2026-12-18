package org.j4work.collections.reports.scorecard.space;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.j4work.collections.measurement.format.NumberForms;

/**
 * The notes that a page prints for a row whose compact figure needs a word: a class that the JDK of the compact
 * measurement lays out differently also without compact headers, and a cell that JOL could not cross-check on that
 * JDK. The sentences come from the lists of the run file; a row that is on neither list has none.
 */
class SpaceJdkNotes {

    private static final String COMPACT = "COMPACT";
    private static final String SEPARATOR = "; ";

    private final SpaceRun run;
    private final List<String> filledOrder;
    private final List<String> clearedOrder;

    /**
     * Notes for a run; the two lists give the order of the size classes, and of the origins of a clear, from the
     * smallest.
     */
    SpaceJdkNotes(SpaceRun run, List<String> filledOrder, List<String> clearedOrder) {
        this.run = run;
        this.filledOrder = filledOrder;
        this.clearedOrder = clearedOrder;
    }

    /**
     * The sentences of the row for the shape, about its filled cells or, if {@code cleared}, about its cells after a
     * clear; empty if the row is on neither list.
     */
    List<String> sentences(SpaceRow row, String shapeId, boolean cleared) {
        final String rowKey = row.implementation() + " " + row.name();
        final List<String> sentences = new ArrayList<>();
        final String differing = differing(rowKey, shapeId, cleared);
        if (!differing.isEmpty()) {
            sentences.add("`" + rowKey + "`: " + differing);
        }
        final String unchecked = notCrossChecked(rowKey, shapeId, cleared);
        if (!unchecked.isEmpty()) {
            sentences.add("`" + rowKey + "`: " + unchecked);
        }
        return sentences;
    }

    private List<String> order(boolean cleared) {
        return cleared ? clearedOrder : filledOrder;
    }

    private int position(String origin, boolean cleared) {
        final int index = order(cleared).indexOf(origin);
        return index < 0 ? Integer.MAX_VALUE : index;
    }

    private static String origin(String sizeClass, String clearedFrom, boolean cleared) {
        return cleared ? clearedFrom : sizeClass;
    }

    private static String where(String origin, boolean cleared) {
        return cleared ? "cleared from " + origin : origin;
    }

    private String differing(String rowKey, String shapeId, boolean cleared) {
        final List<SpaceCompactJdkDifference> found = run.differsOnCompactJdk().stream()
                .filter(entry -> entry.row().equals(rowKey) && entry.shape().equals(shapeId)
                        && entry.clearedFrom().isEmpty() == !cleared)
                .sorted(Comparator.comparingInt(entry -> position(origin(entry.sizeClass(), entry.clearedFrom(),
                        cleared), cleared)))
                .toList();
        if (found.isEmpty()) {
            return "";
        }
        final SpaceCompactJdkDifference smallest = found.get(0);
        final SpaceCompactJdkDifference largest = found.get(found.size() - 1);
        final String sentence = "On JDK 25 this class is laid out differently also without compact headers: ";
        if (sameStructureDifference(found)) {
            return sentence + "its structure is " + sizeOfDifference(smallest) + " there " + everywhere(cleared)
                    + " (" + figures(smallest) + " " + at(origin(smallest.sizeClass(), smallest.clearedFrom(),
                    cleared), cleared) + ").";
        }
        final StringBuilder text = new StringBuilder(sentence + "a structure of ").append(figures(smallest))
                .append(" (").append(where(origin(smallest.sizeClass(), smallest.clearedFrom(), cleared), cleared))
                .append(")");
        if (largest != smallest) {
            text.append(", and of ").append(figures(largest)).append(" (")
                    .append(where(origin(largest.sizeClass(), largest.clearedFrom(), cleared), cleared)).append(")");
        }
        return text.append(".").toString();
    }

    private static String at(String origin, boolean cleared) {
        return cleared ? "after a clear from " + origin : "at " + origin;
    }

    private static String everywhere(boolean cleared) {
        return cleared ? "from every size class" : "at every size";
    }

    private static long structureDifference(SpaceCompactJdkDifference difference) {
        return difference.baseline().structureBytes() - difference.compactJdkStandard().structureBytes();
    }

    private static boolean sameStructureDifference(List<SpaceCompactJdkDifference> found) {
        final long first = structureDifference(found.get(0));
        return first != 0 && found.stream().allMatch(entry -> structureDifference(entry) == first);
    }

    private static String sizeOfDifference(SpaceCompactJdkDifference difference) {
        final long bytes = structureDifference(difference);
        return NumberForms.wholeBytes(Math.abs(bytes)) + (bytes > 0 ? " smaller" : " larger");
    }

    /**
     * The two structure sizes of a cell as the page prints them, in whole bytes where the multiples would print the
     * same figure twice.
     */
    static String figures(SpaceCompactJdkDifference difference) {
        return figures(difference.compactJdkStandard().structureBytes(), difference.baseline().structureBytes());
    }

    /**
     * The figures of one structure on JDK 25 and on JDK 21; never two equal strings for two different sizes.
     */
    static String figures(long standardBytes, long baselineBytes) {
        final String standard = NumberForms.structureBytes(standardBytes);
        final String baseline = NumberForms.structureBytes(baselineBytes);
        if (standard.equals(baseline) && standardBytes != baselineBytes) {
            return NumberForms.wholeBytes(standardBytes) + " against " + NumberForms.wholeBytes(baselineBytes)
                    + " on JDK 21";
        }
        return standard + " against " + baseline + " on JDK 21";
    }

    private String notCrossChecked(String rowKey, String shapeId, boolean cleared) {
        final List<SpaceNotCrossChecked> found = run.headerModel(COMPACT).notCrossChecked().stream()
                .filter(entry -> entry.row().equals(rowKey) && entry.shape().equals(shapeId)
                        && entry.clearedFrom().isEmpty() == !cleared)
                .sorted(Comparator.comparingInt(entry -> position(origin(entry.sizeClass(), entry.clearedFrom(),
                        cleared), cleared)))
                .toList();
        if (found.isEmpty()) {
            return "";
        }
        final Set<String> reasons = new LinkedHashSet<>();
        found.forEach(entry -> reasons.add(entry.reason()));
        final String first = where(origin(found.get(0).sizeClass(), found.get(0).clearedFrom(), cleared), cleared);
        final SpaceNotCrossChecked last = found.get(found.size() - 1);
        final String range = found.size() == 1 ? first
                : first + " to " + where(origin(last.sizeClass(), last.clearedFrom(), cleared), cleared);
        return "The compact figure of this row at " + range + " has no second measurement by JOL on JDK 25, because "
                + "JOL could not lay out the object graph (" + String.join(SEPARATOR, reasons) + ").";
    }
}
