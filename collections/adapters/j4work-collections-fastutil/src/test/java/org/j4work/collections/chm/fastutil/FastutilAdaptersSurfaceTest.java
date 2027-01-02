package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The surface of the twenty-two published adapters: no class of fastutil's implementation appears in a public or
 * protected signature (fastutil's interfaces and abstract types may, as far as an adapter implements them), and the
 * one suppression of the checker for a stored null occurs once, on the method {@code value} of {@code StoredNull}.
 */
class FastutilAdaptersSurfaceTest {

    private static final Pattern FASTUTIL_CLASS = Pattern.compile(
            "it\\.unimi\\.dsi\\.fastutil(\\.[a-z]+)?\\.[A-Z][A-Za-z0-9_$]*");
    private static final String STORED_NULL_SUPPRESSION =
            "@SuppressWarnings(\"NullAway\") // A stored null is returned as the caller's V";
    private static final Path MAIN_SOURCES = Path.of("src", "main", "java");

    private static boolean isVisible(int modifiers) {
        return Modifier.isPublic(modifiers) || Modifier.isProtected(modifiers);
    }

    private static void collectSignatures(Class<?> adapter, List<String> signatures) {
        signatures.add(adapter.getGenericSuperclass().getTypeName());
        for (java.lang.reflect.Type type : adapter.getGenericInterfaces()) {
            signatures.add(type.getTypeName());
        }
        for (Field field : adapter.getDeclaredFields()) {
            if (isVisible(field.getModifiers())) {
                signatures.add(field.getGenericType().getTypeName());
            }
        }
        for (Constructor<?> constructor : adapter.getDeclaredConstructors()) {
            if (isVisible(constructor.getModifiers())) {
                signatures.add(constructor.toGenericString());
            }
        }
        for (Method method : adapter.getMethods()) {
            signatures.add(method.toGenericString());
        }
        for (Method method : adapter.getDeclaredMethods()) {
            if (isVisible(method.getModifiers())) {
                signatures.add(method.toGenericString());
            }
        }
    }

    @Test
    void noClassOfTheFastutilImplementationAppearsInAPublicOrProtectedSignature() throws ClassNotFoundException {
        final List<String> signatures = new ArrayList<>();
        for (final Class<?> adapter : FastutilPublishedApi.ADAPTERS) {
            collectSignatures(adapter, signatures);
        }
        assertTrue(signatures.size() > 500, "the scan saw only " + signatures.size() + " signatures");
        final TreeSet<String> named = new TreeSet<>();
        for (final String signature : signatures) {
            final Matcher matcher = FASTUTIL_CLASS.matcher(signature);
            while (matcher.find()) {
                named.add(matcher.group());
            }
        }
        assertTrue(named.size() > 10, "the scan saw only " + named.size() + " classes of fastutil");
        final List<String> offenders = new ArrayList<>();
        for (final String name : named) {
            final Class<?> type = Class.forName(name, false, getClass().getClassLoader());
            if (!type.isInterface() && !Modifier.isAbstract(type.getModifiers())) {
                offenders.add(name);
            }
        }
        assertEquals(List.of(), offenders);
    }

    @Test
    void theNullAwaySuppressionOccursOnlyOnTheMethodValueOfEachStoredNull() throws IOException {
        final List<String> occurrences = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(MAIN_SOURCES)) {
            for (final Path source : paths.filter(path -> path.toString().endsWith(".java")).toList()) {
                final List<String> lines = Files.readAllLines(source);
                for (int index = 0; index < lines.size(); index++) {
                    if (lines.get(index).contains("@SuppressWarnings(\"NullAway\")")) {
                        occurrences.add(MAIN_SOURCES.relativize(source).toString().replace('\\', '/') + ": "
                                + lines.get(index).trim() + " | " + methodNameAfter(lines, index));
                    }
                }
            }
        }
        final String expected = "org/j4work/collections/%s/fastutil/StoredNull.java: " + STORED_NULL_SUPPRESSION
                + " | value";
        assertEquals(List.of(expected.formatted("chm"), expected.formatted("skiplist")),
                occurrences.stream().sorted().toList());
    }

    private static String methodNameAfter(List<String> lines, int annotationLine) {
        final StringBuilder declaration = new StringBuilder();
        for (int index = annotationLine + 1; index < lines.size(); index++) {
            declaration.append(lines.get(index));
            if (lines.get(index).contains("(")) {
                break;
            }
        }
        final String beforeParenthesis = declaration.substring(0, declaration.indexOf("(")).trim();
        return beforeParenthesis.substring(beforeParenthesis.lastIndexOf(' ') + 1);
    }
}
