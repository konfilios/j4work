package org.j4work.collections.measurement.format;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * The iteration facts of the rows of the time row set. A JDK row takes its fact from {@link BaselineFacts}, which
 * {@code FactsTest} proves against the real class. A library row has a fact only where its own class documentation says
 * it, quoted here word for word with the markup removed; a row whose documentation says nothing about its iterators
 * (fastutil, Eclipse Collections, JCTools' {@code NonBlockingHashSet}) has no fact and shows a gap on the radar chart,
 * not a guess. {@code IterationFactsTest} also exercises what can be exercised: an iterator that is modified under, and
 * the snapshot of the {@code TrieMap}.
 */
public final class IterationFacts {

    private static final String J4WORK_QUOTE = "weakly consistent: it reflects the table at some point at or after "
            + "its creation, never throws ConcurrentModificationException, and never returns a node twice.";
    private static final String J4WORK_SOURCE = "j4work Traverser class documentation, \"Iteration consistency\"";
    private static final String JCTOOLS_QUOTE = "Similarly, Iterators and Enumerations return elements reflecting the "
            + "state of the hash table at some point at or since the creation of the iterator/enumeration. They do "
            + "not throw ConcurrentModificationException.";
    private static final String JCTOOLS_MAP_SOURCE = "JCTools NonBlockingHashMap class documentation";
    private static final String JCTOOLS_LONG_SOURCE = "JCTools NonBlockingHashMapLong class documentation";
    private static final String TRIE_MAP_QUOTE = "It supports O(1), atomic, lock-free snapshots which are used to "
            + "implement linearizable lock-free size, iterator and clear operations.";
    private static final String TRIE_MAP_SOURCE = "Scala library TrieMap class documentation (Scaladoc)";
    private static final String SKIP_LIST_QUOTE = "Ordering, iteration consistency: ascending; iterators and "
            + "traversals are weakly consistent.";
    private static final String SKIP_LIST_SOURCE = "j4work skip list class documentation, \"Trade-offs\"";
    private static final String SKIP_LIST_NAME_PART = "ConcurrentSkipList";
    private static final Set<String> SORTED = Set.of("JDK TreeMap", "JDK TreeSet", "JDK ConcurrentSkipListMap",
            "JDK ConcurrentSkipListSet");

    private IterationFacts() {
    }

    /**
     * The fact of every row of the time row set that has one, in the order of the set.
     */
    public static List<IterationFact> all() {
        final List<IterationFact> facts = new ArrayList<>();
        for (final RowMetadata row : TimeRowSet.rows()) {
            of(row).ifPresent(facts::add);
        }
        return facts;
    }

    /**
     * The fact of the row, or empty when its documentation says nothing and the radar shows a gap.
     */
    public static Optional<IterationFact> of(RowMetadata row) {
        for (final RowMetadataProvider provider : RowMetadataProviders.all()) {
            final Optional<IterationFact> own = provider.iterationFact(row);
            if (own.isPresent()) {
                return own;
            }
        }
        final boolean sorted = sorted(row);
        return switch (row.implementation()) {
            case JDK -> BaselineFacts.all().stream().filter(fact -> fact.rowName().equals(row.name())).findFirst()
                    .map(fact -> new IterationFact(row.key(), fact.semantics(), sorted, "-", "FactsTest"));
            case J4WORK -> Optional.of(j4work(row));
            case SCALA -> Optional.of(new IterationFact(row.key(), IterationSemantics.SNAPSHOT, false,
                    TRIE_MAP_QUOTE, TRIE_MAP_SOURCE));
            case JCTOOLS -> jctools(row);
            default -> Optional.empty();
        };
    }

    /**
     * The live iterators of the table maps are weakly consistent, by the documentation of the class; those of the
     * skip lists are ascending and weakly consistent, by the trade-offs of their class documentation.
     */
    private static IterationFact j4work(RowMetadata row) {
        if (isSkipList(row)) {
            return new IterationFact(row.key(), IterationSemantics.WEAKLY_CONSISTENT, true, SKIP_LIST_QUOTE,
                    SKIP_LIST_SOURCE);
        }
        return new IterationFact(row.key(), IterationSemantics.WEAKLY_CONSISTENT, false, J4WORK_QUOTE,
                J4WORK_SOURCE);
    }

    private static Optional<IterationFact> jctools(RowMetadata row) {
        if (row.name().equals("NonBlockingHashMap")) {
            return Optional.of(new IterationFact(row.key(), IterationSemantics.WEAKLY_CONSISTENT, false,
                    JCTOOLS_QUOTE, JCTOOLS_MAP_SOURCE));
        }
        if (row.name().equals("NonBlockingHashMapLong")) {
            return Optional.of(new IterationFact(row.key(), IterationSemantics.WEAKLY_CONSISTENT, false,
                    JCTOOLS_QUOTE, JCTOOLS_LONG_SOURCE));
        }
        return Optional.empty();
    }

    /**
     * Whether iteration of the row is in key order; a fact for every row of the time row set, tested against its
     * interfaces.
     */
    public static boolean sorted(RowMetadata row) {
        return SORTED.contains(row.key()) || isSkipList(row);
    }

    private static boolean isSkipList(RowMetadata row) {
        return row.implementation() == Implementation.J4WORK && row.name().contains(SKIP_LIST_NAME_PART);
    }
}
