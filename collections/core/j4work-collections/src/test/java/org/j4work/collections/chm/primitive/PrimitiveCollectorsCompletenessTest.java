package org.j4work.collections.chm.primitive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BinaryOperator;
import java.util.function.DoubleBinaryOperator;
import java.util.function.Function;
import java.util.function.IntBinaryOperator;
import java.util.function.IntFunction;
import java.util.function.IntToDoubleFunction;
import java.util.function.IntToLongFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.LongBinaryOperator;
import java.util.function.LongFunction;
import java.util.function.LongToDoubleFunction;
import java.util.function.LongToIntFunction;
import java.util.function.LongUnaryOperator;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.stream.Collector;
import org.j4work.collections.primitive.map.ConcurrentIntDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentIntIntMap;
import org.j4work.collections.primitive.map.ConcurrentIntLongMap;
import org.j4work.collections.primitive.map.ConcurrentIntObjectMap;
import org.j4work.collections.primitive.map.ConcurrentLongDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentLongIntMap;
import org.j4work.collections.primitive.map.ConcurrentLongLongMap;
import org.j4work.collections.primitive.map.ConcurrentLongObjectMap;
import org.j4work.collections.primitive.set.ConcurrentIntSet;
import org.j4work.collections.primitive.set.ConcurrentLongSet;
import org.j4work.collections.primitive.stream.IntCollector;
import org.j4work.collections.primitive.stream.LongCollector;
import org.junit.jupiter.api.Test;

/**
 * Gate: {@link PrimitiveCollectors} is complete. The class is hand-written, so this test holds it to the list of what
 * it must declare: for each of the eight kinds of map the two factories of an object stream and the factory of the
 * enhanced stream, for each of the two sets both forms, each with the declared result type, every factory public and
 * static, no other public method, and no public constructor.
 */
class PrimitiveCollectorsCompletenessTest {

    private static final int FACTORY_COUNT = 28;

    private static final int ENHANCED_STREAM_FACTORY_COUNT = 10;

    /**
     * One row per kind of map: the name of its factories, the function of the key, the function of the value and the
     * merge function of the object-stream forms, the function of the element-keyed form, the declared result type and
     * the collector type of the enhanced stream.
     */
    private static final Object[][] MAPS = {
        {"toIntObjectMap", ToIntFunction.class, Function.class, BinaryOperator.class, IntFunction.class,
            ConcurrentIntObjectMap.class, IntCollector.class},
        {"toIntIntMap", ToIntFunction.class, ToIntFunction.class, IntBinaryOperator.class, IntUnaryOperator.class,
            ConcurrentIntIntMap.class, IntCollector.class},
        {"toIntLongMap", ToIntFunction.class, ToLongFunction.class, LongBinaryOperator.class, IntToLongFunction.class,
            ConcurrentIntLongMap.class, IntCollector.class},
        {"toIntDoubleMap", ToIntFunction.class, ToDoubleFunction.class, DoubleBinaryOperator.class,
            IntToDoubleFunction.class, ConcurrentIntDoubleMap.class, IntCollector.class},
        {"toLongObjectMap", ToLongFunction.class, Function.class, BinaryOperator.class, LongFunction.class,
            ConcurrentLongObjectMap.class, LongCollector.class},
        {"toLongIntMap", ToLongFunction.class, ToIntFunction.class, IntBinaryOperator.class, LongToIntFunction.class,
            ConcurrentLongIntMap.class, LongCollector.class},
        {"toLongLongMap", ToLongFunction.class, ToLongFunction.class, LongBinaryOperator.class,
            LongUnaryOperator.class, ConcurrentLongLongMap.class, LongCollector.class},
        {"toLongDoubleMap", ToLongFunction.class, ToDoubleFunction.class, DoubleBinaryOperator.class,
            LongToDoubleFunction.class, ConcurrentLongDoubleMap.class, LongCollector.class}};

    /**
     * One row per kind of set: the name, the function of the element, the declared result type and the collector type
     * of the enhanced stream.
     */
    private static final Object[][] SETS = {
        {"toIntSet", ToIntFunction.class, ConcurrentIntSet.class, IntCollector.class},
        {"toLongSet", ToLongFunction.class, ConcurrentLongSet.class, LongCollector.class}};

    @Test
    void everyKindOfMapHasTheTwoObjectStreamFactoriesWithTheDeclaredResultType() throws NoSuchMethodException {
        for (final Object[] row : MAPS) {
            final String name = (String) row[0];
            final Class<?> result = (Class<?>) row[5];
            final Method plain = PrimitiveCollectors.class.getMethod(name, (Class<?>) row[1], (Class<?>) row[2]);
            final Method merging = PrimitiveCollectors.class.getMethod(name, (Class<?>) row[1], (Class<?>) row[2],
                    (Class<?>) row[3]);
            assertObjectStreamFactory(plain, result);
            assertObjectStreamFactory(merging, result);
        }
    }

