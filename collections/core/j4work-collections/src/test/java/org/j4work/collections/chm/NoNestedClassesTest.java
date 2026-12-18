package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Gate: no class in {@code org.j4work.collections.chm}, or in any package below it (the
 * {@code internal} packages), is nested, local or anonymous.
 *
 * <p>It walks the compiled classes of the whole package tree on disk (the directory that holds
 * {@link ViewlessConcurrentHashMap}), so a nested type is found even if nothing else references it. The
 * verbatim extraction in {@code org.j4work.collections.reference.chm} (module
 * {@code j4work-collections-chm-reference}) is the reference oracle and is deliberately not scanned.
 */
class NoNestedClassesTest {

    private static final String PACKAGE = "org.j4work.collections.chm";

    @Test
    void noClassInThePackageIsNested() throws IOException, URISyntaxException, ClassNotFoundException {
        Path classesDir = Path.of(
                ViewlessConcurrentHashMap.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path packageDir = classesDir.resolve(PACKAGE.replace('.', '/'));
        List<Path> classFiles;
        try (Stream<Path> files = Files.walk(packageDir)) {
            classFiles = files.filter(p -> p.getFileName().toString().endsWith(".class")).sorted().toList();
        }
        assertTrue(!classFiles.isEmpty(), "no classes found in " + packageDir);

        List<String> offenders = new ArrayList<>();
        for (Path classFile : classFiles) {
            String simpleName = classFile.getFileName().toString().replaceAll("\\.class$", "");
            if (simpleName.equals("package-info")) {
                continue;
            }
            String relative = classesDir.relativize(classFile).toString().replaceAll("\\.class$", "");
            Class<?> type = Class.forName(relative.replace('/', '.'), false, getClass().getClassLoader());
            boolean nested = type.getDeclaredClasses().length != 0
                    || type.isMemberClass()
                    || type.isLocalClass()
                    || type.isAnonymousClass();
            if (nested) {
                offenders.add(type.getName());
            }
        }
        assertTrue(offenders.isEmpty(), offenders.size() + " nested/local/anonymous classes: " + offenders);
    }
}
