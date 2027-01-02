package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * Gate: what reflection reports as the public methods of an adapter is declared by a public class of an exported
 * package of this module or of the core module, or by a type outside both modules, and can be reached from outside.
 *
 * <p>The adapters are built on package-private and public classes of the core module. javac puts a bridge method into
 * the public class for every non-final public method it inherits from a package-private class, and reflection then
 * works; a public method without a bridge is reported with a non-public declaring class and cannot be invoked, and a
 * public method declared in a public class of a package that is not exported cannot be invoked on the module path.
 * This test reads {@code getMethods()} of each of the twenty-two adapters, judges the declaring class of every method,
 * and invokes the methods that every adapter has.
 */
class FastutilPublishedApiReflectionTest {

    @Test
    void everyPublicMethodIsDeclaredByAPublicClassOfAnExportedPackageOrOutsideTheTwoModules() {
        final List<String> failures = new ArrayList<>();
        for (final Class<?> type : FastutilPublishedApi.ADAPTERS) {
            final Object instance = FastutilPublishedApi.instanceOf(type);
            for (final Method method : type.getMethods()) {
                final Class<?> declaring = method.getDeclaringClass();
                if (declaring == Object.class) {
                    continue;
                }
                final String where = type.getSimpleName() + " has " + method.toGenericString();
                final boolean isStatic = Modifier.isStatic(method.getModifiers());
                if (!Modifier.isPublic(declaring.getModifiers())) {
                    failures.add(where + ", declared by the non-public class " + declaring.getName());
                } else if (FastutilPublishedApi.isOfTheTwoModules(declaring.getPackageName())
                        && !FastutilPublishedApi.isPublishedByTheTwoModules(declaring.getPackageName())) {
                    failures.add(where + ", declared by " + declaring.getName() + " of a package that is not exported");
                } else if (!isStatic && !declaring.isInstance(instance)) {
                    failures.add(where + ", declared by a class that an instance of " + type.getSimpleName()
                            + " is not an instance of");
                } else if (!method.canAccess(isStatic ? null : instance)) {
                    failures.add(where + " cannot be accessed");
                }
            }
        }
        assertEquals(List.of(), failures);
    }

    @Test
    void theMethodsEveryAdapterHasCanBeInvokedByReflection() throws ReflectiveOperationException {
        for (final Class<?> type : FastutilPublishedApi.ADAPTERS) {
            final Object instance = FastutilPublishedApi.instanceOf(type);
            final String name = type.getSimpleName();
            assertEquals(0, invoke(type, instance, "size"), name + ".size()");
            assertEquals(Boolean.TRUE, invoke(type, instance, "isEmpty"), name + ".isEmpty()");
            assertNotNull(invoke(type, instance, "toString"), name + ".toString()");
            assertEquals(invoke(type, instance, "hashCode"), instance.hashCode(), name + ".hashCode()");
            if (!FastutilPublishedApi.SKIP_LIST_ADAPTERS.contains(type)) {
                assertEquals(TablePolicy.DEFAULT, invoke(type, instance, "policy"), name + ".policy()");
            }
        }
    }

    private static Object invoke(Class<?> type, Object instance, String name) throws ReflectiveOperationException {
        final Method method = type.getMethod(name);
        try {
            return method.invoke(instance);
        } catch (InvocationTargetException failure) {
            throw new AssertionError(type.getSimpleName() + "." + name + "() threw " + failure.getCause(), failure);
        }
    }
}
