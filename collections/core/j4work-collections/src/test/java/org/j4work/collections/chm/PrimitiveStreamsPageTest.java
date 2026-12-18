package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.j4work.collections.chm.primitive.PrimitiveCollectors;
import org.j4work.collections.chm.primitive.map.IntDoubleConcurrentHashMap;
import org.j4work.collections.primitive.map.ConcurrentIntIntMap;
import org.j4work.collections.primitive.set.ConcurrentIntSet;
import org.j4work.collections.primitive.stream.IntCollector;
import org.junit.jupiter.api.Test;

/**
 * Gate: the example of the page {@code docs/using/primitive-streams.md} runs and gives what the page's text implies.
 *
 * <p>The statements below are the ones of the example on the page. The test requires every one of them to occur on the
 * page, line by line, and then executes them, so the example cannot drift from the code it shows.
 */
class PrimitiveStreamsPageTest {

    private static final String PAGE = "docs/using/primitive-streams.md";

    private static final double TOTAL_OF_THE_PRICES = 20.75;

    private static final int HIGHEST_KEY = 3;

    private static final long KEY_SUM = 6L;

    private static final List<String> EXAMPLE_LINES = List.of(
            "IntDoubleConcurrentHashMap prices = new IntDoubleConcurrentHashMap();",
            "prices.put(1, 9.5);",
            "prices.put(2, 7.25);",
            "prices.put(3, 4.0);",
            "double total = prices.valueStream().sum();",
            "int highestKey = prices.keyStream().max().getAsInt();",
            "IntCollector<long[]> sum = IntCollector.of(",
            "() -> new long[1],",
            "(box, key) -> { box[0] += key; },",
            "(left, right) -> { left[0] += right[0]; });",
            "long keySum = prices.keyStream().parallel().collect(sum)[0];",
            "Stream<String> labels = prices.stream((key, price) -> key + \"=\" + price);",
            "List<String> sortedLabels = labels.sorted().toList();",
            "List<String> words = List.of(\"apple\", \"fig\", \"kiwi\", \"plum\");",
            "ConcurrentIntSet lengths = words.stream().collect(PrimitiveCollectors.toIntSet(String::length));",
            "ConcurrentIntIntMap squares = prices.keyStream().collect(",
            "PrimitiveCollectors.toIntIntMap(key -> key * key));",
            "ConcurrentIntIntMap wordsOfLength = words.stream().collect(",
            "PrimitiveCollectors.toIntIntMap(String::length, word -> 1, Integer::sum));");

    private static final String CONCURRENT_STATEMENT =
            "A parallel enhanced stream collected with a concurrent collector makes one container with the supplier,";

    @Test
    void thePageStatesThatAParallelStreamFillsOneContainerForAConcurrentCollector() throws IOException {
        final String root = System.getProperty("j4work.repo.root");
        assertFalse(root == null || root.isBlank(), "the system property j4work.repo.root is not set");
        final List<String> pageLines = Files.readAllLines(Path.of(root).resolve(PAGE));

        assertTrue(pageLines.stream().anyMatch(line -> line.contains(CONCURRENT_STATEMENT)),
                "the page lacks the statement: " + CONCURRENT_STATEMENT);
        assertTrue(pageLines.stream().anyMatch(line -> line.contains("`IntCollector.ofConcurrent`")),
                "the page does not name IntCollector.ofConcurrent");
    }

    @Test
    void everyStatementOfTheExampleIsOnThePage() throws IOException {
        final String root = System.getProperty("j4work.repo.root");
        assertFalse(root == null || root.isBlank(),
                "the system property j4work.repo.root is not set; the surefire configuration of the root pom sets it");
        final List<String> pageLines = Files.readAllLines(Path.of(root).resolve(PAGE)).stream()
                .map(String::strip).toList();

        for (final String line : EXAMPLE_LINES) {
            assertTrue(pageLines.contains(line), "the page lacks the example line: " + line);
        }
    }

    @Test
    void theExampleGivesTheTotalTheHighestKeyAndTheKeySum() {
        final IntDoubleConcurrentHashMap prices = new IntDoubleConcurrentHashMap();
        prices.put(1, 9.5);
        prices.put(2, 7.25);
        prices.put(3, 4.0);
        final double total = prices.valueStream().sum();
        final int highestKey = prices.keyStream().max().getAsInt();
        final IntCollector<long[]> sum = IntCollector.of(
                () -> new long[1],
                (box, key) -> { box[0] += key; },
                (left, right) -> { left[0] += right[0]; });
        final long keySum = prices.keyStream().parallel().collect(sum)[0];

        assertEquals(TOTAL_OF_THE_PRICES, total, 0.0);
        assertEquals(HIGHEST_KEY, highestKey);
        assertEquals(KEY_SUM, keySum);
    }

    @Test
    void theKeyValueStreamExampleGivesTheLabelsOfTheMappings() {
        final IntDoubleConcurrentHashMap prices = new IntDoubleConcurrentHashMap();
        prices.put(1, 9.5);
        prices.put(2, 7.25);
        prices.put(3, 4.0);
        final Stream<String> labels = prices.stream((key, price) -> key + "=" + price);
        final List<String> sortedLabels = labels.sorted().toList();

        assertEquals(List.of("1=9.5", "2=7.25", "3=4.0"), sortedLabels);
    }

    @Test
    void theCollectorExamplesGiveTheSetAndTheMaps() {
        final IntDoubleConcurrentHashMap prices = new IntDoubleConcurrentHashMap();
        prices.put(1, 9.5);
        prices.put(2, 7.25);
        prices.put(3, 4.0);
        final List<String> words = List.of("apple", "fig", "kiwi", "plum");
        final ConcurrentIntSet lengths = words.stream().collect(PrimitiveCollectors.toIntSet(String::length));
        final ConcurrentIntIntMap squares = prices.keyStream().collect(
                PrimitiveCollectors.toIntIntMap(key -> key * key));
        final ConcurrentIntIntMap wordsOfLength = words.stream().collect(
                PrimitiveCollectors.toIntIntMap(String::length, word -> 1, Integer::sum));

        assertEquals(3, lengths.size());
        assertTrue(lengths.contains(3) && lengths.contains(4) && lengths.contains(5));
        assertEquals(1, squares.getOrDefault(1, -1));
        assertEquals(4, squares.getOrDefault(2, -1));
        assertEquals(9, squares.getOrDefault(3, -1));
        assertEquals(2, wordsOfLength.getOrDefault(4, -1));
        assertEquals(1, wordsOfLength.getOrDefault(5, -1));
        assertEquals(1, wordsOfLength.getOrDefault(3, -1));
    }
}
