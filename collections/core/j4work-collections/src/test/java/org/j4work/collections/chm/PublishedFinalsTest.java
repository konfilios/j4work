package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * Guards the one rule about {@code final} on the published surface: a class or a method that a user can meet when
 * subclassing a published class is {@code final} only with a reason recorded in {@link #FINALS}. The surface is every
 * final published type, and, for every published type that can be subclassed, every public or protected final method
 * declared by it or by one of its superclasses of this module. A new {@code final} on that surface fails the test until
 * it is listed here with its reason, and a listed entry that no longer exists fails it too.
 */
class PublishedFinalsTest {

    /**
     * Every {@code final} of the published surface with its reason; the key is a class or {@code Class#method()}.
     */
    private static final Map<String, String> FINALS = Map.of(
            "TablePolicy",
            "an immutable configuration value: a subclass could break the immutability",
            "ConcurrentHashMapKeySetView",
            "a permitted subclass of a sealed class, with no constructor a subclass could call",
            "ConcurrentHashTable#startWithDefaultTableSize()",
            "called from constructors: an override would run before the subclass is initialised");

    private static String methodEntry(Method method) {
        final String parameters = Arrays.stream(method.getParameterTypes())
                .map(Class::getSimpleName)
                .collect(Collectors.joining(","));
        return method.getDeclaringClass().getSimpleName() + "#" + method.getName() + "(" + parameters + ")";
    }

    private static boolean isFinalMethodOfTheSurface(Method method) {
        final int modifiers = method.getModifiers();
        return Modifier.isFinal(modifiers)
                && (Modifier.isPublic(modifiers) || Modifier.isProtected(modifiers))
                && !method.isSynthetic()
                && !method.isBridge();
    }

    private static void addFinalMethods(Class<?> type, Set<String> entries) {
        Class<?> current = type;
        while (current != null && current.getPackageName().startsWith(PublishedApi.MODULE_PACKAGE_PREFIX)) {
            for (final Method method : current.getDeclaredMethods()) {
                if (isFinalMethodOfTheSurface(method)) {
                    entries.add(methodEntry(method));
                }
            }
            current = current.getSuperclass();
        }
    }

    private static Set<String> finalsOfTheSurface() {
        final Set<String> entries = new TreeSet<>();
        for (final Class<?> type : PublishedApi.ALL) {
            if (Modifier.isFinal(type.getModifiers())) {
                entries.add(type.getSimpleName());
            } else {
                addFinalMethods(type, entries);
            }
        }
        return entries;
    }

    @Test
    void everyFinalOfThePublishedSurfaceIsListedWithItsReasonAndNothingElseIsFinal() {
        final Set<String> computed = finalsOfTheSurface();
        final Set<String> missing = new TreeSet<>(FINALS.keySet());
        missing.removeAll(computed);
        final Set<String> unlisted = new TreeSet<>(computed);
        unlisted.removeAll(FINALS.keySet());

        assertEquals(new TreeSet<>(FINALS.keySet()), computed,
                "final on the published surface without a recorded reason: " + unlisted
                        + "; listed but no longer final: " + missing);
    }

    @Test
    void everyReasonIsWritten() {
        for (final Map.Entry<String, String> entry : FINALS.entrySet()) {
            assertFalse(entry.getValue().isBlank(), "no reason for " + entry.getKey());
        }
    }
}
