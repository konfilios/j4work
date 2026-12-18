package org.j4work.collections.benchmarks.cli.timescorecard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * The tool routes a subcommand to its command with the arguments after the subcommand word, and refuses the rest.
 */
class TimeScorecardToolTest {

    private static final class Spy {

        final List<String> calls = new ArrayList<>();
        final List<String[]> arguments = new ArrayList<>();

        Map<String, TimeScorecardTool.Command> commands() {
            final Map<String, TimeScorecardTool.Command> commands = new LinkedHashMap<>();
            for (final String name : TimeScorecardTool.commands().keySet()) {
                commands.put(name, args -> {
                    calls.add(name);
                    arguments.add(args);
                });
            }
            return commands;
        }
    }

    @Test
    void theTableHoldsExactlyTheSubcommandsOfTheTool() {
        assertEquals(List.of("segment"),
                List.copyOf(TimeScorecardTool.commands().keySet()));
    }

    @Test
    void everySubcommandReceivesTheArgumentsAfterItsNameOnly() throws Exception {
        final Spy spy = new Spy();
        for (final String name : TimeScorecardTool.commands().keySet()) {
            TimeScorecardTool.dispatch(spy.commands(), new String[] {name, "a", name, "c"});
        }
        assertEquals(List.copyOf(TimeScorecardTool.commands().keySet()), spy.calls);
        for (final String[] received : spy.arguments) {
            assertEquals(3, received.length);
            assertEquals("a", received[0]);
            assertEquals("c", received[2]);
            assertTrue(TimeScorecardTool.commands().containsKey(received[1]),
                    "an argument equal to a subcommand name is passed as it is");
        }
    }

    @Test
    void noSubcommandAnUnknownOneAndOneInTheWrongCaseAreRefusedListingTheValidNames() {
        final Spy spy = new Spy();
        for (final String[] args : new String[][] {{}, {"nothing"}, {"SEGMENT", "x"}}) {
            final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                    () -> TimeScorecardTool.dispatch(spy.commands(), args));
            assertTrue(refused.getMessage().startsWith("usage: TimeScorecardTool <segment>"),
                    refused.getMessage());
        }
        assertTrue(spy.calls.isEmpty());
    }

    @Test
    void theRealTableReachesTheSegmentRunnerWhichRefusesAMissingSegment() {
        assertEquals("--segment ID is required; --list shows the segments",
                assertThrows(IllegalArgumentException.class,
                        () -> TimeScorecardTool.main(new String[] {"segment", "2", "1"})).getMessage());
    }
}
