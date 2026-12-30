package org.j4work.collections.primitive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The twenty sorted interfaces, one parameterised case per kind (two sets, eight maps): a sorted interface is an
 * interface that extends exactly its base; a concurrent sorted interface extends exactly its sorted interface and the
 * concurrent interface of the base and declares nothing but the views ({@code range}, {@code rangeFrom},
 * {@code rangeUpTo}) of its sorted interface, redeclared with the same parameters and its own type as the result; every
 * sorted interface declares all three views; no method is {@code default} or {@code static}, the bridges that the
 * compiler adds for a redeclared view aside; no sorted method redeclares a method of the base or of the concurrent
 * base; every ascending range operation has a descending form with the same parameters; and no signature names a type
 * outside the JDK, the function module, this module and JSpecify.
 */
class SortedPrimitiveInterfacesTest {

    private static final String MAP_PACKAGE = "org.j4work.collections.primitive.map";
    private static final String SET_PACKAGE = "org.j4work.collections.primitive.set";
    private static final List<String> ALLOWED_PREFIXES = List.of("java.", "org.j4work.function.",
            "org.j4work.collections.primitive.", "org.jspecify.");
    private static final String DESCENDING_SUFFIX = "Descending";
    private static final List<String> ASCENDING_OPERATIONS_OF_SET = List.of("forEach", "forEachWhile", "toArray",
            "stream");
    private static final List<String> ASCENDING_OPERATIONS_OF_MAP = List.of("forEach", "forEachWhile", "keysToArray",
            "keyStream");
    private static final List<String> VIEW_METHODS = List.of("range", "rangeFrom", "rangeUpTo");

    private static Stream<String> baseNames() {
        final List<String> names = new ArrayList<>();
        for (final String key : List.of("Int", "Long")) {
            for (final String value : List.of("Object", "Int", "Long", "Double")) {
                names.add(MAP_PACKAGE + "." + key + value + "Map");
            }
            names.add(SET_PACKAGE + "." + key + "Set");
        }
        return names.stream();
    }

    private static String prefixed(String baseName, String prefix) {
        final int dot = baseName.lastIndexOf('.');
        return baseName.substring(0, dot + 1) + prefix + baseName.substring(dot + 1);
    }

    private static Class<?> sortedOf(String baseName) throws ClassNotFoundException {
        return Class.forName(prefixed(baseName, "Sorted"));
    }

    private static Class<?> concurrentSortedOf(String baseName) throws ClassNotFoundException {
        return Class.forName(prefixed(baseName, "ConcurrentSorted"));
    }

    private static String signature(Method method) {
        return method.getName() + Arrays.toString(method.getParameterTypes());
    }

    private static List<String> signaturesOf(Class<?> type) {
        final List<String> signatures = new ArrayList<>();
        for (final Method method : type.getMethods()) {
            signatures.add(signature(method));
        }
        return signatures;
    }

    private static Set<String> viewSignaturesOf(Class<?> sorted) {
        final List<String> signatures = new ArrayList<>();
        for (final Method method : sorted.getDeclaredMethods()) {
            if (VIEW_METHODS.contains(method.getName())) {
                signatures.add(signature(method));
            }
        }
        return Set.copyOf(signatures);
    }

    /**
     * The signatures a concurrent sorted interface declares in its source, each of which must return that interface:
     * the bridges of the compiler are left out.
     */
    private static Set<String> redeclaredSignaturesOf(Class<?> concurrentSorted) {
        final List<String> signatures = new ArrayList<>();
        for (final Method method : concurrentSorted.getDeclaredMethods()) {
            if (!method.isBridge()) {
                assertEquals(concurrentSorted, method.getReturnType(), method + " does not return its interface");
                signatures.add(signature(method));
            }
        }
        return Set.copyOf(signatures);
    }

    @ParameterizedTest
    @MethodSource("baseNames")
    void theSortedInterfaceExtendsExactlyItsBase(String baseName) throws ClassNotFoundException {
        final Class<?> base = Class.forName(baseName);
        final Class<?> sorted = sortedOf(baseName);
        assertTrue(sorted.isInterface(), sorted + " is not an interface");
        assertEquals(base.getPackageName(), sorted.getPackageName());
        assertEquals(List.of(base), List.of(sorted.getInterfaces()), sorted + " must extend exactly its base");
    }

