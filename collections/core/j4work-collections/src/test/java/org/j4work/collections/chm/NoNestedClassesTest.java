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
 * Gate: no class in a package root of this module (see {@code PublishedApi.MODULE_PACKAGE_ROOTS}), or in any package
 * below one (the {@code internal} packages), is nested, local or anonymous.
 *
 * <p>It walks the compiled classes of every package tree on disk (the directory that holds
 * {@link ViewlessConcurrentHashMap}), so a nested type is found even if nothing else references it. The
 * verbatim extraction in {@code org.j4work.collections.reference.chm} (module
 * {@code j4work-collections-chm-reference}) is the reference oracle and is deliberately not scanned.
 */
class NoNestedClassesTest {

    @Test
    void noClassInThePackageIsNested() throws IOException, URISyntaxException, ClassNotFoundException {
        Path classesDir = Path.of(
                ViewlessConcurrentHashMap.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        List<Path> classFiles = new ArrayList<>();
        for (String root : PublishedApi.MODULE_PACKAGE_ROOTS) {
            classFiles.addAll(classFilesOfRoot(classesDir, root));
        }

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

    /**
     * The class files below a package root. A root with no directory or no class file fails the test, so that a root
     * that has lost its classes (or is misspelled) cannot pass unnoticed.
     */
    private static List<Path> classFilesOfRoot(Path classesDir, String root) throws IOException {
        Path packageDir = classesDir.resolve(root.replace('.', '/'));
        assertTrue(Files.isDirectory(packageDir), "the package root " + root + " has no directory " + packageDir);
        List<Path> classFiles;
        try (Stream<Path> files = Files.walk(packageDir)) {
            classFiles = files.filter(p -> p.getFileName().toString().endsWith(".class")).sorted().toList();
        }
        assertTrue(!classFiles.isEmpty(), "the package root " + root + " has no class file below " + packageDir);
        return classFiles;
    }
}
