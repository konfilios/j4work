package org.j4work.collections.benchmarks.cli.paired;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.j4work.collections.benchmarks.cli.paired.suite.PairedSuite;
import org.junit.jupiter.api.Test;

/**
 * The tool finds the suites as services, routes a name to its suite with the arguments after it, refuses the rest.
 */
class PairedToolTest {

    private static final class Spy implements PairedSuite {

        private final String name;
        private final List<String> calls;
        private final List<String[]> arguments;

        Spy(String name, List<String> calls, List<String[]> arguments) {
            this.name = name;
            this.calls = calls;
            this.arguments = arguments;
        }

        @Override
        public String name() {
            return name;
        }

        @Override
        public void run(String[] args) {
            calls.add(name);
            arguments.add(args);
        }
    }

    private static Map<String, PairedSuite> spies(List<String> calls, List<String[]> arguments) {
        final Map<String, PairedSuite> spies = new TreeMap<>();
        for (final String name : PairedTool.suites().keySet()) {
            spies.put(name, new Spy(name, calls, arguments));
        }
        return spies;
    }

    @Test
    void thePublicModuleHoldsExactlyTheSeventeenSuitesSortedByName() {
        assertEquals(List.of("bulk", "chm", "eclipse-adapter", "fastutil-adapter", "fastutil-sorted-adapter",
                "interface-call", "intmap", "parity-chm", "parity-intmap", "primitive-collect", "primitive-map",
                "primitive-set", "primitive-stream", "primitive-stream-vs-jdk", "set", "skiplist-view-walk",
                "stored-instance"),
                List.copyOf(PairedTool.suites().keySet()));
    }

    @Test
    void everySuiteReceivesTheArgumentsAfterItsNameOnly() throws Exception {
        final List<String> calls = new ArrayList<>();
        final List<String[]> arguments = new ArrayList<>();
        final Map<String, PairedSuite> spies = spies(calls, arguments);
        for (final String name : spies.keySet()) {
            PairedTool.dispatch(spies, new String[] {name, "3", name, "1,4"});
        }
        assertEquals(List.copyOf(spies.keySet()), calls);
        for (final String[] received : arguments) {
            assertEquals(3, received.length);
            assertEquals("3", received[0]);
            assertEquals("1,4", received[2]);
            assertTrue(spies.containsKey(received[1]), "an argument equal to a suite name is passed as it is");
        }
    }

    @Test
    void noSuiteAnUnknownOneAndOneInTheWrongCaseAreRefusedListingTheKnownNames() {
        final List<String> calls = new ArrayList<>();
        final Map<String, PairedSuite> spies = spies(calls, new ArrayList<>());
        for (final String[] args : new String[][] {{}, {"nothing"}, {"CHM", "3"}}) {
            final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                    () -> PairedTool.dispatch(spies, args));
            assertTrue(refused.getMessage().startsWith("usage: PairedTool <bulk|chm|eclipse-adapter|fastutil-adapter|"
                    + "fastutil-sorted-adapter|interface-call|intmap|parity-chm|parity-intmap|primitive-collect|"
                    + "primitive-map|"
                    + "primitive-set|primitive-stream|primitive-stream-vs-jdk|set|skiplist-view-walk|stored-instance>"),
                    refused.getMessage());
        }
        assertTrue(calls.isEmpty());
    }

    @Test
    void theRealToolRefusesAnUnknownSuite() {
        assertThrows(IllegalArgumentException.class, () -> PairedTool.main(new String[] {"nothing"}));
    }

    @Test
    void everySuiteIsAServiceUnderItsOwnName() {
        assertEquals(17, PairedTool.suites().size());
        for (final Map.Entry<String, PairedSuite> suite : PairedTool.suites().entrySet()) {
            assertEquals(suite.getKey(), suite.getValue().name());
        }
    }
}
