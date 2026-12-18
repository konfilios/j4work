package org.j4work.collections.reports.chart;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.j4work.collections.measurement.format.Implementation;

/**
 * The colouring of the charts of the documentation: one fixed colour per implementation, no bold, and a legend that
 * names every implementation present.
 */
final class ImplementationPalette implements BarPalette {

    @Override
    public String colour(Implementation implementation) {
        return implementation.colour();
    }

    @Override
    public boolean bold(Implementation implementation) {
        return false;
    }

    @Override
    public List<LegendEntry> legend(Set<Implementation> present) {
        final List<LegendEntry> entries = new ArrayList<>();
        for (final Implementation implementation : present) {
            entries.add(new LegendEntry(implementation.label(), implementation.colour()));
        }
        return entries;
    }
}
