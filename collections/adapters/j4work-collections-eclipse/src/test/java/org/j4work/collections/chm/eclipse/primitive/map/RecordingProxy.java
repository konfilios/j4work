package org.j4work.collections.chm.eclipse.primitive.map;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiFunction;

/**
 * A proxy of an interface that forwards every call to a target and records the signature of each method called, so
 * that a test can name the methods of an interface that none of its actions ever called.
 */
public final class RecordingProxy {

    private static final Set<String> OBJECT_METHODS = Set.of("equals(Object)", "hashCode()", "toString()");

    private RecordingProxy() {
    }

    /**
     * The name of a method and the simple names of its parameter types, for example {@code put(int,int)}.
     */
    public static String signature(Method method) {
        final List<String> types = new ArrayList<>();
        for (Class<?> type : method.getParameterTypes()) {
            types.add(type.getSimpleName());
        }
        return method.getName() + "(" + String.join(",", types) + ")";
    }

    /**
     * The signatures of every public instance method of the interface and its super-interfaces, defaults included,
     * without {@code equals}, {@code hashCode} and {@code toString}.
     */
    public static Set<String> interfaceSignatures(Class<?> type) {
        final Set<String> signatures = new TreeSet<>();
        for (Method method : type.getMethods()) {
            if (!Modifier.isStatic(method.getModifiers())) {
                signatures.add(signature(method));
            }
        }
        signatures.removeAll(OBJECT_METHODS);
        return signatures;
    }

    /**
     * Returns the target as the interface, recording each call into {@code recorded}; {@code resultMapper} gets the
     * method and its result and returns what the caller of the proxy receives.
     */
    public static <T> T recording(
            Class<T> type, Object target, Set<String> recorded, BiFunction<Method, Object, Object> resultMapper) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
                (proxy, method, arguments) -> {
                    recorded.add(signature(method));
                    try {
                        return resultMapper.apply(method, method.invoke(target, arguments));
                    } catch (InvocationTargetException failure) {
                        throw failure.getCause();
                    }
                }));
    }

    /**
     * Returns the target as the interface, recording each call into {@code recorded}, results unchanged.
     */
    public static <T> T recording(Class<T> type, Object target, Set<String> recorded) {
        return recording(type, target, recorded, (method, result) -> result);
    }
}
