package org.j4work.collections.reports.cli.results;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.j4work.collections.reports.results.PairedResultsPage;
import org.j4work.collections.reports.results.ResultsFigures;

/**
 * The {@code results} tool: {@code ResultsTool page <maps|sets> <pages directory> <data directory>} converts the raw
 * paired files and the page template into a results page, its transcription and charts; {@code ResultsTool figures
 * (<pages directory> <data directory>)...} draws the charts and image references of every page that has a
 * transcription. The subcommand word is
 * removed before the command sees its arguments.
 */
public final class ResultsTool {

    private ResultsTool() {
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
        commands.put("page", PairedResultsPage::run);
        commands.put("figures", ResultsFigures::run);
        return commands;
    }

    /**
     * Calls the command named by {@code args[0]} with the other arguments, or refuses naming the valid commands.
     */
    static void dispatch(Map<String, Command> commands, String[] args) throws IOException {
        if (args.length == 0 || !commands.containsKey(args[0])) {
            throw new IllegalArgumentException("usage: ResultsTool <" + String.join("|", commands.keySet())
                    + "> arguments...; got " + (args.length == 0 ? "no subcommand" : args[0]));
        }
        commands.get(args[0]).run(Arrays.copyOfRange(args, 1, args.length));
    }
}
