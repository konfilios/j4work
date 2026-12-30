package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Guards the declared members of the twenty-three public bases: the public and protected constructors, methods and
 * fields that a base declares itself are compared, as sorted signature lines, with a committed file per base. Adding,
 * removing or changing one fails the test until the file is changed with it, so that a change of those members that a
 * subclass in another module depends on is made on purpose and reviewed as such. Nullness is part of the contract
 * (a new {@code @Nullable} in a signature is a change of contract), and {@code toGenericString()} leaves out type-use
 * annotations, so each line also carries the annotated return, parameter and field types.
 */
class ExtensionContractTest {

    private static final String CONTRACT_DIRECTORY = "extension-contract";

    // what a line shows for a member without parameters, so that no line ends in a space
    private static final String NO_PARAMETERS = "-";

    @Test
    void declaredContractOfEveryBaseEqualsItsCommittedFile() throws IOException, URISyntaxException {
        final List<String> failures = new ArrayList<>();
        for (final Class<?> base : PublishedApi.BASES) {
            final Path file = contractDirectory().resolve(base.getSimpleName() + ".txt");
            final List<String> expected = Files.readAllLines(file);
            final List<String> actual = declaredContract(base);
            if (!expected.equals(actual)) {
                failures.add(describeMismatch(base, expected, actual));
            }
        }
        assertTrue(failures.isEmpty(), String.join("\n", failures));
    }

    @Test
    void thereIsAContractFileForEveryBaseAndForNothingElse() throws IOException, URISyntaxException {
        final TreeSet<String> expected = new TreeSet<>();
        for (final Class<?> base : PublishedApi.BASES) {
            expected.add(base.getSimpleName() + ".txt");
        }
        final TreeSet<String> actual = new TreeSet<>();
        try (Stream<Path> files = Files.list(contractDirectory())) {
            files.forEach(file -> actual.add(file.getFileName().toString()));
        }
        assertEquals(expected, actual);
    }

    private static Path contractDirectory() throws URISyntaxException {
        final URL directory = ExtensionContractTest.class.getResource(CONTRACT_DIRECTORY);
        assertTrue(directory != null, "the resource directory " + CONTRACT_DIRECTORY + " is missing");
        return Path.of(directory.toURI());
    }

    private static String describeMismatch(
            final Class<?> base, final List<String> expected, final List<String> actual) {
        final List<String> missing = new ArrayList<>(expected);
        missing.removeAll(actual);
        final List<String> added = new ArrayList<>(actual);
        added.removeAll(expected);
        return base.getSimpleName() + ": the declared contract differs from " + CONTRACT_DIRECTORY + "/"
                + base.getSimpleName() + ".txt. A change of this list is a change of the declared members of the base"
                + " and is reviewed as one.\n  missing from the class (in the file):\n" + indented(missing)
                + "\n  added to the class (not in the file):\n" + indented(added)
                + "\n  the declared contract in full:\n" + indented(actual);
    }

    private static String indented(final List<String> lines) {
        if (lines.isEmpty()) {
            return "    -";
        }
        return lines.stream().map(line -> "    " + line).collect(Collectors.joining("\n"));
    }

    private static List<String> declaredContract(final Class<?> base) {
        final TreeSet<String> lines = new TreeSet<>();
        for (final Constructor<?> constructor : base.getDeclaredConstructors()) {
            if (isContract(constructor.getModifiers(), constructor.isSynthetic())) {
                lines.add(constructor.toGenericString() + " | params "
                        + annotatedTypes(constructor.getAnnotatedParameterTypes()));
            }
        }
        for (final Method method : base.getDeclaredMethods()) {
            if (isContract(method.getModifiers(), method.isSynthetic() || method.isBridge())) {
                lines.add(method.toGenericString() + " | returns " + method.getAnnotatedReturnType() + " | params "
                        + annotatedTypes(method.getAnnotatedParameterTypes()));
            }
        }
        for (final Field field : base.getDeclaredFields()) {
            if (isContract(field.getModifiers(), field.isSynthetic())) {
                lines.add(field.toGenericString() + " | type " + field.getAnnotatedType());
            }
        }
        return List.copyOf(lines);
    }

    private static String annotatedTypes(final AnnotatedType[] types) {
        if (types.length == 0) {
            return NO_PARAMETERS;
        }
        return Stream.of(types).map(AnnotatedType::toString).collect(Collectors.joining(", "));
    }

    private static boolean isContract(final int modifiers, final boolean synthetic) {
        return !synthetic && (Modifier.isPublic(modifiers) || Modifier.isProtected(modifiers));
    }
}
