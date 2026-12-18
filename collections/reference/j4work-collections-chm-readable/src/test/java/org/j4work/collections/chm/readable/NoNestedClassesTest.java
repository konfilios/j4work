package org.j4work.collections.chm.readable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Gate: no class of the package {@code org.j4work.collections.chm.readable} is nested, local or anonymous, so that
 * every type is a file with a name of its own. It walks the compiled classes of the package on disk (the directory that
 * holds {@link ObjectObjectConcurrentHashMap}), so a nested type is found even if nothing references it.
 */
class NoNestedClassesTest {

    private static final String PACKAGE = "org.j4work.collections.chm.readable";

    @Test
    void noClassOfThePackageIsNested() throws IOException, URISyntaxException, ClassNotFoundException {
        final Path classesDirectory = Path.of(
                ObjectObjectConcurrentHashMap.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        final Path packageDirectory = classesDirectory.resolve(PACKAGE.replace('.', '/'));
        final List<Path> classFiles;
        try (Stream<Path> files = Files.walk(packageDirectory)) {
            classFiles = files.filter(file -> file.getFileName().toString().endsWith(".class")).sorted().toList();
        }
        assertFalse(classFiles.isEmpty(), "no classes found in " + packageDirectory);

        final List<String> offenders = new ArrayList<>();
        for (final Path classFile : classFiles) {
            final String relative = classesDirectory.relativize(classFile).toString().replaceAll("\\.class$", "");
            final Class<?> type = Class.forName(relative.replace('/', '.'), false, getClass().getClassLoader());
            if (type.getDeclaredClasses().length != 0 || type.isMemberClass() || type.isLocalClass()
                    || type.isAnonymousClass()) {
                offenders.add(type.getName());
            }
        }
        assertEquals(List.of(), offenders, "nested, local or anonymous classes");
    }
}
