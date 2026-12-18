package org.j4work.function;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntBinaryOperator;
import java.util.function.LongBinaryOperator;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The 30 generated interfaces, named one by one so that a file that is not generated fails here: each is a functional
 * interface with exactly one abstract method of the expected name and erased signature, and only the two same-kind
 * functions have a JDK supertype.
 */
class FunctionalInterfacesTest {

    private static final String PACKAGE = "org.j4work.function.";

    /**
     * What one interface must look like: its name, its one abstract method and that method's erased shape.
     */
    record Expected(String name, String method, Class<?> result, List<Class<?>> parameters) {
    }

    private static Expected consumer(String name, Class<?> key, Class<?> value) {
        return new Expected(name, "accept", void.class, List.of(key, value));
    }

    private static Expected predicate(String name, Class<?> key, Class<?> value) {
        return new Expected(name, "test", boolean.class, List.of(key, value));
    }

    private static Expected function(String name, String method, Class<?> key, Class<?> value) {
        return new Expected(name, method, value, List.of(key, value));
    }

    private static Expected toObject(String name, Class<?> key, Class<?> value) {
        return new Expected(name, "apply", Object.class, List.of(key, value));
    }

    private static Stream<Expected> interfaces() {
        return Stream.of(
                consumer("IntObjectConsumer", int.class, Object.class),
                consumer("IntIntConsumer", int.class, int.class),
                consumer("IntLongConsumer", int.class, long.class),
                consumer("IntDoubleConsumer", int.class, double.class),
                consumer("LongObjectConsumer", long.class, Object.class),
                consumer("LongIntConsumer", long.class, int.class),
                consumer("LongLongConsumer", long.class, long.class),
                consumer("LongDoubleConsumer", long.class, double.class),
                predicate("IntObjectPredicate", int.class, Object.class),
                predicate("IntIntPredicate", int.class, int.class),
                predicate("IntLongPredicate", int.class, long.class),
                predicate("IntDoublePredicate", int.class, double.class),
                predicate("LongObjectPredicate", long.class, Object.class),
                predicate("LongIntPredicate", long.class, int.class),
                predicate("LongLongPredicate", long.class, long.class),
                predicate("LongDoublePredicate", long.class, double.class),
                function("IntObjectToObjectFunction", "apply", int.class, Object.class),
                function("IntIntToIntFunction", "applyAsInt", int.class, int.class),
                function("IntLongToLongFunction", "applyAsLong", int.class, long.class),
                function("IntDoubleToDoubleFunction", "applyAsDouble", int.class, double.class),
                function("LongObjectToObjectFunction", "apply", long.class, Object.class),
                function("LongIntToIntFunction", "applyAsInt", long.class, int.class),
                function("LongLongToLongFunction", "applyAsLong", long.class, long.class),
                function("LongDoubleToDoubleFunction", "applyAsDouble", long.class, double.class),
                toObject("IntIntToObjectFunction", int.class, int.class),
                toObject("IntLongToObjectFunction", int.class, long.class),
                toObject("IntDoubleToObjectFunction", int.class, double.class),
                toObject("LongIntToObjectFunction", long.class, int.class),
                toObject("LongLongToObjectFunction", long.class, long.class),
                toObject("LongDoubleToObjectFunction", long.class, double.class));
    }

    private static Class<?> load(String name) throws ClassNotFoundException {
        return Class.forName(PACKAGE + name);
    }

    private static List<Method> abstractMethods(Class<?> type) {
        return Arrays.stream(type.getMethods()).filter(method -> Modifier.isAbstract(method.getModifiers())).toList();
    }

    @Test
    void thereAreThirtyInterfaces() {
        assertEquals(30, interfaces().count());
        assertEquals(30, interfaces().map(Expected::name).distinct().count());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("interfaces")
    void isAFunctionalInterfaceWithTheExpectedMethod(Expected expected) throws ClassNotFoundException {
        final Class<?> type = load(expected.name());
        assertTrue(type.isInterface(), expected.name() + " is not an interface");
        assertTrue(type.isAnnotationPresent(FunctionalInterface.class),
                expected.name() + " is not annotated @FunctionalInterface");
        final List<Method> abstractMethods = abstractMethods(type);
        assertEquals(1, abstractMethods.size(), expected.name() + " abstract methods: " + abstractMethods);
        final Method method = abstractMethods.get(0);
        assertEquals(expected.method(), method.getName(), expected.name() + " method name");
        assertEquals(expected.parameters(), List.of(method.getParameterTypes()), expected.name() + " parameter types");
        assertEquals(expected.result(), method.getReturnType(), expected.name() + " return type");
        assertEquals(type, method.getDeclaringClass(), expected.name() + " declares its own method");
        assertEquals(0, Arrays.stream(type.getDeclaredMethods()).filter(Method::isDefault).count(),
                expected.name() + " has default methods");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("interfaces")
    void onlyTheSameKindFunctionsHaveAJdkSupertype(Expected expected) throws ClassNotFoundException {
        final Class<?> type = load(expected.name());
        final Class<?>[] supertypes = type.getInterfaces();
        switch (expected.name()) {
            case "IntIntToIntFunction" -> {
                assertArrayEquals(new Class<?>[] {IntBinaryOperator.class}, supertypes);
                assertTrue(IntBinaryOperator.class.isAssignableFrom(type));
                assertFalse(LongBinaryOperator.class.isAssignableFrom(type));
            }
            case "LongLongToLongFunction" -> {
                assertArrayEquals(new Class<?>[] {LongBinaryOperator.class}, supertypes);
                assertTrue(LongBinaryOperator.class.isAssignableFrom(type));
                assertFalse(IntBinaryOperator.class.isAssignableFrom(type));
            }
            default -> assertEquals(0, supertypes.length, expected.name() + " has supertypes " + List.of(supertypes));
        }
    }

    @Test
    void theTwoSameKindFunctionsReachTheJdkTypeByLambda() {
        final IntBinaryOperator asInt = (IntIntToIntFunction) (key, value) -> key + value;
        final LongBinaryOperator asLong = (LongLongToLongFunction) (key, value) -> key * value;
        assertEquals(5, asInt.applyAsInt(2, 3));
        assertEquals(6L, asLong.applyAsLong(2L, 3L));
    }

    @Test
    void thePackageHoldsExactlyTheseInterfacesAndPackageInfo() throws java.io.IOException {
        final java.nio.file.Path directory = java.nio.file.Path.of("src", "main", "java",
                "org", "j4work", "function");
        try (Stream<java.nio.file.Path> files = java.nio.file.Files.list(directory)) {
            final List<String> found = files.map(file -> file.getFileName().toString())
                    .filter(name -> !name.equals("package-info.java")).sorted().toList();
            final List<String> expected = interfaces().map(entry -> entry.name() + ".java").sorted().toList();
            assertEquals(expected, found);
        }
    }
}
