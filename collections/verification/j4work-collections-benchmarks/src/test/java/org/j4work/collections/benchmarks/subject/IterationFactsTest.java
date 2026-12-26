package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.RepositoryRoot;
import org.j4work.collections.measurement.format.IterationFact;
import org.j4work.collections.measurement.format.IterationSemantics;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import org.j4work.collections.measurement.format.IterationFacts;
import org.j4work.collections.measurement.format.TimeRowSet;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ConcurrentModificationException;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class IterationFactsTest {

    /**
     * The rows whose documentation says nothing about iteration that could be quoted: the fastutil and Eclipse
     * Collections maps and sets, the primitive-valued maps of both libraries among them like their object-valued
     * siblings, and JCTools' set. Every j4work row, the Viewless map and the primitive-valued maps of j4work among
     * them, has the fact of the Traverser class documentation.
     */
    private static final Set<String> NO_QUOTABLE_FACT = Set.of("fastutil Object2ObjectOpenHashMap",
            "fastutil Int2ObjectOpenHashMap", "fastutil Long2ObjectOpenHashMap", "fastutil ObjectOpenHashSet",
            "fastutil IntOpenHashSet", "fastutil LongOpenHashSet", "Eclipse UnifiedMap", "Eclipse IntObjectHashMap",
            "Eclipse LongObjectHashMap", "Eclipse UnifiedSet", "Eclipse IntHashSet", "Eclipse LongHashSet",
            "JCTools NonBlockingHashSet", "fastutil Int2IntOpenHashMap", "fastutil Int2LongOpenHashMap",
            "fastutil Int2DoubleOpenHashMap", "fastutil Long2IntOpenHashMap", "fastutil Long2LongOpenHashMap",
            "fastutil Long2DoubleOpenHashMap", "Eclipse IntIntHashMap", "Eclipse IntLongHashMap",
            "Eclipse IntDoubleHashMap", "Eclipse LongIntHashMap", "Eclipse LongLongHashMap",
            "Eclipse LongDoubleHashMap");

    private static final String PRIMITIVE_API_PACKAGE = "org.j4work.collections.primitive.";

    /**
     * The rows whose iteration is in key order, sorted: the JDK's sorted rows and the ten primitive skip lists.
     */
    private static final List<String> SORTED_ROWS = List.of("JDK ConcurrentSkipListMap", "JDK ConcurrentSkipListSet",
            "JDK TreeMap", "JDK TreeSet", "j4work IntConcurrentSkipListSet", "j4work IntDoubleConcurrentSkipListMap",
            "j4work IntIntConcurrentSkipListMap", "j4work IntLongConcurrentSkipListMap",
            "j4work IntObjectConcurrentSkipListMap", "j4work LongConcurrentSkipListSet",
            "j4work LongDoubleConcurrentSkipListMap", "j4work LongIntConcurrentSkipListMap",
            "j4work LongLongConcurrentSkipListMap", "j4work LongObjectConcurrentSkipListMap");

    /**
     * The text of a source file with the comment stars, the Javadoc markup and the line breaks removed.
     */
    private static String documentationOf(Path source) throws IOException {
        return Files.readString(source).replaceAll("(?m)^\\s*\\*\\s?", " ")
                .replaceAll("\\{@code ([^}]*)}", "$1").replaceAll("</?b>|<li>|</li>", "").replaceAll("\\s+", " ");
    }

    @Test
    void everyRowOfTheTimeRowSetHasAFactExceptTheRowsWhoseDocumentationSaysNothingAndThatListIsPinned() {
        final Set<String> without = TimeRowSet.rows().stream().filter(row -> IterationFacts.of(row).isEmpty())
                .map(RowMetadata::key).collect(Collectors.toSet());

        assertEquals(NO_QUOTABLE_FACT, without);
        assertEquals(TimeRowSet.rows().size() - NO_QUOTABLE_FACT.size(), IterationFacts.all().size());
    }

    @Test
    void theJdkFactsAreTheOnesFactsTestProves() {
        assertEquals(IterationSemantics.FAIL_FAST,
                IterationFacts.of(RowMetadataCatalog.byKey("JDK HashMap")).orElseThrow().semantics());
        assertEquals(IterationSemantics.WEAKLY_CONSISTENT,
                IterationFacts.of(RowMetadataCatalog.byKey("JDK ConcurrentHashMap")).orElseThrow().semantics());
        assertEquals(IterationSemantics.WEAKLY_CONSISTENT,
                IterationFacts.of(RowMetadataCatalog.byKey("JDK ConcurrentSkipListMap")).orElseThrow()
                        .semantics());
        assertEquals(IterationSemantics.FAIL_FAST,
                IterationFacts.of(RowMetadataCatalog.byKey("JDK TreeSet")).orElseThrow().semantics());
    }

    @Test
    void everyLibraryFactCarriesItsQuotationAndItsSource() {
        for (final IterationFact fact : IterationFacts.all()) {
            if (!fact.rowKey().startsWith("JDK ")) {
                assertTrue(fact.quote().length() > 60, fact.rowKey());
                assertFalse(fact.source().isEmpty(), fact.rowKey());
            }
        }
    }

    @Test
    void theJ4workQuotationIsInTheClassDocumentationItIsTakenFrom() throws IOException {
        final Path source = RepositoryRoot.resolve("collections", "core", "j4work-collections", "src", "main", "java",
                "org", "j4work", "collections",
                "chm", "internal", "table", "Traverser.java");
        final String text = documentationOf(source);
        final String quote =
                IterationFacts.of(RowMetadataCatalog.byKey("j4work ObjectObjectConcurrentHashMap")).orElseThrow()
                .quote();

        assertTrue(text.contains(quote), "the quotation is not in " + source);
    }

    @Test
    void anIteratorOfAWeaklyConsistentRowSurvivesTheModificationOfItsContainer() {
        for (final Row row : TimeRowSetRows.rows()) {
            final IterationFact fact = IterationFacts.of(row.metadata()).orElse(null);
            if (fact == null || fact.semantics() != IterationSemantics.WEAKLY_CONSISTENT) {
                continue;
            }
            for (final MapShape shape : TimeRowSetRows.shapes(row)) {
                checkSurvives(row, shape);
            }
        }
    }

    private static void checkSurvives(Row row, MapShape shape) {
        final TimeInputData inputData = TimeInputData.of(row, shape.keyKind(), 64, shape.valueKind());
        final TimedContainer container = TimedContainers.build(row, inputData.present());
        final Object native1 = row.builder().apply(inputData.present());
        if (native1 instanceof Map<?, ?> map) {
            final Iterator<?> iterator = map.keySet().iterator();
            iterator.next();
            container.putAndRemove(inputData.absent(), 3);
            assertDoesNotThrow(() -> {
                map.remove(map.keySet().iterator().next());
                while (iterator.hasNext()) {
                    iterator.next();
                }
            }, row.key());
        }
    }

    @Test
    void aTrieMapIteratorIsASnapshotAndDoesNotShowWhatHappensAfterItsCreation() {
        final Row row = RowCatalog.byKey("Scala TrieMap");
        final TimeInputData inputData = TimeInputData.of(row, KeyKind.OBJECT, 64);
        final TimedContainer container = TimedContainers.build(row, inputData.present());
        final Object snapshot = container.snapshot();

        for (int slot = 0; slot < 32; slot++) {
            container.remove(inputData.present(), slot);
        }
        container.putExisting(inputData.absent(), 0);

        assertEquals(64, container.iterateSnapshot(snapshot));
        assertEquals(33, container.iterateKeys() - 0, "the live container shows the changes");
    }

    @Test
    void aFailFastJdkIteratorThrowsWhereTheFactSaysItDoes() {
        final Row row = RowCatalog.byKey("JDK TreeSet");
        final TimeInputData inputData = TimeInputData.of(row, KeyKind.OBJECT, 8);
        final TreeSet<Object> set = new TreeSet<>();
        for (int slot = 0; slot < 8; slot++) {
            set.add(inputData.present().key(slot));
        }
        final Iterator<Object> iterator = set.iterator();
        iterator.next();
        set.add(inputData.absent().key(0));

        assertThrows(ConcurrentModificationException.class, iterator::next);
        assertEquals(IterationSemantics.FAIL_FAST, IterationFacts.of(row.metadata()).orElseThrow().semantics());
    }

    @Test
    void sortedIsAFactOfEveryRowOfTheTimeRowSetAndAgreesWithTheInterfacesOfTheContainer() {
        for (final Row row : TimeRowSetRows.rows()) {
            final KeyKind kind = row.metadata().kinds().iterator().next();
            final Object container = row.builder().apply(TimeInputData.of(row, kind, 4).present());
            final boolean byInterface = container instanceof SortedMap || container instanceof SortedSet
                    || container instanceof ConcurrentSkipListMap || implementsASortedPrimitiveInterface(container);

            assertEquals(byInterface, IterationFacts.sorted(row.metadata()), row.key());
        }
        assertEquals(SORTED_ROWS, TimeRowSet.rows().stream().filter(IterationFacts::sorted).map(RowMetadata::key)
                .sorted().toList());
    }

    /**
     * Whether the container implements one of the library's sorted primitive interfaces ({@code SortedIntSet},
     * {@code ConcurrentSortedIntIntMap} and their siblings), directly or through a superinterface or a superclass.
     */
    private static boolean implementsASortedPrimitiveInterface(Object container) {
        final Deque<Class<?>> pending = new ArrayDeque<>();
        pending.add(container.getClass());
        while (!pending.isEmpty()) {
            final Class<?> type = pending.remove();
            if (type.getPackageName().startsWith(PRIMITIVE_API_PACKAGE) && type.getSimpleName().contains("Sorted")) {
                return true;
            }
            if (type.getSuperclass() != null) {
                pending.add(type.getSuperclass());
            }
            pending.addAll(List.of(type.getInterfaces()));
        }
        return false;
    }
}
