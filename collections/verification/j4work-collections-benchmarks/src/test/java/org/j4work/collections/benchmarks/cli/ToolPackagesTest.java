package org.j4work.collections.benchmarks.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Only a tool package holds a {@code main}: every directory below {@code cli} of this module holds one class named
 * {@code <Tool>Tool} that has the {@code main}, and the {@code package-info.java}, nothing else, and no other class
 * of the module has a {@code main}, apart from the child-JVM worker of a tail cell. The check runs on the sources,
 * and the second test shows that it can fail: the same check on a scratch tree with a stray {@code main} and a tool
 * without one reports both.
 */
class ToolPackagesTest {

    private static final Path JAVA = Path.of("src", "main", "java");
    private static final Path CLI = JAVA.resolve("org/j4work/collections/benchmarks/cli");
    private static final Set<String> ALLOWED_OUTSIDE_CLI = Set.of(
            "org/j4work/collections/benchmarks/recorder/TailLatencyRun.java");
    private static final String MAIN = "static void main(";
    private static final String WITH_MAIN = "class X { static void main(String[] args) { } }";

    /**
     * The faults of the tool packages below {@code cli} and of the mains outside it; empty when all is as agreed.
     */
    static List<String> faults(Path java, Path cli, Set<String> allowedOutside) throws IOException {
        final List<String> faults = new ArrayList<>();
        try (Stream<Path> entries = Files.list(cli)) {
            for (final Path entry : entries.sorted().toList()) {
                if (Files.isDirectory(entry)) {
                    faults.addAll(toolFaults(java, entry));
                } else {
                    faults.add(java.relativize(entry) + " is a file beside the tool packages");
                }
            }
        }
        try (Stream<Path> files = Files.walk(java)) {
            for (final Path file : files.filter(path -> path.toString().endsWith(".java")).sorted().toList()) {
                final String relative = java.relativize(file).toString();
                if (!file.startsWith(cli) && Files.readString(file).contains(MAIN)
                        && !allowedOutside.contains(relative)) {
                    faults.add(relative + " has a main outside the tool packages");
                }
            }
        }
        return faults;
    }

    private static List<String> toolFaults(Path java, Path tool) throws IOException {
        final List<String> faults = new ArrayList<>();
        int tools = 0;
        try (Stream<Path> files = Files.list(tool)) {
            for (final Path file : files.filter(Files::isRegularFile).sorted().toList()) {
                final String name = file.getFileName().toString();
                if (name.equals("package-info.java")) {
                    continue;
                }
                if (!name.endsWith("Tool.java")) {
                    faults.add(java.relativize(file) + " is not the tool class of its package");
                    continue;
                }
                tools++;
                if (!Files.readString(file).contains(MAIN)) {
                    faults.add(java.relativize(file) + " has no main");
                }
            }
        }
        if (tools != 1) {
            faults.add(java.relativize(tool) + " holds " + tools + " tool classes");
        }
        return faults;
    }

    private static void write(Path directory, String name, String content) throws IOException {
        Files.createDirectories(directory);
        Files.writeString(directory.resolve(name), content);
    }

    @Test
    void theToolPackagesOfThisModuleHoldTheMainAlone() throws IOException {
        assertEquals(List.of(), faults(JAVA, CLI, ALLOWED_OUTSIDE_CLI));
    }

    @Test
    void theCheckReportsAStrayMainAToolWithoutOneAndAMainOutsideTheToolPackages(@TempDir Path directory)
            throws IOException {
        final Path java = directory.resolve("java");
        final Path cli = java.resolve("cli");
        write(cli.resolve("good"), "GoodTool.java", WITH_MAIN);
        write(cli.resolve("good"), "package-info.java", "package good;");
        write(cli.resolve("bad"), "BadTool.java", "class BadTool { }");
        write(cli.resolve("bad"), "Stray.java", WITH_MAIN);
        write(java.resolve("elsewhere"), "Other.java", WITH_MAIN);

        final String noMain = "cli/bad/BadTool.java has no main";
        final String stray = "cli/bad/Stray.java is not the tool class of its package";
        assertEquals(List.of(noMain, stray, "elsewhere/Other.java has a main outside the tool packages"),
                faults(java, cli, Set.of()));
        assertEquals(List.of(noMain, stray), faults(java, cli, Set.of("elsewhere/Other.java")));
    }
}
