package org.j4work.collections.reports.cli.timescorecard;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.j4work.collections.reports.scorecard.time.TimeRawRestrict;
import org.j4work.collections.reports.scorecard.time.TimeScorecardMarkdown;
import org.j4work.collections.reports.scorecard.time.TimeScorecardMerge;

/**
 * The {@code timescorecard} tool, reading side: {@code merge <raw directory> <data directory> [--reviewed-diff
 * A..B=files]...} merges the raw files into the data file and prints its name, {@code render <time.json>
 * <space.json> <scorecard pages directory> <time data directory> <time-data-file-name> <space-data-file-name>
 * [<public root directory> [<directory of the space run, relative to the public root>]]} renders the time pages and
 * charts, and
 * {@code restrict <raw directory> <output directory> [--overwrite]} restricts the raw files to the rows on the class
 * path. The subcommand word is removed before the command sees its arguments.
 */
public final class TimeScorecardTool {

    private TimeScorecardTool() {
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
        commands.put("merge", TimeScorecardMerge::run);
        commands.put("render", TimeScorecardMarkdown::run);
        commands.put("restrict", TimeRawRestrict::run);
        return commands;
    }

    /**
     * Calls the command named by {@code args[0]} with the other arguments, or refuses naming the valid commands.
     */
    static void dispatch(Map<String, Command> commands, String[] args) throws IOException {
        if (args.length == 0 || !commands.containsKey(args[0])) {
            throw new IllegalArgumentException("usage: TimeScorecardTool <" + String.join("|", commands.keySet())
                    + "> arguments...; got " + (args.length == 0 ? "no subcommand" : args[0]));
        }
        commands.get(args[0]).run(Arrays.copyOfRange(args, 1, args.length));
    }
}
