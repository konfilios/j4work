package org.j4work.collections.measurement.format;

import java.util.Set;

/**
 * The recorded pages of the public tree, by page stem: the twenty-one results pages of the experiments. A page that was
 * recorded keeps the digits its verdicts were drawn on, so a generator that renders such a page or its charts uses
 * {@link PageForm#RECORDED}. A page that is not on this list is written in {@link PageForm#CURRENT}. Pages of other
 * places name their own form when they are rendered.
 */
public final class RecordedPages {

    private static final Set<String> STEMS = Set.of(
            "results-2026-11-06-chm",
            "results-2026-11-07-chm-loop-shapes",
            "results-2026-11-07-set-loop-shapes",
            "results-2026-11-07-set",
            "results-2026-11-23-generic-write-allocation",
            "results-2026-12-05-stored-instance",
            "results-2026-12-06-stored-instance-removal",
            "results-2026-12-08-interface-call",
            "results-2026-12-10-primitive-stream",
            "results-2026-12-10-primitive-stream-cost",
            "results-2026-12-11-primitive-collect",
            "results-2026-12-11-primitive-stream-vs-jdk",
            "results-2026-12-05-eclipse-adapters",
            "results-2026-12-08-fastutil-adapters",
            "results-2026-11-open-classes-maps",
            "results-2026-11-open-classes-sets",
            "results-2026-11-primitive-maps",
            "results-2026-11-primitive-sets",
            "results-2026-11-table-policy",
            "results-2026-12-30-skiplist-view-walk",
            "results-2027-01-01-fastutil-sorted-adapters");

    private RecordedPages() {
    }

    /**
     * Whether the page with this file name stem ({@code results-2026-11-table-policy}) was recorded.
     */
    public static boolean isRecorded(String pageStem) {
        return STEMS.contains(pageStem);
    }

    /**
     * The form of the page with this file name stem: the recorded form for a page of the list, the current form for
     * any other.
     */
    public static PageForm formOf(String pageStem) {
        return isRecorded(pageStem) ? PageForm.RECORDED : PageForm.CURRENT;
    }

    /**
     * The stems of the list, in no order.
     */
    public static Set<String> stems() {
        return STEMS;
    }
}
