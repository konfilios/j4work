package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
 * Gate: the surface of the fifty-eight published types (the twenty-three collections and the policy, the twenty-three
 * bases, the class of collectors and the ten cursors) names only types that a consumer can name, and the exported
 * packages hold nothing else that is public.
 *
 * <p>Every public or protected constructor, method and field of a published type (the ones it declares, and the public
 * ones it inherits as {@code getMethods()} and {@code getFields()} report them) has parameter, return, field and
 * thrown types, and type-variable bounds, that are public and are not in a package of this module that the module does
 * not export. The direct superclass of a published type is {@code Object}, another published type or a non-public
 * class of the same package, so that no class of an unexported package is its superclass in the module sense, and the
 * public types of the eight exported packages are exactly those. A base's declared constructors and protected members
 * are in the scope of the first check; what it inherits from the package-private table class and from the table class
 * below it is not. Every public field and method of a published type, inherited ones included, is declared by one of
 * the published types or by a type that is not of this module (the JDK, for example), so that no member of a hidden
 * class of this module is inherited into the surface.
 */
class PublishedApiSurfaceTest {

    @Test
    void noSignatureOfAPublishedTypeNamesAHiddenType() {
        final List<String> failures = new ArrayList<>();
        for (final Class<?> type : PublishedApi.ALL) {
            for (final Type bound : boundsOf(type.getTypeParameters())) {
                check(type.getSimpleName() + " type parameter", bound, failures);
            }
            for (final Constructor<?> constructor : type.getDeclaredConstructors()) {
                if (isPublicOrProtected(constructor)) {
                    checkExecutable(type, constructor, failures);
                }
            }
            for (final Method method : members(type)) {
                checkExecutable(type, method, failures);
                check(method.toGenericString() + " return", method.getGenericReturnType(), failures);
            }
            for (final Field field : fields(type)) {
                check(type.getSimpleName() + " field " + field.getName(), field.getGenericType(), failures);
            }
        }
        assertEquals(List.of(), failures);
    }

    @Test
    void everyPublicFieldAndMethodOfAPublishedTypeIsDeclaredByAPublishedTypeOrOutsideTheModule() {
        final List<String> failures = new ArrayList<>();
        for (final Class<?> type : PublishedApi.ALL) {
            for (final Field field : type.getFields()) {
                checkDeclarer(type, "field " + field.getName(), field.getDeclaringClass(), failures);
            }
            for (final Method method : type.getMethods()) {
                checkDeclarer(type, "method " + method.toGenericString(), method.getDeclaringClass(), failures);
            }
        }
        assertEquals(List.of(), failures);
    }

    @Test
    void theDirectSuperclassOfAPublishedTypeIsObjectAPublishedTypeOrANonPublicClassOfTheSamePackage() {
        for (final Class<?> type : PublishedApi.ALL) {
            final Class<?> superclass = type.getSuperclass();
            final boolean ok = superclass == Object.class
                    || !PublishedApi.isPackageOfThisModule(superclass.getPackageName())
                    || PublishedApi.ALL.contains(superclass)
                    || !Modifier.isPublic(superclass.getModifiers())
                            && superclass.getPackageName().equals(type.getPackageName());
            assertTrue(ok, type.getName() + " extends " + superclass.getName());
        }
    }

    @Test
    void theExportedPackagesHoldExactlyThePublishedTypes() throws IOException, URISyntaxException,
            ClassNotFoundException {
        final Path classesDir = Path.of(PublishedApi.COLLECTIONS.get(0).getProtectionDomain().getCodeSource()
                .getLocation().toURI());
        final Set<String> expected = new TreeSet<>();
        for (final Class<?> type : PublishedApi.ALL) {
            expected.add(type.getName());
        }
        final Set<String> found = new TreeSet<>();
        for (final String packageName : PublishedApi.EXPORTED_PACKAGES) {
            final Path directory = classesDir.resolve(packageName.replace('.', '/'));
            assertTrue(Files.isDirectory(directory), "no directory " + directory);
            try (Stream<Path> files = Files.list(directory)) {
                for (final Path file : files.filter(path -> path.getFileName().toString().endsWith(".class"))
                        .sorted().toList()) {
                    final String simpleName = file.getFileName().toString().replaceAll("\\.class$", "");
                    if (simpleName.equals("package-info")) {
                        continue;
                    }
                    final Class<?> type = Class.forName(packageName + "." + simpleName, false,
                            getClass().getClassLoader());
                    if (Modifier.isPublic(type.getModifiers())) {
                        found.add(type.getName());
                    }
                }
            }
        }
        assertEquals(58, expected.size());
        assertEquals(expected, found,
                "the public types of the exported packages are the published API and nothing else");
    }

    @Test
    void theCountOfThePublishedTypesIsCollectionsThePolicyTheBasesTheCollectorsAndTheCursors() {
        assertEquals(23, PublishedApi.COLLECTIONS.size());
        assertEquals(23, PublishedApi.BASES.size());
        assertEquals(1, PublishedApi.FACTORIES.size());
        assertEquals(10, PublishedApi.CURSORS.size());
        assertEquals(58, PublishedApi.ALL.size());
        assertEquals(58, new HashSet<>(PublishedApi.ALL).size());
        assertTrue(PublishedApi.ALL.containsAll(PublishedApi.COLLECTIONS));
        assertFalse(PublishedApi.COLLECTIONS.contains(TablePolicy.class));
    }

    /**
     * The public and protected methods the type declares and the public ones it inherits, bridges included.
     */
    private static List<Method> members(Class<?> type) {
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
    private static List<Field> fields(Class<?> type) {
        final Set<Field> found = new LinkedHashSet<>();
        for (final Field field : type.getDeclaredFields()) {
            if (isPublicOrProtected(field)) {
                found.add(field);
            }
        }
        found.addAll(List.of(type.getFields()));
        return List.copyOf(found);
    }

    private static void checkDeclarer(Class<?> type, String member, Class<?> declarer, List<String> failures) {
        final boolean ofThisModule = PublishedApi.isPackageOfThisModule(declarer.getPackageName());
        if (ofThisModule && !PublishedApi.ALL.contains(declarer)) {
            failures.add(type.getName() + " has the " + member + " declared by " + declarer.getName()
                    + ", which is neither a published type nor outside this module");
        }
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
            if (!Modifier.isPublic(named.getModifiers())) {
                failures.add(where + " names the non-public type " + named.getName());
            } else if (PublishedApi.isPackageOfThisModule(named.getPackageName())
                    && !PublishedApi.EXPORTED_PACKAGES.contains(named.getPackageName())) {
                failures.add(where + " names " + named.getName() + " of a package that is not exported");
            }
        }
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
