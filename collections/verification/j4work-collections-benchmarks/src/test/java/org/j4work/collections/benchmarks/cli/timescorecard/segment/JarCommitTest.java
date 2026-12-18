package org.j4work.collections.benchmarks.cli.timescorecard.segment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.RepositoryRoot;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The commit label comes from the manifest of the jar: stamped when it is built, read back when it is run.
 */
class JarCommitTest {

    private static final String MAIN = "collections/core/j4work-collections/src/main/A.java";

    private static String run(Path directory, int expectedExit, String... command) throws IOException,
            InterruptedException {
        final Process process = new ProcessBuilder(command).directory(directory.toFile()).redirectErrorStream(true)
                .start();
        final String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(expectedExit, process.waitFor(), output);
        return output.strip();
    }

    private static void git(Path repo, String... arguments) throws IOException, InterruptedException {
        final List<String> command = new ArrayList<>(List.of("git", "-c", "user.name=t", "-c", "user.email=t@t", "-c",
                "commit.gpgsign=false"));
        command.addAll(List.of(arguments));
        run(repo, 0, command.toArray(new String[0]));
    }

    private static Path repo(Path directory) throws IOException, InterruptedException {
        final Path repo = Files.createDirectories(directory.resolve("repo"));
        git(repo, "init", "-q");
        Files.createDirectories(repo.resolve("bin"));
        for (final String script : List.of("stamp-jar-commit.sh", "jar-commit.sh")) {
            Files.copy(RepositoryRoot.resolve("bin", script), repo.resolve("bin").resolve(script));
        }
        final Path source = repo.resolve(MAIN);
        Files.createDirectories(source.getParent());
        Files.writeString(source, "one");
        git(repo, "add", ".");
        git(repo, "commit", "-q", "-m", "one");
        return repo;
    }

    private static Path jar(Path repo) throws IOException, InterruptedException {
        Files.writeString(repo.resolve("content.txt"), "x");
        run(repo, 0, "jar", "--create", "--file", "t.jar", "content.txt");
        return repo.resolve("t.jar");
    }

    @Test
    void theScriptsAreSyntacticallyValid() throws IOException, InterruptedException {
        for (final String script : List.of("stamp-jar-commit.sh", "jar-commit.sh")) {
            run(RepositoryRoot.path(), 0, "bash", "-n", "bin/" + script);
        }
    }

    @Test
    void aStampedJarGivesItsCommitAndADirtyTreeOfMeasuredCodeGivesTheSuffix(@TempDir Path directory) throws Exception {
        final Path repo = repo(directory);
        final String head = run(repo, 0, "git", "rev-parse", "--short=12", "HEAD");
        final Path clean = jar(repo);
        run(repo, 0, "bash", "bin/stamp-jar-commit.sh", clean.toString());

        assertEquals(head, run(repo, 0, "bash", "bin/jar-commit.sh", clean.toString()));

        Files.writeString(repo.resolve(MAIN), "changed");
        final Path dirty = jar(repo);
        run(repo, 0, "bash", "bin/stamp-jar-commit.sh", dirty.toString());

        assertEquals(head + "-dirty", run(repo, 0, "bash", "bin/jar-commit.sh", dirty.toString()));
    }

    /**
     * A change of the pom of one module of a group makes the jar dirty: the pom decides what the jar contains.
     */
    private static void aChangedPomMakesTheJarDirty(Path directory, String pom) throws Exception {
        final Path repo = repo(directory);
        final Path file = repo.resolve(pom);
        Files.createDirectories(file.getParent());
        Files.writeString(file, "<project/>");
        git(repo, "add", ".");
        git(repo, "commit", "-q", "-m", "a pom");
        final String head = run(repo, 0, "git", "rev-parse", "--short=12", "HEAD");
        final Path clean = jar(repo);
        run(repo, 0, "bash", "bin/stamp-jar-commit.sh", clean.toString());
        assertEquals(head, run(repo, 0, "bash", "bin/jar-commit.sh", clean.toString()));

        Files.writeString(file, "<project>changed</project>");
        final Path dirty = jar(repo);
        run(repo, 0, "bash", "bin/stamp-jar-commit.sh", dirty.toString());
        assertEquals(head + "-dirty", run(repo, 0, "bash", "bin/jar-commit.sh", dirty.toString()), pom);
    }

    @Test
    void aChangedPomOfAModuleOfTheLibraryGroupMakesTheJarDirty(@TempDir Path directory) throws Exception {
        aChangedPomMakesTheJarDirty(directory, "collections/core/j4work-collections-api/pom.xml");
    }

