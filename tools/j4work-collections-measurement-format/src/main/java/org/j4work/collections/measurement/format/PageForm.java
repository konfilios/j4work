package org.j4work.collections.measurement.format;

/**
 * The form a results page is written in: the digits it was recorded with, or the current forms of
 * {@link NumberForms}. Whoever renders a page says which form it has; the pages of the public experiment reports are
 * looked up in {@link RecordedPages}, any other caller names the form of its own pages.
 */
public enum PageForm {

    /**
     * The page keeps the digits its verdicts were drawn on: a ratio and the lowest and highest round beside it with
     * three decimals, a time, a score and a byte average with three significant digits.
     */
    RECORDED,

    /**
     * The page is written in the current forms of {@link NumberForms}.
     */
    CURRENT;

    /**
     * Whether this is the recorded form.
     */
    public boolean isRecorded() {
        return this == RECORDED;
    }

    /**
     * The unit in the form of the page: the recorded form of the unit for a recorded page, the unit itself otherwise.
     */
    public Unit unitOf(Unit unit) {
        return isRecorded() ? unit.recorded() : unit;
    }
}
