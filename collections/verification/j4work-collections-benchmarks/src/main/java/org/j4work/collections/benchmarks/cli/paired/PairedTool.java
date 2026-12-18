package org.j4work.collections.benchmarks.cli.paired;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.TreeMap;
import org.j4work.collections.benchmarks.cli.paired.suite.PairedSuite;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The {@code paired} tool: {@code <suite> [rounds] [threads] [arms] [operations] [aa]} runs the paired comparison of
 * one suite and writes its {@code <suite>-paired.txt} and {@code <suite>-paired-raw.json}. The suites are the
 * {@link PairedSuite} services on the class path, so a module that holds more suites contributes them without this
 * class naming them; they are selected by name, listed in the order of their names, and an unknown name is refused
 * with the list of the known ones. The subcommand word is removed before the suite sees its arguments.
 */
public final class PairedTool {

    private PairedTool() {
    }

    /**
     * Runs the tool; the first argument names the suite.
     */
    public static void main(String[] args) throws RunnerException, IOException {
        dispatch(suites(), args);
    }

    /**
     * The suites on the class path by name; two suites of one name are an error.
     */
    static Map<String, PairedSuite> suites() {
        final Map<String, PairedSuite> suites = new TreeMap<>();
        for (final PairedSuite suite : ServiceLoader.load(PairedSuite.class)) {
            if (suites.put(suite.name(), suite) != null) {
                throw new IllegalStateException("two paired suites are named " + suite.name());
            }
        }
        return suites;
    }

    /**
     * Runs the suite named by {@code args[0]} with the other arguments, or refuses naming the known suites.
     */
    static void dispatch(Map<String, PairedSuite> suites, String[] args) throws RunnerException, IOException {
        if (args.length == 0 || !suites.containsKey(args[0])) {
            throw new IllegalArgumentException("usage: PairedTool <" + String.join("|", suites.keySet())
                    + "> arguments...; got " + (args.length == 0 ? "no suite" : args[0]));
        }
        suites.get(args[0]).run(Arrays.copyOfRange(args, 1, args.length));
    }
}
