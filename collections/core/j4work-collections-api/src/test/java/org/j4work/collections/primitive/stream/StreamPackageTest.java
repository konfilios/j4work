package org.j4work.collections.primitive.stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The stream package holds exactly six public types, the enhanced streams and the collector interfaces of int, long
 * and double; every other type in it is hidden, and no signature of a public type names a type that is neither the
 * JDK's, this package's public one, nor JSpecify's.
 */
class StreamPackageTest {

    private static final String PACKAGE_NAME = "org.j4work.collections.primitive.stream";
    private static final List<String> ALLOWED_PREFIXES = List.of("java.", "org.jspecify.");
    private static final List<String> PUBLIC_TYPES = List.of("DoubleCollector", "EnhancedDoubleStream",
            "EnhancedIntStream", "EnhancedLongStream", "IntCollector", "LongCollector");

    private static Stream<String> publicTypes() {
        return PUBLIC_TYPES.stream();
    }

    @Test
    void thePackageHoldsExactlyTheSixPublicTypes() throws IOException, URISyntaxException {
        final Path directory = Path.of(EnhancedIntStream.class.getProtectionDomain().getCodeSource().getLocation()
                .toURI()).resolve(PACKAGE_NAME.replace('.', '/'));
        final TreeSet<String> publicFound = new TreeSet<>();
        try (Stream<Path> files = Files.list(directory)) {
            for (final Path file : files.filter(path -> path.toString().endsWith(".class")).toList()) {
                final String simpleName = file.getFileName().toString().replace(".class", "");
                if (Modifier.isPublic(loadClass(simpleName).getModifiers())) {
                    publicFound.add(simpleName);
                }
            }
        }
        assertEquals(new TreeSet<>(PUBLIC_TYPES), publicFound);
    }

    @ParameterizedTest
    @MethodSource("publicTypes")
    void theTypeIsAnInterface(String simpleName) {
        assertTrue(loadClass(simpleName).isInterface(), simpleName + " is not an interface");
    }

    @ParameterizedTest
    @MethodSource("publicTypes")
    void noSignatureNamesAForeignOrHiddenType(String simpleName) {
        for (final Method method : loadClass(simpleName).getDeclaredMethods()) {
            final List<Type> types = new ArrayList<>(List.of(method.getGenericParameterTypes()));
            types.add(method.getGenericReturnType());
            types.addAll(List.of(method.getGenericExceptionTypes()));
            for (final Type type : types) {
                assertTrue(isAllowed(type), method + " names a type that is not allowed: " + type);
            }
        }
    }

    private static Class<?> loadClass(String simpleName) {
        try {
            return Class.forName(PACKAGE_NAME + "." + simpleName);
        } catch (ClassNotFoundException failure) {
            throw new AssertionError("no class " + simpleName, failure);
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
        if (name.startsWith(PACKAGE_NAME + ".")) {
            return Modifier.isPublic(type.getModifiers());
        }
        return ALLOWED_PREFIXES.stream().anyMatch(name::startsWith);
    }
}