    @ParameterizedTest
    @MethodSource("baseNames")
    void theConcurrentSortedInterfaceExtendsItsSortedAndConcurrentBasesAndDeclaresOnlyTheViews(String baseName)
            throws ClassNotFoundException {
        final Class<?> sorted = sortedOf(baseName);
        final Class<?> concurrentBase = Class.forName(prefixed(baseName, "Concurrent"));
        final Class<?> concurrentSorted = concurrentSortedOf(baseName);
        assertTrue(concurrentSorted.isInterface(), concurrentSorted + " is not an interface");
        assertEquals(sorted.getPackageName(), concurrentSorted.getPackageName());
        assertEquals(2, concurrentSorted.getInterfaces().length);
        assertEquals(Set.of(sorted, concurrentBase), Set.copyOf(List.of(concurrentSorted.getInterfaces())),
                concurrentSorted + " must extend exactly its sorted interface and its concurrent base");
        final Set<String> views = viewSignaturesOf(sorted);
        assertEquals(VIEW_METHODS.size(), views.size(), sorted + " does not declare the three views");
        assertEquals(views, redeclaredSignaturesOf(concurrentSorted),
                concurrentSorted + " must redeclare the views of its sorted interface and declare nothing else");
    }

    @ParameterizedTest
    @MethodSource("baseNames")
    void noMethodIsDefaultOrStatic(String baseName) throws ClassNotFoundException {
        for (final Class<?> type : List.of(sortedOf(baseName), concurrentSortedOf(baseName))) {
            for (final Method method : type.getMethods()) {
                assertTrue(method.isBridge() || Modifier.isAbstract(method.getModifiers()) && !method.isDefault(),
                        method + " is not an abstract method");
            }
            for (final Method method : type.getDeclaredMethods()) {
                assertFalse(Modifier.isStatic(method.getModifiers()), method + " is static");
            }
        }
    }

    @ParameterizedTest
    @MethodSource("baseNames")
    void noSortedMethodRedeclaresAMethodOfTheBaseOrOfTheConcurrentBase(String baseName)
            throws ClassNotFoundException {
        final Class<?> sorted = sortedOf(baseName);
        final List<String> inherited = new ArrayList<>(signaturesOf(Class.forName(baseName)));
        inherited.addAll(signaturesOf(Class.forName(prefixed(baseName, "Concurrent"))));
        for (final Method method : sorted.getDeclaredMethods()) {
            assertFalse(inherited.contains(signature(method)), sorted.getName() + " redeclares " + method);
        }
    }

    @ParameterizedTest
    @MethodSource("baseNames")
    void everyAscendingRangeOperationHasADescendingFormWithTheSameParameters(String baseName)
            throws ClassNotFoundException {
        final Class<?> sorted = sortedOf(baseName);
        final List<String> ascendingNames = baseName.endsWith("Set") ? ASCENDING_OPERATIONS_OF_SET
                : ASCENDING_OPERATIONS_OF_MAP;
        final List<Method> ascending = new ArrayList<>();
        final List<String> descending = new ArrayList<>();
        for (final Method method : sorted.getDeclaredMethods()) {
            if (method.getName().endsWith(DESCENDING_SUFFIX)) {
                descending.add(signature(method));
            } else if (ascendingNames.contains(method.getName()) && method.getParameterCount() > 1) {
                ascending.add(method);
            }
        }
        assertEquals(ascendingNames.size(), ascending.size(), sorted.getName() + " declares the four ranges");
        assertEquals(ascendingNames.size(), descending.size(),
                sorted.getName() + " declares exactly the four descending forms");
        for (final Method method : ascending) {
            final String descendingForm = method.getName() + DESCENDING_SUFFIX
                    + Arrays.toString(method.getParameterTypes());
            assertTrue(descending.contains(descendingForm),
                    sorted.getName() + " declares no " + descendingForm + " for " + method);
        }
    }

    @ParameterizedTest
    @MethodSource("baseNames")
    void noSignatureNamesAForeignType(String baseName) throws ClassNotFoundException {
        for (final Class<?> type : List.of(sortedOf(baseName), concurrentSortedOf(baseName))) {
            for (final Method method : type.getDeclaredMethods()) {
                final List<Type> types = new ArrayList<>(List.of(method.getGenericParameterTypes()));
                types.add(method.getGenericReturnType());
                types.addAll(List.of(method.getGenericExceptionTypes()));
                for (final Type used : types) {
                    assertTrue(isAllowed(used), method + " names a type outside the allowed packages: " + used);
                }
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
