package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Gate: the Javadoc that a user of the library reads links only types that the user can reach.
 *
 * <p>That Javadoc is the one of the published types and of the package-private table classes that the bases extend (the
 * Javadoc tool shows a public method inherited from such a class as the published class's own). In the source of each,
 * every {@code link}, {@code linkplain}, {@code see} and {@code throws} tag names the class itself, a member of it, a
 * published type, or a type of the JDK, of JSpecify or of {@code org.j4work.function}. A type that is
 * not published, a node class or the table class for example, is written as code. The failure lists every offending
 * tag with its file, line and reason.
 */
class PublishedJavadocLinksTest {

    private static final String MAIN_SOURCES = "collections/core/j4work-collections/src/main/java/";

    @Test
    void noJavadocOfAPublishedTypeOrOfItsBasesLinksAHiddenType() throws IOException {
        final Path root = repositoryRoot();
        final List<String> violations = new ArrayList<>();
        int checked = 0;
        for (final Class<?> type : publishedTypesAndTheirExportedSuperclasses()) {
            final Path file = root.resolve(MAIN_SOURCES + type.getName().replace('.', '/') + ".java");
            final String source = Files.readString(file);
            final JavadocLinkJudge judge = new JavadocLinkJudge(JavadocLinkScanner.importsOf(source));
            for (final JavadocLinkTag tag : JavadocLinkScanner.tagsOf(source)) {
                checked++;
                final String reason = judge.violationOf(tag.typeName());
                if (reason != null) {
                    violations.add(file.getFileName() + ":" + tag.line() + ": " + tag.text() + " -- " + reason);
                }
            }
        }
        assertTrue(checked > 0, "no tag found in any source: the scan of the sources is broken");
        assertTrue(violations.isEmpty(), violations.size() + " Javadoc tags of " + checked + " link a hidden type:\n"
                + String.join("\n", violations));
    }

    /**
     * Every published type, and every superclass of one that is declared in an exported package of the module.
     */
    private static Set<Class<?>> publishedTypesAndTheirExportedSuperclasses() {
        final Set<Class<?>> types = new LinkedHashSet<>();
        for (final Class<?> published : PublishedApi.ALL) {
            Class<?> type = published;
            while (type != null && PublishedApi.EXPORTED_PACKAGES.contains(type.getPackageName())) {
                types.add(type);
                type = type.getSuperclass();
            }
        }
        return types;
    }

    private static Path repositoryRoot() {
        final String root = System.getProperty("j4work.repo.root");
        assertFalse(root == null || root.isBlank(),
                "the system property j4work.repo.root is not set; the surefire configuration of the root pom sets it");
        return Path.of(root);
    }
}
