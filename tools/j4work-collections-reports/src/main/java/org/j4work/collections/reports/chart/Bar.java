package org.j4work.collections.reports.chart;

import java.util.Optional;
import java.util.OptionalDouble;
import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.Unit;


/**
 * One bar of a chart.
 *
 * @param label          the row label: the class, with the constructor-argument suffix where the row has one
 * @param implementation decides the bar colour
 * @param value          the measured value, in the chart's {@link Unit}
 * @param valueText      the text of the value label where the unit's own form would say something else, as the
 *                       {@code < 0.01×} of a ratio that is too small to write as a number; the bar is drawn at
 *                       {@code value}
 * @param tick           where a short dark vertical mark crosses the bar, in the chart's {@link Unit}, such as the
 *                       same structure under compact object headers; empty for a bar without a mark
 */
public record Bar(String label, Implementation implementation, double value, Optional<String> valueText,
        OptionalDouble tick) {

    /**
     * A bar whose value label is the value in the form of the chart's unit.
     */
    public Bar(String label, Implementation implementation, double value) {
        this(label, implementation, value, Optional.empty(), OptionalDouble.empty());
    }

    /**
     * A bar with its own text for the value label and no mark.
     */
    public Bar(String label, Implementation implementation, double value, Optional<String> valueText) {
        this(label, implementation, value, valueText, OptionalDouble.empty());
    }

    /**
     * The same bar with a mark at the value.
     */
    public Bar withTick(double at) {
        return new Bar(label, implementation, value, valueText, OptionalDouble.of(at));
    }

    /**
     * The text of the value label: the text the bar carries, else the value in the form of {@code unit}.
     */
    public String valueLabel(Unit unit) {
        return valueText.orElseGet(() -> unit.format(value));
    }
}
