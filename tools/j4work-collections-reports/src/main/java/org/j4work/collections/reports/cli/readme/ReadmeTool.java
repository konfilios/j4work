package org.j4work.collections.reports.cli.readme;

import java.io.IOException;
import java.nio.file.Path;
import org.j4work.collections.reports.readme.ReadmeRender;

/**
 * The {@code readme} tool: {@code render <repository root>} renders README.md and the charts below docs/readme/figures
 * from the template and the recorded data files; see bin/readme.sh. It measures nothing.
 */
public final class ReadmeTool {

    private ReadmeTool() {
    }

    /**
     * Runs the tool; the one command is {@code render}.
     */
    public static void main(String[] args) throws IOException {
        if (args.length != 2 || !args[0].equals("render")) {
            throw new IllegalArgumentException("usage: ReadmeTool render <repository root>; got "
                    + String.join(" ", args));
        }
        ReadmeRender.write(Path.of(args[1]).toAbsolutePath());
    }
}
