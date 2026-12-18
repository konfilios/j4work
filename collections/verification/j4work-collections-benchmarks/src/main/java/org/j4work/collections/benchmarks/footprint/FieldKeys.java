package org.j4work.collections.benchmarks.footprint;

import java.util.regex.Pattern;

/**
 * The key by which a narrowing rule names a field: the declaring class without its package, then the field name.
 */
final class FieldKeys {

    private static final Pattern DOT = Pattern.compile("\\.");

    private FieldKeys() {
    }

    /**
     * {@code java.util.HashMap$Node} and {@code hash} give {@code HashMap.Node.hash}.
     */
    static String keyOf(String declaringClassName, String field) {
        final String[] parts = DOT.split(declaringClassName.replace('$', '.'));
        int first = 0;
        while (first < parts.length - 1 && Character.isLowerCase(parts[first].charAt(0))) {
            first++;
        }
        final StringBuilder key = new StringBuilder();
        for (int index = first; index < parts.length; index++) {
            key.append(parts[index]).append('.');
        }
        return key.append(field).toString();
    }
}
