package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Gate: no main source of a module below {@code collections/} names {@code sun.misc.Unsafe} or {@code
 * jdk.internal.misc.Unsafe}, as the row "No Unsafe" of the feature matrix on the front page says. The check reads the
 * Java sources of {@code collections/<group>/<module>/src/main/java}; the second test shows that it can fail, on a
 * scratch tree with a source that names each of the two classes.
 */
class NoUnsafeTest {

    private static final List<String> UNSAFE_CLASSES = List.of("sun.misc.Unsafe", "jdk.internal.misc.Unsafe");
    private static final String MAIN_SOURCES = "src/main/java";

    /**
     * The sources below the library directory that name an Unsafe class, each with the class it names.
     */
    static List<String> faults(Path library) throws IOException {
        final List<String> faults = new ArrayList<>();
        try (Stream<Path> modules = Files.list(library)) {
            for (final Path module : modules.filter(Files::isDirectory).sorted().toList()) {
                faults.addAll(moduleFaults(library, module.resolve(MAIN_SOURCES)));
            }
        }
        return faults;
    }

    private static List<String> moduleFaults(Path library, Path sources) throws IOException {
        final List<String> faults = new ArrayList<>();
        if (!Files.isDirectory(sources)) {
            return faults;
        }
        try (Stream<Path> files = Files.walk(sources)) {
            for (final Path file : files.filter(path -> path.toString().endsWith(".java")).sorted().toList()) {
                final String text = Files.readString(file, StandardCharsets.UTF_8);
                for (final String unsafe : UNSAFE_CLASSES) {
                    if (text.contains(unsafe)) {
                        faults.add(library.relativize(file) + " names " + unsafe);
                    }
                }
            }
        }
        return faults;
    }

    private static void write(Path file, String content) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, content, StandardCharsets.UTF_8);
    }

    @Test
    void noMainSourceOfTheLibraryModulesNamesAnUnsafeClass() throws IOException {
        final String root = System.getProperty("j4work.repo.root");
        assertFalse(root == null || root.isBlank(),
                "the system property j4work.repo.root is not set; the surefire configuration of the root pom sets it");
        final List<String> faults = new ArrayList<>();
        for (final String directory : List.of("collections/serialization", "collections/core",
                "collections/adapters")) {
            final Path modulesDirectory = Path.of(root).resolve(directory);
            try (Stream<Path> modules = Files.list(modulesDirectory)) {
                assertFalse(modules.findAny().isEmpty(), "the directory has modules: " + modulesDirectory);
            }
            faults.addAll(faults(modulesDirectory));
        }
        assertEquals(List.of(), faults);
    }

    @Test
    void theCheckReportsASourceThatNamesEitherUnsafeClass(@TempDir Path library) throws IOException {
        write(library.resolve("clean/src/main/java/Clean.java"), "class Clean { }");
        write(library.resolve("one/src/main/java/One.java"), "import sun.misc.Unsafe;\nclass One { }");
        write(library.resolve("two/src/main/java/Two.java"), "class Two { jdk.internal.misc.Unsafe unsafe; }");
        write(library.resolve("test-only/src/test/java/Probe.java"), "import sun.misc.Unsafe;\nclass Probe { }");

        assertEquals(List.of("one/src/main/java/One.java names sun.misc.Unsafe",
                "two/src/main/java/Two.java names jdk.internal.misc.Unsafe"), faults(library));
    }
}
