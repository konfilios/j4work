package org.j4work.collections.benchmarks.cli.spacescorecard;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.j4work.collections.benchmarks.footprint.NarrowingAudit;
import org.j4work.collections.benchmarks.footprint.SpacePassMerge;
import org.j4work.collections.benchmarks.footprint.SpaceScorecard;

/**
 * The {@code spacescorecard} tool, measuring side:
 * {@code measure <output-directory> [--skip-huge] [--only <regex>] [--built-in-rows]}
 * measures the footprint of every scorecard row under the header model of the running JVM into a pass file,
 * {@code merge <baseline pass> <standard pass of the compact JDK> <compact pass> <output-directory>} joins the three
 * passes of a run into the run file, and {@code narrowing-audit <output.json>} writes the narrowing audit. The
 * subcommand word is removed before the command sees its arguments.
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
        commands.put("measure", SpaceScorecard::run);
        commands.put("merge", SpacePassMerge::run);
        commands.put("narrowing-audit", NarrowingAudit::run);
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
