package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.api.Test;

/**
 * Gate: what reflection reports as the public methods of a published class is declared by a public class of an
 * exported package, and can be reached from outside it.
 *
 * <p>The collections are built on package-private classes. javac puts a bridge method into the public class for every
 * non-final public method it inherits from such a class, and reflection then works; a public method that has no bridge
 * (a {@code public final} method of the package-private class) is reported with a package-private declaring class and
 * cannot be invoked. A public method declared in a public class of a package the module does not export cannot be
 * invoked on the module path either. Both are what this test finds: it reads {@code getMethods()} of each of the
 * twenty-three collections, of {@code TablePolicy} and of the twenty-three bases (a base has no instance to hold, so
 * only its declaring class is judged), and invokes the methods that every hash table has.
 */
class PublishedApiReflectionTest {

    @Test
    void everyPublicMethodIsDeclaredByAPublicClassOfAnExportedPackageAndCanBeAccessed() {
        final List<String> failures = new ArrayList<>();
        for (final Class<?> type : PublishedApi.ALL) {
            final Object instance = PublishedApi.instanceOf(type);
            for (final Method method : type.getMethods()) {
                final Class<?> declaring = method.getDeclaringClass();
                if (declaring == Object.class || method.isDefault() && declaring.getName().startsWith("java.")) {
                    continue;
                }
                final String where = type.getSimpleName() + " has " + method.toGenericString();
                if (!Modifier.isPublic(declaring.getModifiers())) {
                    failures.add(where + ", declared by the non-public class " + declaring.getName());
                } else if (!PublishedApi.EXPORTED_PACKAGES.contains(declaring.getPackageName())) {
                    failures.add(where + ", declared by " + declaring.getName() + " of a package that is not exported");
                } else if (instance != null && !Modifier.isStatic(method.getModifiers())
                        && !declaring.isInstance(instance)) {
                    failures.add(where + ", declared by a class that an instance of " + type.getSimpleName()
                            + " is not an instance of");
                } else if (instance != null
                        && !method.canAccess(Modifier.isStatic(method.getModifiers()) ? null : instance)) {
                    failures.add(where + " cannot be accessed");
                }
            }
        }
        assertEquals(List.of(), failures);
    }

    @Test
    void theMethodsEveryTableHasCanBeInvokedByReflection() throws ReflectiveOperationException {
        for (final Class<?> type : PublishedApi.TABLES) {
            final Object instance = PublishedApi.instanceOf(type);
            assertEquals(TablePolicy.DEFAULT, invoke(type, instance, "policy"), type.getSimpleName() + ".policy()");
            assertEquals(0, invoke(type, instance, "size"), type.getSimpleName() + ".size()");
            assertEquals(Boolean.TRUE, invoke(type, instance, "isEmpty"), type.getSimpleName() + ".isEmpty()");
            invoke(type, instance, "clear");
            assertEquals(0, invoke(type, instance, "size"), type.getSimpleName() + ".size() after clear()");
        }
    }

    @Test
    void theMethodsOfTheKeySetViewCanBeInvokedByReflection() throws ReflectiveOperationException {
        final Class<?> type = ConcurrentHashMapKeySetView.class;
        final Object instance = PublishedApi.instanceOf(type);
        assertEquals(0, invoke(type, instance, "size"), "size()");
        assertEquals(Boolean.TRUE, invoke(type, instance, "isEmpty"), "isEmpty()");
        assertInstanceOf(ConcurrentMap.class, invoke(type, instance, "getMap"), "getMap()");
        invoke(type, instance, "clear");
        assertEquals("[]", invoke(type, instance, "toString"), "toString()");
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
