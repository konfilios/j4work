package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * Gate: each of the twenty primitive map and set classes (the ten hash collections and the ten skip lists)
 * implements the concurrent interface of its kind, the concurrent sorted interface for a skip list, and every
 * public instance method it has (declared or inherited, except those of {@code Object}) is a method of that
 * interface, apart from the class-only members listed here with one reason each. A public method that the interface
 * does not declare could be called on a variable of the class and on no variable of the interface, which is how an
 * interface comes to promise less than its classes do.
 */
class PrimitiveClassesImplementTheirInterfacesTest {

    private static final String MAP_PACKAGE = "org.j4work.collections.chm.primitive.map.";

    private static final String SET_PACKAGE = "org.j4work.collections.chm.primitive.set.";

    private static final String SKIP_LIST_MAP_PACKAGE = "org.j4work.collections.skiplist.primitive.map.";

    private static final String SKIP_LIST_SET_PACKAGE = "org.j4work.collections.skiplist.primitive.set.";

    private static final String MAP_INTERFACE_PACKAGE = "org.j4work.collections.primitive.map.";

    private static final String SET_INTERFACE_PACKAGE = "org.j4work.collections.primitive.set.";

    private static final List<String> KEYS = List.of("Int", "Long");

    private static final List<String> VALUES = List.of("Object", "Int", "Long", "Double");

    /**
     * The public methods of the classes that no interface declares, each with the reason. A method that is listed
     * here and that no class has fails the test, so that the list cannot outlive its members.
     */
    private static final Map<String, String> CLASS_ONLY = Map.of(
            "policy", "the table policy is a property of the hash table, which an interface of the kind does not "
                    + "describe",
            "mappingCount", "the number of mappings as a long, an estimate of the hash table's size beyond the "
                    + "range of int",
            "elementCount", "the number of elements as a long, an estimate of the hash table's size beyond the "
                    + "range of int");

    @Test
    void everyClassImplementsTheConcurrentInterfaceOfItsKind() throws ClassNotFoundException {
        for (final String[] pair : classesAndInterfaces()) {
            final Class<?> published = Class.forName(pair[0]);
            final Class<?> contract = Class.forName(pair[1]);
            assertTrue(contract.isInterface(), pair[1] + " is an interface");
            assertTrue(contract.isAssignableFrom(published), pair[0] + " implements " + pair[1]);
        }
    }

    @Test
    void everyPublicInstanceMethodOfAClassIsDeclaredByItsInterfaceOrListedAsClassOnly()
            throws ClassNotFoundException {
        final List<String> undeclared = new ArrayList<>();
        for (final String[] pair : classesAndInterfaces()) {
            final Class<?> published = Class.forName(pair[0]);
            final Class<?> contract = Class.forName(pair[1]);
            for (final Method method : publicInstanceMethods(published)) {
                if (!CLASS_ONLY.containsKey(method.getName()) && !declares(contract, method)) {
                    undeclared.add(pair[0] + "." + method.getName());
                }
            }
        }
        assertEquals(List.of(), undeclared, "public methods that the interface of the class does not declare");
    }

    @Test
    void everyClassOnlyMemberIsAMethodOfSomeClass() throws ClassNotFoundException {
        final Set<String> found = new TreeSet<>();
        for (final String[] pair : classesAndInterfaces()) {
            for (final Method method : publicInstanceMethods(Class.forName(pair[0]))) {
                found.add(method.getName());
            }
        }
        for (final String name : CLASS_ONLY.keySet()) {
            assertTrue(found.contains(name), "no class has the class-only member " + name);
        }
    }

    private static List<String[]> classesAndInterfaces() {
        final List<String[]> pairs = new ArrayList<>();
        for (final String key : KEYS) {
            for (final String value : VALUES) {
                pairs.add(new String[] {MAP_PACKAGE + key + value + "ConcurrentHashMap",
                        MAP_INTERFACE_PACKAGE + "Concurrent" + key + value + "Map"});
                pairs.add(new String[] {SKIP_LIST_MAP_PACKAGE + key + value + "ConcurrentSkipListMap",
                        MAP_INTERFACE_PACKAGE + "ConcurrentSorted" + key + value + "Map"});
            }
            pairs.add(new String[] {SET_PACKAGE + key + "ConcurrentHashSet",
                    SET_INTERFACE_PACKAGE + "Concurrent" + key + "Set"});
            pairs.add(new String[] {SKIP_LIST_SET_PACKAGE + key + "ConcurrentSkipListSet",
                    SET_INTERFACE_PACKAGE + "ConcurrentSorted" + key + "Set"});
        }
        return pairs;
    }

    private static List<Method> publicInstanceMethods(Class<?> published) {
        final List<Method> methods = new ArrayList<>();
        for (final Method method : published.getMethods()) {
            final boolean instance = !Modifier.isStatic(method.getModifiers());
            if (instance && !method.isBridge() && !method.isSynthetic() && method.getDeclaringClass() != Object.class) {
                methods.add(method);
            }
        }
        return methods;
    }

    private static boolean declares(Class<?> contract, Method method) {
        try {
            contract.getMethod(method.getName(), method.getParameterTypes());
            return true;
        } catch (NoSuchMethodException noSuchMethod) {
            return false;
        }
    }
}
