package org.j4work.collections.reports.chart;

import java.util.List;
import java.util.Set;
import org.j4work.collections.measurement.format.Implementation;

/**
 * Shows one implementation in its own strong colour with its labels in bold, and every other implementation in one
 * neutral grey with normal labels. The legend has two entries: the highlighted implementation and the grey one, named
 * by {@code othersLabel}.
 *
 * @param highlighted the implementation that stands out
 * @param othersLabel the legend text of the grey entry, such as "other concurrent maps"
 */
record HighlightPalette(Implementation highlighted, String othersLabel) implements BarPalette {

    /**
     * The colour of every bar that is not highlighted.
     */
    static final String OTHERS_COLOUR = "#9ca3af";

    @Override
    public String colour(Implementation implementation) {
        return implementation == highlighted ? highlighted.colour() : OTHERS_COLOUR;
    }

    @Override
    public boolean bold(Implementation implementation) {
        return implementation == highlighted;
    }

    @Override
    public List<LegendEntry> legend(Set<Implementation> present) {
        return List.of(new LegendEntry(highlighted.label(), highlighted.colour()),
                new LegendEntry(othersLabel, OTHERS_COLOUR));
    }
}
