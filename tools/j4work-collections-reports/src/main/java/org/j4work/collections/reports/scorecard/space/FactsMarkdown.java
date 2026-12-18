package org.j4work.collections.reports.scorecard.space;

import org.j4work.collections.measurement.format.BaselineFact;
import org.j4work.collections.measurement.format.BaselineFacts;
import org.j4work.collections.measurement.format.IterationOrder;
import org.j4work.collections.reports.MarkdownProse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Renders docs/measurements/scorecard/scorecard-facts.md from {@link BaselineFacts}. The tested columns are the same
 * expectations that {@code FactsTest} proves against the real classes, so the page cannot disagree with the test; the
 * cited columns are the class documentation sentences in {@code JavadocQuotes}. No performance figure appears on the
 * page. Usage: {@code SpaceScorecardTool facts-page <page.md>}.
 */
public final class FactsMarkdown {

    private static final String DASH = "-";

    private final StringBuilder out = new StringBuilder();

    private FactsMarkdown() {
    }

    /**
     * The command {@code facts-page} of the {@code spacescorecard} tool.
     */
    public static void run(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("usage: SpaceScorecardTool facts-page <page.md>");
        }
        Files.writeString(Path.of(args[0]), render(), StandardCharsets.UTF_8);
    }

    public static String render() {
        final FactsMarkdown renderer = new FactsMarkdown();
        renderer.page();
        return MarkdownProse.wrapPage(renderer.out.toString(), MarkdownProse.PAGE_WIDTH);
    }

    private void line(String text) {
        out.append(text).append('\n');
    }

    private void page() {
        introduction();
        orderingAndNulls();
        structureAndShrink();
        citedGuarantees();
        orderCost();
        footer();
    }

    private void introduction() {
        line("# Spec facts for the JDK baseline rows");
        line("");
        line("Rendered from the table of facts that `FactsTest` checks against the real classes of JDK 21 on every "
                + "build, with the cited facts quoted from the class documentation.");
        line("");
        line("Up: [scorecard](README.md).");
        line("");
        line("The semantic facts about each JDK collection that the [dimensions](dimensions.md) ask for, with the "
                + "source of every one. A **tested** fact is an expectation that `FactsTest` checks against the real "
                + "class; this page is rendered from the same table, so it cannot disagree with the test (a build "
                + "test also fails if the committed page differs from what the generator renders). A **cited** fact "
                + "is a sentence of the class documentation, copied with the markup removed and nothing else "
                + "changed. There are no performance numbers on this page; bytes are in the "
                + "space scorecard pages for [maps](space/maps/README.md), [sets](space/sets/README.md) and "
                + "[lists](space/lists/README.md).");
        line("");
        line("Rows are the baseline maps, sets and lists of the scorecard without their sizing variants. `BitSet` "
                + "is not a collection of objects (no iterator over elements, no null elements, no "
                + "`ConcurrentModificationException`); its only cited fact is the thread-safety sentence: \"A BitSet "
                + "is not safe for multithreaded use without external synchronization.\"");
        line("");
        line("| Dimension | How it is established | Test method |");
        line("|-----------|-----------------------|-------------|");
        line("| D1, D2 iteration order and its stability | tested | `FactsTest.iterationOrder` |");
        line("| C6 null keys, values and elements | tested | `FactsTest.nullPolicy` |");
        line("| C3 iteration under modification | tested (one modification by the iterating thread) | "
                + "`FactsTest.iterationUnderModification` |");
        line("| C4 `size()` under one concurrent writer | tested, best effort | `FactsTest.sizeUnderOneWriter` |");
        line("| A9 minimum capacity | tested (table slots with one entry) | `FactsTest.minimumCapacity` |");
        line("| A10 shrink policy | tested (fill with 1,000 entries, `clear()`) | `FactsTest.shrinkOnClear` |");
        line("| G1 interfaces, D3 range operations | tested (`instanceof`) | `FactsTest.interfaces` |");
        line("| G4 serialisable, G5 cloneable | tested (`instanceof`) | `FactsTest.serialisableAndCloneable` |");
        line("| D4 cost of order | tested (instance sizes) | `FactsTest.linkedEntryCostsTwoMoreReferences` |");
        line("| C1 thread safety; C2, C5, C7, C10 guarantees | cited | the quotations below |");
        line("");
    }

    private void orderingAndNulls() {
        line("## Order, iteration and nulls (tested)");
        line("");
        line("**Order stable after growth** is yes where the test shows the relative order of the old elements "
                + "unchanged after growing the container by 4,000 more elements and after removing and re-adding "
                + "one; \"no\" where the test shows it changed; \"not tested\" for `IdentityHashMap`, whose hash "
                + "order depends on object identity and differs between runs. For insertion order, a removed and "
                + "re-added element moves to the end; for sorted order it keeps its place.");
        line("");
        line("| Row | Iteration order (D1) | Order stable after growth (D2) | Iteration under modification (C3) | "
                + "Null keys or elements (C6) | Null values (C6) |");
        line("|-----|----------------------|--------------------------------|-----------------------------------|"
                + "----------------------------|-------------------|");
        for (final BaselineFact fact : BaselineFacts.all()) {
            line("| " + fact.rowName() + " | " + fact.order().label() + " | " + stability(fact) + " | "
                    + fact.semantics().label() + " | " + yesNo(fact.nullKey()) + " | " + nullValues(fact) + " |");
        }
        line("");
    }

    private static String stability(BaselineFact fact) {
        if (fact.order() != IterationOrder.HASH) {
            return "yes";
        }
        return fact.orderChangesOnResize() ? "no" : "not tested";
    }

    private static String nullValues(BaselineFact fact) {
        if (isMap(fact)) {
            return yesNo(fact.nullValue());
        }
        return DASH;
    }

    private static boolean isMap(BaselineFact fact) {
        return fact.interfaces().stream().anyMatch(type -> type.getSimpleName().endsWith("Map"));
    }

    private static String yesNo(boolean value) {
        return value ? "yes" : "no";
    }

    private void structureAndShrink() {
        line("## Interfaces, capacity and shrinking (tested)");
        line("");
        line("**Slots with one entry** is the allocated table or array length once the first entry is in (A9); - "
                + "means the structure has no slot table (a tree, linked nodes or a bit mask). **Size under a "
                + "concurrent writer** is checked for the concurrent rows only: every `size()` seen while one thread "
                + "adds is between 0 and the final count, and the final `size()` is exact.");
        line("");
        line("| Row | Implements (G1, D3) | Does not implement | Serialisable (G4) | Cloneable (G5) | "
                + "Slots with one entry (A9) | On `clear()` after 1,000 entries (A10) | Size under a concurrent "
                + "writer (C4) |");
        line("|-----|---------------------|--------------------|-------------------|----------------|"
                + "---------------------------|----------------------------------------|"
                + "-------------------------------------|");
        for (final BaselineFact fact : BaselineFacts.all()) {
            line("| " + fact.rowName() + " | " + names(fact.interfaces()) + " | " + names(fact.notInterfaces())
                    + " | " + yesNo(fact.serializable()) + " | " + yesNo(fact.cloneable()) + " | "
                    + (fact.slotsAtOne() < 0 ? DASH : String.valueOf(fact.slotsAtOne())) + " | "
                    + fact.shrink().label() + " | "
                    + (fact.concurrentSizeChecked() ? "within 0 to N while writing, exact afterwards" : DASH) + " |");
        }
        line("");
    }

    private static String names(List<Class<?>> types) {
        if (types.isEmpty()) {
            return DASH;
        }
        return types.stream().map(type -> "`" + type.getSimpleName() + "`").collect(Collectors.joining(", "));
    }

    private void citedGuarantees() {
        line("## Thread safety and concurrency guarantees (cited)");
        line("");
        line("Sentences of the JDK 21 class documentation, markup removed. **Thread safety (C1)** is the class's own "
                + "statement. **Guarantee** is the sentence for visibility (C5), compound-operation or bulk-operation "
                + "atomicity (C2, C10), snapshot or size behaviour (C4) for the classes that make one; - means the "
                + "class documentation makes none beyond the first.");
        line("");
        line("| Row | Thread safety (C1) | Guarantee (C2, C4, C5, C10) |");
        line("|-----|--------------------|-----------------------------|");
        for (final BaselineFact fact : BaselineFacts.all()) {
            line("| " + fact.rowName() + " | \"" + fact.threadSafety() + "\" | "
                    + (DASH.equals(fact.concurrencyGuarantee()) ? DASH : "\"" + fact.concurrencyGuarantee() + "\"")
                    + " |");
        }
        line("");
    }

    private void orderCost() {
        line("## The cost of order (D4, tested)");
        line("");
        line("`LinkedHashMap.Entry` is a `HashMap.Node` plus two references (`before` and `after`): the test requires "
                + "its instance size to be exactly two compressed references larger (8 bytes) under the default "
                + "header model. The same node is used by `LinkedHashSet`. The bytes per entry are in the "
                + "space scorecard pages for [maps](space/maps/README.md) and [sets](space/sets/README.md) (the "
                + "LinkedHashMap rows against the HashMap rows).");
        line("");
    }

    private void footer() {
        line("## What this means for the code");
        line("");
        line("- A new baseline row needs a `BaselineFact` entry in the same commit; the test that every row has facts "
                + "fails otherwise.");
        line("- A j4work structure that claims a different answer to one of these rows (for example fail-fast "
                + "iteration, or null elements) states it in its class documentation and gets its own row here.");
    }
}
