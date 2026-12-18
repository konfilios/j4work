package org.j4work.collections.primitive.stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.stream.BaseStream;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Looks at the JDK's own stream interfaces on the running JDK, so that a method added in a later release is found here
 * too: every public instance method of a primitive stream, those of {@link BaseStream} included, that returns the
 * stream's own type is declared on the enhanced interface with the enhanced type, and every one that returns another
 * primitive stream returns the enhanced type of that one.
 */
class EnhancedStreamCompletenessTest {

    private static final Map<Class<?>, Class<?>> ENHANCED_TYPES = Map.of(
            IntStream.class, EnhancedIntStream.class,
            LongStream.class, EnhancedLongStream.class,
            DoubleStream.class, EnhancedDoubleStream.class);

    private static Stream<Class<?>> jdkTypes() {
        return Stream.of(IntStream.class, LongStream.class, DoubleStream.class);
    }

    @ParameterizedTest
    @MethodSource("jdkTypes")
    void everyMethodThatReturnsAStreamReturnsTheEnhancedType(Class<?> jdkType) throws NoSuchMethodException {
        final Class<?> enhanced = ENHANCED_TYPES.get(jdkType);
        int checked = 0;
        for (final Method method : jdkType.getMethods()) {
            if (Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            final Class<?> expected = expectedReturnType(jdkType, method);
            if (expected == null) {
                continue;
            }
            final Method found = enhanced.getMethod(method.getName(), method.getParameterTypes());
            assertEquals(expected, found.getReturnType(),
                    enhanced.getSimpleName() + " must return " + expected.getSimpleName() + " from " + method);
            checked++;
        }
        assertTrue(checked >= 15, "only " + checked + " methods of " + jdkType.getSimpleName() + " were checked");
    }

    @ParameterizedTest
    @MethodSource("jdkTypes")
    void theEnhancedInterfaceExtendsItsJdkStreamAndDeclaresNoOtherStatic(Class<?> jdkType) {
        final Class<?> enhanced = ENHANCED_TYPES.get(jdkType);
        assertTrue(jdkType.isAssignableFrom(enhanced), enhanced + " does not extend " + jdkType);
        for (final Method method : enhanced.getDeclaredMethods()) {
            if (Modifier.isStatic(method.getModifiers())) {
                assertEquals("of", method.getName(), "unexpected static method " + method);
            }
        }
    }

    @ParameterizedTest
    @MethodSource("jdkTypes")
    void aMethodReturningAnObjectStreamKeepsTheJdkType(Class<?> jdkType) {
        final Class<?> enhanced = ENHANCED_TYPES.get(jdkType);
        for (final String name : new String[] {"boxed", "mapToObj"}) {
            for (final Method method : enhanced.getMethods()) {
                if (method.getName().equals(name)) {
                    assertEquals(Stream.class, method.getReturnType(),
                            name + " of " + enhanced.getSimpleName() + " must keep the JDK's Stream: " + method);
                }
            }
        }
    }

    private static Class<?> expectedReturnType(Class<?> jdkType, Method method) {
        final Class<?> returned = method.getReturnType();
        if (returned == jdkType || returned == BaseStream.class) {
            return ENHANCED_TYPES.get(jdkType);
        }
        return ENHANCED_TYPES.get(returned);
    }
}