    @Test
    void aChangedPomOfAModuleOfTheFunctionGroupMakesTheJarDirty(@TempDir Path directory) throws Exception {
        aChangedPomMakesTheJarDirty(directory, "function/j4work-function/pom.xml");
    }

    @Test
    void aChangedPomOfAModuleOfTheToolsGroupMakesTheJarDirty(@TempDir Path directory) throws Exception {
        aChangedPomMakesTheJarDirty(directory, "tools/j4work-collections-measurement-format/pom.xml");
    }

    @Test
    void aChangedPomOfAModuleOfTheVerificationGroupMakesTheJarDirty(@TempDir Path directory) throws Exception {
        aChangedPomMakesTheJarDirty(directory, "collections/verification/j4work-collections-benchmarks/pom.xml");
    }

    @Test
    void aChangeOfTestsOnlyDoesNotMakeTheJarDirty(@TempDir Path directory) throws Exception {
        final Path repo = repo(directory);
        final String head = run(repo, 0, "git", "rev-parse", "--short=12", "HEAD");
        final Path test = repo.resolve("collections/core/j4work-collections/src/test/ATest.java");
        Files.createDirectories(test.getParent());
        Files.writeString(test, "t");
        final Path jar = jar(repo);
        run(repo, 0, "bash", "bin/stamp-jar-commit.sh", jar.toString());

        assertEquals(head, run(repo, 0, "bash", "bin/jar-commit.sh", jar.toString()));
    }

    @Test
    void aPathGivenAfterTheJarCountsAsMeasuredCodeAndAnAbsentOneIsHarmless(@TempDir Path directory) throws Exception {
        final Path repo = repo(directory);
        final String head = run(repo, 0, "git", "rev-parse", "--short=12", "HEAD");
        final Path extra = repo.resolve("extra/src/main/B.java");
        Files.createDirectories(extra.getParent());
        Files.writeString(extra, "one");
        git(repo, "add", ".");
        git(repo, "commit", "-q", "-m", "two");
        final String second = run(repo, 0, "git", "rev-parse", "--short=12", "HEAD");
        final Path jar = jar(repo);

        run(repo, 0, "bash", "bin/stamp-jar-commit.sh", jar.toString(), "extra/src/main", "absent/src/main");
        assertEquals(second, run(repo, 0, "bash", "bin/jar-commit.sh", jar.toString()));

        Files.writeString(extra, "changed");
        run(repo, 0, "bash", "bin/stamp-jar-commit.sh", jar.toString(), "extra/src/main", "absent/src/main");
        assertEquals(second + "-dirty", run(repo, 0, "bash", "bin/jar-commit.sh", jar.toString()));

        run(repo, 0, "bash", "bin/stamp-jar-commit.sh", jar.toString());
        assertEquals(second, run(repo, 0, "bash", "bin/jar-commit.sh", jar.toString()),
                "without the path the change of the extra module is not measured code");
        assertTrue(!head.equals(second));
    }

    @Test
    void aJarWithoutTheEntryIsRefusedWithAMessageThatSaysToBuildItAgain(@TempDir Path directory) throws Exception {
        final Path repo = repo(directory);
        final Path unstamped = jar(repo);

        final String message = run(repo, 2, "bash", "bin/jar-commit.sh", unstamped.toString());

        assertTrue(message.contains("no J4work-Commit entry"), message);
        assertTrue(message.contains("build it again"), message);
        assertFalse(message.contains("\n" + "J4work-Commit"), message);
    }

    @Test
    void aJarBuiltBeforeTheRenameIsReadThroughItsOldManifestEntry(@TempDir Path directory) throws Exception {
        final Path repo = repo(directory);
        Files.writeString(repo.resolve("content.txt"), "x");
        // names as they were in jars built before the rename; never rename this entry
        Files.writeString(repo.resolve("old.mf"), "Javakit-Commit: 0123456789ab\n");
        run(repo, 0, "jar", "--create", "--file", "old.jar", "--manifest", "old.mf", "content.txt");

        assertEquals("0123456789ab", run(repo, 0, "bash", "bin/jar-commit.sh", repo.resolve("old.jar").toString()));

        Files.writeString(repo.resolve("both.mf"), "Javakit-Commit: 0123456789ab\nJ4work-Commit: ba9876543210\n");
        run(repo, 0, "jar", "--create", "--file", "both.jar", "--manifest", "both.mf", "content.txt");

        assertEquals("ba9876543210", run(repo, 0, "bash", "bin/jar-commit.sh", repo.resolve("both.jar").toString()),
                "the new entry is read first");
    }
}