    @Test
    void everyKindOfMapHasTheFactoryOfTheEnhancedStreamWithTheDeclaredResultType() throws NoSuchMethodException {
        for (final Object[] row : MAPS) {
            final Method keyed = PrimitiveCollectors.class.getMethod((String) row[0], (Class<?>) row[4]);
            assertEnhancedStreamFactory(keyed, (Class<?>) row[5], (Class<?>) row[6]);
        }
    }

    @Test
    void bothSetsHaveTheirFactoryInBothForms() throws NoSuchMethodException {
        for (final Object[] row : SETS) {
            final String name = (String) row[0];
            assertObjectStreamFactory(PrimitiveCollectors.class.getMethod(name, (Class<?>) row[1]),
                    (Class<?>) row[2]);
            assertEnhancedStreamFactory(PrimitiveCollectors.class.getMethod(name), (Class<?>) row[2],
                    (Class<?>) row[3]);
        }
    }

    @Test
    void theClassDeclaresNoPublicMethodBesidesTheTwentyEightFactories() {
        final List<String> publicMethods = new ArrayList<>();
        for (final Method method : PrimitiveCollectors.class.getDeclaredMethods()) {
            if (Modifier.isPublic(method.getModifiers())) {
                publicMethods.add(method.toGenericString());
            }
        }
        assertEquals(FACTORY_COUNT, publicMethods.size(), "the public methods: " + publicMethods);
    }

    @Test
    void everyFactoryIsPublicAndStatic() {
        for (final Method method : PrimitiveCollectors.class.getDeclaredMethods()) {
            if (method.getName().startsWith("to")) {
                final int modifiers = method.getModifiers();
                assertTrue(Modifier.isPublic(modifiers) && Modifier.isStatic(modifiers),
                        method.toGenericString() + " is not public static");
            }
        }
    }

    @Test
    void everyFactoryOfAnEnhancedStreamReportsConcurrent() throws ReflectiveOperationException {
        int checked = 0;
        for (final Method method : PrimitiveCollectors.class.getDeclaredMethods()) {
            final Class<?> returned = method.getReturnType();
            if (Modifier.isPublic(method.getModifiers())
                    && (returned == IntCollector.class || returned == LongCollector.class)) {
                final Object collector = method.invoke(null, doNothingArgumentsOf(method));
                assertTrue(isConcurrent(collector), method.toGenericString() + " is not concurrent");
                checked++;
            }
        }
        assertEquals(ENHANCED_STREAM_FACTORY_COUNT, checked, "the factories of an enhanced stream that were checked");
    }

    @Test
    void theClassHasNoPublicConstructor() {
        assertEquals(0, PrimitiveCollectors.class.getConstructors().length,
                "the public constructors: " + Arrays.toString(PrimitiveCollectors.class.getConstructors()));
    }

    private static Object[] doNothingArgumentsOf(Method factory) {
        final Class<?>[] types = factory.getParameterTypes();
        final Object[] arguments = new Object[types.length];
        for (int index = 0; index < types.length; index++) {
            arguments[index] = Proxy.newProxyInstance(types[index].getClassLoader(), new Class<?>[] {types[index]},
                    (proxy, method, methodArguments) -> null);
        }
        return arguments;
    }

    private static boolean isConcurrent(Object collector) {
        if (collector instanceof IntCollector<?> intCollector) {
            return intCollector.concurrent();
        }
        return ((LongCollector<?>) collector).concurrent();
    }

    private static void assertObjectStreamFactory(Method factory, Class<?> result) {
        assertPublicStatic(factory);
        final Type[] arguments = typeArgumentsOf(factory, Collector.class);
        assertEquals(result, rawClassOf(arguments[2]), factory.toGenericString() + " collects into the wrong type");
    }

    private static void assertEnhancedStreamFactory(Method factory, Class<?> result, Class<?> collector) {
        assertPublicStatic(factory);
        final Type[] arguments = typeArgumentsOf(factory, collector);
        assertEquals(result, rawClassOf(arguments[0]), factory.toGenericString() + " collects into the wrong type");
    }

    private static void assertPublicStatic(Method factory) {
        final int modifiers = factory.getModifiers();
        assertTrue(Modifier.isPublic(modifiers) && Modifier.isStatic(modifiers),
                factory.toGenericString() + " is not public static");
    }

    private static Type[] typeArgumentsOf(Method factory, Class<?> expectedReturnType) {
        final Type returned = factory.getGenericReturnType();
        assertTrue(returned instanceof ParameterizedType,
                factory.toGenericString() + " does not return a parameterized type");
        final ParameterizedType parameterized = (ParameterizedType) returned;
        assertEquals(expectedReturnType, parameterized.getRawType(),
                factory.toGenericString() + " returns the wrong type of collector");
        return parameterized.getActualTypeArguments();
    }

    private static Class<?> rawClassOf(Type type) {
        if (type instanceof ParameterizedType parameterized) {
            return (Class<?>) parameterized.getRawType();
        }
        return (Class<?>) type;
    }
}
