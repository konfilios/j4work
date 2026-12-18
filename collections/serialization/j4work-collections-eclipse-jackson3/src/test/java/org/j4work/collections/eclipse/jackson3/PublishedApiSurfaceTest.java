package org.j4work.collections.eclipse.jackson3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * Gate: the published surface of this module is the one class {@link J4workCollectionsEclipseModule}; every public
 * method of it can be reached by reflection; and no signature of it names a type that a consumer cannot name.
 *
 * <p>The public types of the compiled classes are exactly {@code J4workCollectionsEclipseModule}; the serializers,
 * deserializers, providers and the key helper are package-private. Every public or protected constructor, method and
 * field of the class (the ones it declares, and the public ones it inherits as {@code getMethods()} and
 * {@code getFields()} report them) has parameter, return, field and thrown types, and type-variable bounds, that are
 * public and, where they belong to this library, are in the one exported package of this module. Types of Jackson and
 * of the JDK are allowed.
 */
class PublishedApiSurfaceTest {

    private static final String EXPORTED_PACKAGE = "org.j4work.collections.eclipse.jackson3";

    private static final String LIBRARY_PREFIX = "org.j4work.collections";

    @Test
    void theExportedPackageHoldsExactlyTheModuleClass() {
        final Set<String> found = new TreeSet<>();
        for (final Class<?> type : MainClasses.all()) {
            if (Modifier.isPublic(type.getModifiers())) {
                found.add(type.getName());
            }
        }
        assertEquals(Set.of(J4workCollectionsEclipseModule.class.getName()), found,
                "the public types of the module are the module class and nothing else");
        assertEquals(EXPORTED_PACKAGE, J4workCollectionsEclipseModule.class.getPackageName());
    }

    @Test
    void everyPublicMethodCanBeReachedByReflection() {
        final J4workCollectionsEclipseModule module = new J4workCollectionsEclipseModule();
        for (final Method method : J4workCollectionsEclipseModule.class.getMethods()) {
            assertTrue(method.canAccess(module), method.toGenericString() + " cannot be reached by reflection");
        }
        for (final Constructor<?> constructor : J4workCollectionsEclipseModule.class.getConstructors()) {
            assertTrue(Modifier.isPublic(constructor.getDeclaringClass().getModifiers()),
                    constructor.toGenericString() + " is declared by a non-public class");
        }
    }

    @Test
    void noSignatureOfTheModuleClassNamesAHiddenType() {
        final Class<?> type = J4workCollectionsEclipseModule.class;
        final List<String> failures = new ArrayList<>();
        for (final Type bound : boundsOf(type.getTypeParameters())) {
            check(type.getSimpleName() + " type parameter", bound, failures);
        }
        check(type.getSimpleName() + " superclass", type.getGenericSuperclass(), failures);
        for (final Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (isPublicOrProtected(constructor)) {
                checkExecutable(constructor, failures);
            }
        }
        for (final Method method : methodsOf(type)) {
            checkExecutable(method, failures);
            check(method.toGenericString() + " return", method.getGenericReturnType(), failures);
        }
        for (final Field field : fieldsOf(type)) {
            check("field " + field.getName(), field.getGenericType(), failures);
        }
        assertEquals(List.of(), failures);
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

    private static void checkExecutable(Executable executable, List<String> failures) {
        final String where = executable.toGenericString();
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
            } else if (named.getName().startsWith(LIBRARY_PREFIX) && !named.getPackageName().equals(EXPORTED_PACKAGE)) {
                failures.add(where + " names " + named.getName() + " of a package of this library that this module"
                        + " does not export");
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
