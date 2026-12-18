package org.j4work.collections.eclipse.jackson3;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * The classes that the main sources of this module compile to, read from the directory on disk that holds
 * {@link J4workCollectionsEclipseModule}, so that a class is found even if nothing else references it. The test
 * classes are not among them: they are compiled to another directory.
 */
final class MainClasses {

    private static final String CLASS_SUFFIX = ".class";

    private static final String PACKAGE_INFO = "package-info";

    private static final String MODULE_INFO = "module-info";

    private MainClasses() {
    }

    /**
     * Every class of the main sources, the descriptor classes ({@code module-info} and {@code package-info}) left out.
     */
    static List<Class<?>> all() {
        try {
            final Path classesDirectory = Path.of(J4workCollectionsEclipseModule.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            final List<Class<?>> classes = new ArrayList<>();
            try (Stream<Path> files = Files.walk(classesDirectory)) {
                for (final Path file : files.filter(path -> path.toString().endsWith(CLASS_SUFFIX)).sorted()
                        .toList()) {
                    final String relative = classesDirectory.relativize(file).toString();
                    final String name = relative.substring(0, relative.length() - CLASS_SUFFIX.length())
                            .replace('/', '.');
                    if (!name.endsWith(PACKAGE_INFO) && !name.endsWith(MODULE_INFO)) {
                        classes.add(Class.forName(name, false, MainClasses.class.getClassLoader()));
                    }
                }
            }
            return List.copyOf(classes);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        } catch (URISyntaxException | ClassNotFoundException exception) {
            throw new IllegalStateException("the compiled classes of the module cannot be listed", exception);
        }
    }
}
