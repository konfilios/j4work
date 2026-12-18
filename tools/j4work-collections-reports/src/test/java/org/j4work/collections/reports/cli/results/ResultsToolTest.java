package org.j4work.collections.reports.cli.results;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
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
class ResultsToolTest {

    private static final class Spy {

        final List<String> calls = new ArrayList<>();
        final List<String[]> arguments = new ArrayList<>();

        Map<String, ResultsTool.Command> commands() {
            final Map<String, ResultsTool.Command> commands = new LinkedHashMap<>();
            for (final String name : ResultsTool.commands().keySet()) {
                commands.put(name, args -> {
                    calls.add(name);
                    arguments.add(args);
                });
            }
            return commands;
        }
    }

    @Test
    void theTableHoldsExactlyTheTwoSubcommands() {
        assertEquals(List.of("page", "figures"), List.copyOf(ResultsTool.commands().keySet()));
    }

    @Test
    void eachSubcommandReceivesTheArgumentsAfterItsNameOnly() throws IOException {
        final Spy spy = new Spy();
        ResultsTool.dispatch(spy.commands(),
                new String[] {"page", "maps", "docs/measurements/experiments", "data/experiments"});
        ResultsTool.dispatch(spy.commands(), new String[] {"figures", "page", "figures"});
        assertEquals(List.of("page", "figures"), spy.calls);
        assertArrayEquals(new String[] {"maps", "docs/measurements/experiments", "data/experiments"},
                spy.arguments.get(0));
        assertArrayEquals(new String[] {"page", "figures"}, spy.arguments.get(1));
    }

    @Test
    void noSubcommandAnUnknownOneAndOneInTheWrongCaseAreRefusedListingTheValidNames() {
        final Spy spy = new Spy();
        for (final String[] args : new String[][] {{}, {"pages"}, {"Page", "maps", "d"}}) {
            final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                    () -> ResultsTool.dispatch(spy.commands(), args));
            assertTrue(refused.getMessage().startsWith("usage: ResultsTool <page|figures>"), refused.getMessage());
        }
        assertTrue(spy.calls.isEmpty());
    }

    @Test
    void theRealTableReachesTheServiceOfEachSubcommand() {
        final IllegalArgumentException page = assertThrows(IllegalArgumentException.class,
                () -> ResultsTool.main(new String[] {"page"}));
        assertEquals("usage: ResultsTool page <maps|sets> <pages directory> <data directory>", page.getMessage());
        final IllegalArgumentException figures = assertThrows(IllegalArgumentException.class,
                () -> ResultsTool.main(new String[] {"figures"}));
        assertEquals("usage: ResultsTool figures ([--recorded] <pages directory> <data directory>)...",
                figures.getMessage());
    }
}
