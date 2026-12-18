package org.j4work.collections.benchmarks.cli.paired.suite;

import java.io.IOException;
import org.openjdk.jmh.runner.RunnerException;

/**
 * One suite of the {@code paired} tool: a name, which is the subcommand that selects it, and the run itself. The
 * suites are found through {@link java.util.ServiceLoader}, so that a module that holds more suites contributes them
 * with a {@code META-INF/services} file and the tool names none of them.
 */
public interface PairedSuite {

    /**
     * The subcommand that selects this suite.
     */
    String name();

    /**
     * Runs the suite with the arguments after the subcommand.
     */
    void run(String[] args) throws RunnerException, IOException;
}
