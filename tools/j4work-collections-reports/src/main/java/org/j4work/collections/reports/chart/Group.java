package org.j4work.collections.reports.chart;

import java.util.List;

/**
 * A labelled run of bars in a grouped chart (one operation, with one bar per arm). The bars keep the order given.
 *
 * @param label the group heading
 * @param bars  the bars of the group, in the order they are drawn
 */
public record Group(String label, List<Bar> bars) {
}
