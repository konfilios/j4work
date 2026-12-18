package org.j4work.collections.reports.cli.spacescorecard;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.j4work.collections.reports.scorecard.space.FactsMarkdown;
import org.j4work.collections.reports.scorecard.space.HiddenDecisionsMarkdown;
import org.j4work.collections.reports.scorecard.space.NarrowingAuditMarkdown;
import org.j4work.collections.reports.scorecard.space.ScorecardMarkdown;

/**
 * The {@code spacescorecard} tool, reading side: renders the space scorecard pages from the recorded run and audit
 * files. {@code pages <run.json> <scorecard directory> <data-file-name>} renders the scorecard folder, {@code
 * narrowing-audit-page <audit.json> <page.md> <data-file-name>} the narrowing-audit page, {@code
 * hidden-decisions-page <space-run.json> <audit.json> <page.md>} the hidden-decisions page and {@code facts-page
 * <page.md>} the spec-facts page. The subcommand word is removed before the command sees its arguments.
 */
public final class SpaceScorecardTool {

    private SpaceScorecardTool() {
    }

    /**
     * Runs the tool; the first argument names the subcommand.
     */
    public static void main(String[] args) throws IOException {
        dispatch(commands(), args);
    }

    /**
     * One subcommand: receives the arguments after its name.
     */
    @FunctionalInterface
    interface Command {

        void run(String[] args) throws IOException;
    }

    /**
     * The subcommands of the tool, in the order the usage names them.
     */
    static Map<String, Command> commands() {
        final Map<String, Command> commands = new LinkedHashMap<>();
        commands.put("pages", ScorecardMarkdown::run);
        commands.put("narrowing-audit-page", NarrowingAuditMarkdown::run);
        commands.put("hidden-decisions-page", HiddenDecisionsMarkdown::run);
        commands.put("facts-page", FactsMarkdown::run);
        return commands;
    }

    /**
     * Calls the command named by {@code args[0]} with the other arguments, or refuses naming the valid commands.
     */
    static void dispatch(Map<String, Command> commands, String[] args) throws IOException {
        if (args.length == 0 || !commands.containsKey(args[0])) {
            throw new IllegalArgumentException("usage: SpaceScorecardTool <" + String.join("|", commands.keySet())
                    + "> arguments...; got " + (args.length == 0 ? "no subcommand" : args[0]));
        }
        commands.get(args[0]).run(Arrays.copyOfRange(args, 1, args.length));
    }
}
