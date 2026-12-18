package org.j4work.collections.measurement.format;

import java.nio.file.Path;

/**
 * The root of the repository, for the tests that read a repository file: the system property {@code j4work.repo.root},
 * which the surefire configuration of the root pom sets to the directory that holds {@code .mvn}. There is no
 * fallback, so a test run outside that configuration fails and says why, instead of reading a path that only fits one
 * depth of the module directory.
 */
public final class RepositoryRoot {

    /**
     * The name of the system property.
     */
    public static final String PROPERTY = "j4work.repo.root";

    private RepositoryRoot() {
    }

    /**
     * The repository root.
     */
    public static Path path() {
        final String root = System.getProperty(PROPERTY);
        if (root == null || root.isBlank()) {
            throw new IllegalStateException("the system property " + PROPERTY + " is not set; the surefire "
                    + "configuration of the root pom sets it to ${maven.multiModuleProjectDirectory}");
        }
        return Path.of(root);
    }

    /**
     * The documentation root: the system property {@code j4work.docs.root} when a module sets one for its own
     * tests, else the {@code docs} directory of the repository.
     */
    public static Path docs() {
        final String docs = System.getProperty("j4work.docs.root");
        return docs == null ? resolve("docs") : Path.of(docs);
    }

    /**
     * A path below the repository root.
     */
    public static Path resolve(String first, String... more) {
        return path().resolve(Path.of(first, more));
    }
}
