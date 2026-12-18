package org.j4work.collections.eclipse.jackson2;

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
 * subclassing {@link J4workCollectionsEclipseModule} is {@code final} only with a reason recorded in {@link #FINALS},
 * and none needs one, so the list is empty. The surface is the class itself when it is final and every public or
 * protected final method declared by it or by a superclass of it in this module; the walk up the superclasses stops
 * at the first class of another module. A new {@code final} fails the test until it is listed here with its reason,
 * and a listed entry that no longer exists fails it too.
 */
class PublishedFinalsTest {

    /**
     * Every {@code final} of the published surface with its reason; the key is a class or {@code Class#method()}.
     */
    private static final Map<String, String> FINALS = Map.of();

    private static final String THIS_MODULE_PREFIX = "org.j4work.collections.eclipse.jackson2";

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

    private static Set<String> finalsOfTheSurface() {
        final Set<String> entries = new TreeSet<>();
        if (Modifier.isFinal(J4workCollectionsEclipseModule.class.getModifiers())) {
            entries.add(J4workCollectionsEclipseModule.class.getSimpleName());
        }
        Class<?> current = J4workCollectionsEclipseModule.class;
        while (current != null && current.getPackageName().startsWith(THIS_MODULE_PREFIX)) {
            for (final Method method : current.getDeclaredMethods()) {
                if (isFinalMethodOfTheSurface(method)) {
                    entries.add(methodEntry(method));
                }
            }
            current = current.getSuperclass();
        }
        return entries;
    }

    @Test
    void everyFinalOfTheSurfaceIsListedWithItsReasonAndNothingElseIsFinal() {
        final Set<String> computed = finalsOfTheSurface();
        final Set<String> missing = new TreeSet<>(FINALS.keySet());
        missing.removeAll(computed);
        final Set<String> unlisted = new TreeSet<>(computed);
        unlisted.removeAll(FINALS.keySet());

        assertEquals(new TreeSet<>(FINALS.keySet()), computed,
                "final on the surface without a recorded reason: " + unlisted + "; listed but no longer final: "
                        + missing);
    }

    @Test
    void everyReasonIsWritten() {
        for (final Map.Entry<String, String> entry : FINALS.entrySet()) {
            assertFalse(entry.getValue().isBlank(), "no reason for " + entry.getKey());
        }
    }
}
