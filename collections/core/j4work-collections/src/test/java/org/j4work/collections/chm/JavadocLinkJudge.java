package org.j4work.collections.chm;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Decides whether a Javadoc tag of a published source may name a type: a published type, or a type of the JDK, of
 * JSpecify or of {@code org.j4work.function}.
 *
 * <p>A name is resolved as written, in {@code java.lang}, and through the non-static imports of the file it stands
 * in (a nested type name is tried with {@code $} for its dots). A type of the same package is not resolved without an
 * import, so a hidden class of the module never passes by being a neighbour.
 */
class JavadocLinkJudge {

    private static final List<String> ALLOWED_PACKAGE_PREFIXES = List.of("java.", "javax.", "org.jspecify.");

    private static final Set<String> ALLOWED_PACKAGES = Set.of("org.j4work.function");

    private static final Set<String> PUBLISHED_NAMES = PublishedApi.ALL.stream()
            .flatMap(type -> Stream.of(type.getName(), type.getSimpleName()))
            .collect(Collectors.toUnmodifiableSet());

    private final List<String> imports;

    JavadocLinkJudge(List<String> imports) {
        this.imports = imports;
    }

    /**
     * Why the name may not be linked, or {@code null} when it may.
     */
    String violationOf(String typeName) {
        if (typeName.isEmpty() || PUBLISHED_NAMES.contains(typeName)) {
            return null;
        }
        final Class<?> type = resolve(typeName);
        if (type == null) {
            return "names no type that the file imports (a hidden type of the module is written as code, not linked)";
        }
        if (isAllowedPackage(type.getPackageName())) {
            return null;
        }
        return "names " + type.getName() + ", which is not published and not of the JDK, JSpecify, function or"
                + " annotations";
    }

    private static boolean isAllowedPackage(String packageName) {
        if (ALLOWED_PACKAGES.contains(packageName)) {
            return true;
        }
        return ALLOWED_PACKAGE_PREFIXES.stream().anyMatch(packageName::startsWith);
    }

    private Class<?> resolve(String typeName) {
        for (final String candidate : candidatesOf(typeName)) {
            final Class<?> type = load(candidate);
            if (type != null) {
                return type;
            }
        }
        return null;
    }

    private List<String> candidatesOf(String typeName) {
        final List<String> candidates = new ArrayList<>();
        candidates.add(typeName);
        candidates.add("java.lang." + typeName);
        final String firstSegment = typeName.split("\\.", 2)[0];
        for (final String imported : imports) {
            if (imported.endsWith(".*")) {
                candidates.add(imported.substring(0, imported.length() - "*".length()) + typeName);
            } else if (imported.endsWith("." + firstSegment)) {
                candidates.add(imported + typeName.substring(firstSegment.length()));
            }
        }
        return candidates;
    }

    private static Class<?> load(String name) {
        String current = name;
        while (true) {
            try {
                return Class.forName(current, false, JavadocLinkJudge.class.getClassLoader());
            } catch (ClassNotFoundException notFound) {
                final int lastDot = current.lastIndexOf('.');
                if (lastDot < 0) {
                    return null;
                }
                current = current.substring(0, lastDot) + "$" + current.substring(lastDot + 1);
            }
        }
    }
}
