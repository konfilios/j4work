package org.j4work.collections.primitive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The twenty interfaces, named one by one so that a file that is not generated fails here: each is an interface in its
 * package, a concurrent interface extends exactly its base and declares no method, no method of any of them is
 * {@code default}, and no signature names a type outside the JDK, the function module, this module and JSpecify.
 */
class PrimitiveInterfacesTest {

    private static final String MAP_PACKAGE = "org.j4work.collections.primitive.map";
    private static final String SET_PACKAGE = "org.j4work.collections.primitive.set";
    private static final List<String> ALLOWED_PREFIXES = List.of("java.", "org.j4work.function.",
            "org.j4work.collections.primitive.", "org.jspecify.");

    private static Stream<String> keys() {
        return Stream.of("Int", "Long");
    }

    private static Stream<String> baseNames() {
        final List<String> names = new ArrayList<>();
        for (final String key : keys().toList()) {
            for (final String value : List.of("Object", "Int", "Long", "Double")) {
                names.add(MAP_PACKAGE + "." + key + value + "Map");
            }
            names.add(SET_PACKAGE + "." + key + "Set");
        }
        return names.stream();
    }

    private static String concurrentName(String baseName) {
        final int dot = baseName.lastIndexOf('.');
        return baseName.substring(0, dot + 1) + "Concurrent" + baseName.substring(dot + 1);
    }

    @ParameterizedTest
    @MethodSource("baseNames")
    void theBaseIsAnInterfaceThatExtendsNothing(String baseName) throws ClassNotFoundException {
        final Class<?> base = Class.forName(baseName);
        assertTrue(base.isInterface(), baseName + " is not an interface");
        assertEquals(List.of(), List.of(base.getInterfaces()), baseName + " extends another interface");
        assertEquals(baseName.substring(0, baseName.lastIndexOf('.')), base.getPackageName());
    }

    @ParameterizedTest
    @MethodSource("baseNames")
    void theConcurrentInterfaceExtendsExactlyItsBaseAndDeclaresNoMethod(String baseName)
            throws ClassNotFoundException {
        final Class<?> base = Class.forName(baseName);
        final Class<?> concurrent = Class.forName(concurrentName(baseName));
        assertTrue(concurrent.isInterface(), concurrent + " is not an interface");
        assertEquals(base.getPackageName(), concurrent.getPackageName());
        assertEquals(List.of(base), List.of(concurrent.getInterfaces()), concurrent + " must extend exactly its base");
        assertEquals(List.of(), List.of(concurrent.getDeclaredMethods()), concurrent + " declares a method");
    }

    @ParameterizedTest
    @MethodSource("baseNames")
    void everyMethodIsAbstractAndNoneIsDefaultOrStatic(String baseName) throws ClassNotFoundException {
        for (final String name : List.of(baseName, concurrentName(baseName))) {
            for (final Method method : Class.forName(name).getMethods()) {
                assertTrue(Modifier.isAbstract(method.getModifiers()) && !method.isDefault(),
                        method + " is not an abstract method");
            }
        }
    }

    @ParameterizedTest
    @MethodSource("baseNames")
    void noSignatureNamesAForeignType(String baseName) throws ClassNotFoundException {
        for (final Method method : Class.forName(baseName).getDeclaredMethods()) {
            final List<Type> types = new ArrayList<>(List.of(method.getGenericParameterTypes()));
            types.add(method.getGenericReturnType());
            types.addAll(List.of(method.getGenericExceptionTypes()));
            for (final Type type : types) {
                assertTrue(isAllowed(type), method + " names a type outside the allowed packages: " + type);
            }
        }
    }

    private static boolean isAllowed(Type type) {
        if (type instanceof Class<?> named) {
            if (named.isArray()) {
                return isAllowed(named.getComponentType());
            }
            return named.isPrimitive() || isAllowedName(named);
        }
        if (type instanceof ParameterizedType parameterized) {
            return isAllowed(parameterized.getRawType()) && allAllowed(parameterized.getActualTypeArguments());
        }
        if (type instanceof GenericArrayType array) {
            return isAllowed(array.getGenericComponentType());
        }
        if (type instanceof WildcardType wildcard) {
            return allAllowed(wildcard.getUpperBounds()) && allAllowed(wildcard.getLowerBounds());
        }
        return type instanceof TypeVariable<?> variable && allAllowed(variable.getBounds());
    }

    private static boolean allAllowed(Type[] types) {
        for (final Type type : types) {
            if (!isAllowed(type)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isAllowedName(Class<?> type) {
        final String name = type.getName();
        return ALLOWED_PREFIXES.stream().anyMatch(name::startsWith);
    }
}
