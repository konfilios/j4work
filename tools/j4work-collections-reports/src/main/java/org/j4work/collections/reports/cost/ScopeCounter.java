package org.j4work.collections.reports.cost;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Counts one scope from the compiled classes of its module and the source files of its module. Counted: every
 * declared type ({@link ClassFacts#isDeclaredType()}), its declared methods and constructors
 * ({@link MethodFacts#isDeclaredMethod()}, {@link MethodFacts#isDeclaredConstructor()}) and the code lines
 * ({@link SourceLineCounter}) of the {@code .java} files whose package and top-level type the scope covers, leaving out
 * {@code module-info.java} and {@code package-info.java}. Inherited methods are not counted.
 */
public final class ScopeCounter {

    private static final String SOURCE_DIRECTORY = "src/main/java";
    private static final String JAVA_SUFFIX = ".java";
    private static final List<String> DESCRIPTOR_FILES = List.of("module-info", "package-info");

    private ScopeCounter() {
    }

    /**
     * Counts a scope.
     *
     * @param repositoryRoot the root of the repository, to find the source directory of the scope's module
     * @param rule           the scope
     * @param moduleClasses  every class of the scope's module
     */
    public static ScopeCounts count(Path repositoryRoot, ScopeRule rule, List<ClassFacts> moduleClasses) {
        final List<ClassFacts> types = moduleClasses.stream()
                .filter(ClassFacts::isDeclaredType)
                .filter(type -> rule.covers(type.packageName(), type.topLevelName()))
                .toList();
        final List<MethodFacts> methods = types.stream()
                .flatMap(type -> type.methods().stream())
                .filter(MethodFacts::isDeclaredMethod)
                .toList();
        final int constructors = (int) types.stream()
                .flatMap(type -> type.methods().stream())
                .filter(MethodFacts::isDeclaredConstructor)
                .count();
        return new ScopeCounts(rule.id(), types.size(), perVisibility(methods, "public"),
                perVisibility(methods, "protected"), perVisibility(methods, "packagePrivate"),
                perVisibility(methods, "private"), constructors, codeLines(repositoryRoot, rule));
    }

    private static int perVisibility(List<MethodFacts> methods, String visibility) {
        return (int) methods.stream().filter(method -> method.visibility().equals(visibility)).count();
    }

    private static int codeLines(Path repositoryRoot, ScopeRule rule) {
        final Path sourceRoot = repositoryRoot.resolve(rule.module()).resolve(SOURCE_DIRECTORY);
        try (Stream<Path> files = Files.walk(sourceRoot)) {
            return files.filter(file -> isCoveredSource(sourceRoot, file, rule))
                    .mapToInt(SourceLineCounter::count)
                    .sum();
        } catch (IOException exception) {
            throw new UncheckedIOException("cannot walk the source directory " + sourceRoot, exception);
        }
    }

    private static boolean isCoveredSource(Path sourceRoot, Path file, ScopeRule rule) {
        final String name = file.getFileName().toString();
        if (!name.endsWith(JAVA_SUFFIX)) {
            return false;
        }
        final String stem = name.substring(0, name.length() - JAVA_SUFFIX.length());
        if (DESCRIPTOR_FILES.contains(stem)) {
            return false;
        }
        final Path parent = sourceRoot.relativize(file).getParent();
        final String packageName = parent == null ? "" : parent.toString().replace('/', '.');
        return rule.covers(packageName, stem);
    }
}
