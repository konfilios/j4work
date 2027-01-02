package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Member;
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
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Gate: the surface of the twenty-two published adapters names only types that a consumer can name, each adapter
 * extends a published base of the core module, and the jar holds no public type but the twenty-two adapters.
 *
 * <p>Every public or protected constructor, method and field of an adapter (the ones it declares, and the public ones
 * it inherits as {@code getMethods()} and {@code getFields()} report them) has parameter, return, field and thrown
 * types, and type-variable bounds, that are public, that are not in a package of this module or of the core module
 * that is not published, and that are not a class of fastutil's implementation: fastutil's interfaces and its abstract
 * types are allowed, a class that can be instantiated is not. The direct superclass of each adapter is the published
 * base of the core module that {@link FastutilPublishedApi#BASE_OF} names. The module has no module descriptor, so
 * every public type of its jar is reachable, and the public types of the jar are exactly the twenty-two adapters.
 */
class FastutilPublishedApiSurfaceTest {

    @Test
    void noSignatureOfAnAdapterNamesAHiddenType() {
        final List<String> failures = new ArrayList<>();
        for (final Class<?> type : FastutilPublishedApi.ADAPTERS) {
            for (final Type bound : boundsOf(type.getTypeParameters())) {
                check(type.getSimpleName() + " type parameter", bound, failures);
            }
            for (final Constructor<?> constructor : type.getDeclaredConstructors()) {
                if (isPublicOrProtected(constructor)) {
                    checkExecutable(type, constructor, failures);
                }
            }
            for (final Method method : methodsOf(type)) {
                checkExecutable(type, method, failures);
                check(type.getSimpleName() + " " + method.toGenericString() + " return",
                        method.getGenericReturnType(), failures);
            }
            for (final Field field : fieldsOf(type)) {
                check(type.getSimpleName() + " field " + field.getName(), field.getGenericType(), failures);
            }
        }
        assertEquals(List.of(), failures);
    }

    @Test
    void theDirectSuperclassOfEveryAdapterIsAPublishedBaseOfTheCoreModule() {
        for (final Class<?> type : FastutilPublishedApi.ADAPTERS) {
            final Class<?> expectedBase = FastutilPublishedApi.baseOf(type);
            assertEquals(expectedBase, type.getSuperclass(), type.getName() + " extends " + type.getSuperclass());
            assertTrue(Modifier.isPublic(expectedBase.getModifiers()), expectedBase.getName() + " is public");
            assertTrue(FastutilPublishedApi.CORE_EXPORTED_PACKAGES.contains(expectedBase.getPackageName()),
                    expectedBase.getName() + " is in a package that the core module exports");
        }
        assertEquals(new HashSet<>(FastutilPublishedApi.ADAPTERS), FastutilPublishedApi.BASE_OF.keySet());
    }

    @Test
    void theJarHoldsNoPublicTypeButTheTwentyTwoAdapters() throws IOException, URISyntaxException,
            ClassNotFoundException {
        final Path classesDirectory = Path.of(FastutilPublishedApi.ADAPTERS.get(0).getProtectionDomain()
                .getCodeSource().getLocation().toURI());
        final Set<String> expected = new TreeSet<>();
        for (final Class<?> type : FastutilPublishedApi.ADAPTERS) {
            expected.add(type.getName());
        }
        final Set<String> found = new TreeSet<>();
        try (Stream<Path> files = Files.walk(classesDirectory)) {
            for (final Path file : files.filter(path -> path.toString().endsWith(".class")).sorted().toList()) {
                final String relative = classesDirectory.relativize(file).toString();
                final String name = relative.substring(0, relative.length() - ".class".length()).replace('/', '.');
                if (name.endsWith("package-info")) {
                    continue;
                }
                final Class<?> type = Class.forName(name, false, getClass().getClassLoader());
                if (Modifier.isPublic(type.getModifiers())) {
                    found.add(type.getName());
                }
            }
        }
        assertEquals(22, expected.size());
        assertEquals(expected, found, "the public types of the jar are the twenty-two adapters and nothing else");
    }

    /**
     * The public and protected methods the type declares and the public ones it inherits, bridges included.
     */
    private static List<Method> methodsOf(Class<?> type) {
        final Set<Method> found = new LinkedHashSet<>();
        for (final Method method : type.getDeclaredMethods()) {
            if (isPublicOrProtected(method)) {
                found.add(method);
            }
        }
        found.addAll(List.of(type.getMethods()));
        return List.copyOf(found);
    }

    /**
     * The public and protected fields the type declares and the public ones it inherits.
     */
    private static List<Field> fieldsOf(Class<?> type) {
        final Set<Field> found = new LinkedHashSet<>();
        for (final Field field : type.getDeclaredFields()) {
            if (isPublicOrProtected(field)) {
                found.add(field);
            }
        }
        found.addAll(List.of(type.getFields()));
        return List.copyOf(found);
    }

    private static boolean isPublicOrProtected(Member member) {
        return Modifier.isPublic(member.getModifiers()) || Modifier.isProtected(member.getModifiers());
    }

    private static void checkExecutable(Class<?> type, Executable executable, List<String> failures) {
        final String where = type.getSimpleName() + " " + executable.toGenericString();
        for (final Type parameter : executable.getGenericParameterTypes()) {
            check(where + " parameter", parameter, failures);
        }
        for (final Type thrown : executable.getGenericExceptionTypes()) {
            check(where + " throws", thrown, failures);
        }
        for (final Type bound : boundsOf(executable.getTypeParameters())) {
            check(where + " type parameter", bound, failures);
        }
    }

    private static List<Type> boundsOf(TypeVariable<?>[] variables) {
        final List<Type> bounds = new ArrayList<>();
        for (final TypeVariable<?> variable : variables) {
            bounds.addAll(List.of(variable.getBounds()));
        }
        return bounds;
    }

    private static void check(String where, Type type, List<String> failures) {
        for (final Class<?> named : classesNamedBy(type, new HashSet<>())) {
            if (named.isPrimitive()) {
                continue;
            }
            final String packageName = named.getPackageName();
            if (!Modifier.isPublic(named.getModifiers())) {
                failures.add(where + " names the non-public type " + named.getName());
            } else if (FastutilPublishedApi.isOfTheTwoModules(packageName)
                    && !FastutilPublishedApi.isPublishedByTheTwoModules(packageName)) {
                failures.add(where + " names " + named.getName() + " of a package that is not published");
            } else if (isFastutilImplementation(named)) {
                failures.add(where + " names " + named.getName() + ", a class of fastutil's implementation");
            }
        }
    }

    /**
     * Whether a class of fastutil is one that can be instantiated: its interfaces and abstract types are API, its
     * concrete classes (the open hash maps and sets, the array lists) are implementation.
     */
    private static boolean isFastutilImplementation(Class<?> type) {
        return type.getName().startsWith(FastutilPublishedApi.FASTUTIL_PREFIX) && !type.isInterface()
                && !Modifier.isAbstract(type.getModifiers());
    }

    /**
     * Every class a type names: its raw class, its type arguments, its bounds and its component type.
     */
    private static Set<Class<?>> classesNamedBy(Type type, Set<Type> visited) {
        final Set<Class<?>> named = new LinkedHashSet<>();
        if (!visited.add(type)) {
            return named;
        }
        if (type instanceof Class<?> plain) {
            if (plain.isArray()) {
                named.addAll(classesNamedBy(plain.componentType(), visited));
            } else {
                named.add(plain);
            }
        } else if (type instanceof ParameterizedType parameterized) {
            named.addAll(classesNamedBy(parameterized.getRawType(), visited));
            for (final Type argument : parameterized.getActualTypeArguments()) {
                named.addAll(classesNamedBy(argument, visited));
            }
        } else if (type instanceof GenericArrayType array) {
            named.addAll(classesNamedBy(array.getGenericComponentType(), visited));
        } else if (type instanceof WildcardType wildcard) {
            for (final Type bound : wildcard.getUpperBounds()) {
                named.addAll(classesNamedBy(bound, visited));
            }
            for (final Type bound : wildcard.getLowerBounds()) {
                named.addAll(classesNamedBy(bound, visited));
            }
        } else if (type instanceof TypeVariable<?> variable) {
            for (final Type bound : variable.getBounds()) {
                named.addAll(classesNamedBy(bound, visited));
            }
        }
        return named;
    }
}
