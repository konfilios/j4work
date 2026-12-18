package org.j4work.collections.reports.cli.spacescorecard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * The tool routes a subcommand to its command with the arguments after the subcommand word, and refuses the rest.
 */
class SpaceScorecardToolTest {

    private static final class Spy {

        final List<String> calls = new ArrayList<>();
        final List<String[]> arguments = new ArrayList<>();

        Map<String, SpaceScorecardTool.Command> commands() {
            final Map<String, SpaceScorecardTool.Command> commands = new LinkedHashMap<>();
            for (final String name : SpaceScorecardTool.commands().keySet()) {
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
        assertEquals(List.of("pages",
                "narrowing-audit-page",
                "hidden-decisions-page",
                "facts-page"),
                List.copyOf(SpaceScorecardTool.commands().keySet()));
    }

    @Test
    void everySubcommandReceivesTheArgumentsAfterItsNameOnly() throws IOException {
        final Spy spy = new Spy();
        for (final String name : SpaceScorecardTool.commands().keySet()) {
            SpaceScorecardTool.dispatch(spy.commands(), new String[] {name, "a", name, "c"});
        }
        assertEquals(List.copyOf(SpaceScorecardTool.commands().keySet()), spy.calls);
        for (final String[] received : spy.arguments) {
            assertEquals(3, received.length);
            assertEquals("a", received[0]);
            assertEquals("c", received[2]);
            assertTrue(SpaceScorecardTool.commands().containsKey(received[1]),
                    "an argument equal to a subcommand name is passed as it is");
        }
    }

    @Test
    void noSubcommandAnUnknownOneAndOneInTheWrongCaseAreRefusedListingTheValidNames() {
        final Spy spy = new Spy();
        for (final String[] args : new String[][] {{}, {"nothing"}, {"PAGES", "x"}}) {
            final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                    () -> SpaceScorecardTool.dispatch(spy.commands(), args));
            assertTrue(refused.getMessage().startsWith("usage: SpaceScorecardTool "
                    + "<pages|narrowing-audit-page|hidden-decisions-page|facts-page>"),
                    refused.getMessage());
        }
        assertTrue(spy.calls.isEmpty());
    }

    @Test
    void theRealTableReachesTheServiceOfEachSubcommand() {
        assertEquals("usage: SpaceScorecardTool pages <run.json> <docs/measurements/scorecard directory> "
                + "<data-file-name>",
                assertThrows(IllegalArgumentException.class,
                        () -> SpaceScorecardTool.main(new String[] {"pages"})).getMessage());
        assertEquals("usage: SpaceScorecardTool narrowing-audit-page <audit.json> <page.md> <data-file-name>",
                assertThrows(IllegalArgumentException.class,
                        () -> SpaceScorecardTool.main(new String[] {"narrowing-audit-page"})).getMessage());
        assertEquals("usage: SpaceScorecardTool hidden-decisions-page <space-run.json> "
                + "<narrowing-audit.json> <page.md>",
                assertThrows(IllegalArgumentException.class,
                        () -> SpaceScorecardTool.main(new String[] {"hidden-decisions-page"})).getMessage());
        assertEquals("usage: SpaceScorecardTool facts-page <page.md>",
                assertThrows(IllegalArgumentException.class,
                        () -> SpaceScorecardTool.main(new String[] {"facts-page"})).getMessage());
    }
}
