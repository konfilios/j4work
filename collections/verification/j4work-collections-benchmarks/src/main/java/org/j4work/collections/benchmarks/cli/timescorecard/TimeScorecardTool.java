package org.j4work.collections.benchmarks.cli.timescorecard;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.j4work.collections.benchmarks.cli.timescorecard.segment.TimeSegmentRun;

/**
 * The {@code timescorecard} tool, measuring side: {@code segment <forks> <threads> --segment ID [options]} records
 * one segment of the time scorecard into its raw file, or lists the plan with {@code --list}; the options are
 * described on {@code TimeSegmentRun}. The subcommand word is removed before the command sees its arguments.
 */
public final class TimeScorecardTool {

    private TimeScorecardTool() {
    }

    /**
     * Runs the tool; the first argument names the subcommand.
     */
    public static void main(String[] args) throws Exception {
        dispatch(commands(), args);
    }

    /**
     * One subcommand: receives the arguments after its name.
     */
    @FunctionalInterface
    interface Command {

        void run(String[] args) throws Exception;
    }

    /**
     * The subcommands of the tool, in the order the usage names them.
     */
    static Map<String, Command> commands() {
        final Map<String, Command> commands = new LinkedHashMap<>();
        commands.put("segment", TimeSegmentRun::run);
        return commands;
    }

    /**
     * Calls the command named by {@code args[0]} with the other arguments, or refuses naming the valid commands.
     */
    static void dispatch(Map<String, Command> commands, String[] args) throws Exception {
        if (args.length == 0 || !commands.containsKey(args[0])) {
            throw new IllegalArgumentException("usage: TimeScorecardTool <" + String.join("|", commands.keySet())
                    + "> arguments...; got " + (args.length == 0 ? "no subcommand" : args[0]));
        }
        commands.get(args[0]).run(Arrays.copyOfRange(args, 1, args.length));
    }
}
