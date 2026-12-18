package org.j4work.collections.chm.generic.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * The shape of the generic base that a binding in another module extends, as {@code PrimitiveMapBasesShapeTest} pins
 * it for the primitive bases: it declares no public instance method, so a binding can declare any signature; every
 * operation is protected; none is abstract; it declares no field, implements no interface and is not serializable.
 * The operations are listed once, in {@link #OPERATIONS}, so that a member added or removed fails the test until the
 * list says so.
 */
class GenericMapBaseShapeTest {

    /**
     * Every protected operation of the base, as {@code name(erased parameter types)}.
     */
    private static final List<String> OPERATIONS = List.of(
            "findEntryValue(Object)",
            "findEntryValue(Object,Object)",
            "containsEntry(Object)",
            "containsEntryValue(Object)",
            "putEntry(Object,Object,boolean)",
            "removeEntry(Object)",
            "removeEntry(Object,Object)",
            "replaceEntry(Object,Object)",
            "replaceEntry(Object,Object,Object)",
            "computeEntryIfAbsent(Object,Function)",
            "computeEntryIfPresent(Object,BiFunction)",
            "computeEntry(Object,BiFunction)",
            "mergeEntry(Object,Object,BiFunction)",
            "entryCount()",
            "longEntryCount()",
            "hasNoEntries()",
            "clearEntries()",
            "forEachEntry(BiConsumer)",
            "newKeyIterator()",
            "newValueIterator()",
            "newEntryIterator()",
            "removeEntriesIf(BiPredicate)",
            "replaceAllEntries(BiFunction)",
            "entriesHashCode()",
            "entriesToString()");

    /**
     * The scratch class of the negative control: a base that breaks every rule the checks below state.
     */
    abstract static class BrokenBase<K, V> extends AbstractConcurrentHashMap<K, V> implements Serializable {
        private int field;

        public int visible() {
            return field;
        }

        abstract void required();
    }

    private static String signature(Method method) {
        return method.getName() + Arrays.stream(method.getParameterTypes()).map(Class::getSimpleName)
                .collect(Collectors.joining(",", "(", ")"));
    }

    /**
     * The rule violations of a class that is meant to be a base: empty for a base, not for the scratch class.
     */
    private static List<String> violations(Class<?> base) {
        final List<String> found = new ArrayList<>();
        for (final Method method : base.getDeclaredMethods()) {
            final int modifiers = method.getModifiers();
            if (method.isSynthetic()) {
                continue;
            }
            if (Modifier.isPublic(modifiers) && !Modifier.isStatic(modifiers)) {
                found.add("public instance method " + signature(method));
            }
            if (Modifier.isAbstract(modifiers)) {
                found.add("abstract method " + signature(method));
            }
        }
        if (base.getDeclaredFields().length != 0) {
            found.add("declares a field");
        }
        if (base.getInterfaces().length != 0 || Serializable.class.isAssignableFrom(base)) {
            found.add("implements an interface");
        }
        return found;
    }

    @Test
    void theBaseBreaksNoRuleOfTheShape() {
        assertEquals(List.of(), violations(AbstractConcurrentHashMap.class));
    }

    @Test
    void theChecksCanFail() {
        final List<String> found = violations(BrokenBase.class);

        assertTrue(found.stream().anyMatch(text -> text.startsWith("public instance method")), found.toString());
        assertTrue(found.stream().anyMatch(text -> text.startsWith("abstract method")), found.toString());
        assertTrue(found.contains("declares a field"), found.toString());
        assertTrue(found.contains("implements an interface"), found.toString());
    }

    @Test
    void theProtectedOperationsAreExactlyTheListedOnes() {
        final List<String> declared = new ArrayList<>();
        for (final Method method : AbstractConcurrentHashMap.class.getDeclaredMethods()) {
            if (Modifier.isProtected(method.getModifiers()) && !method.isSynthetic()) {
                declared.add(signature(method));
            }
        }

        assertEquals(new TreeSet<>(OPERATIONS), new TreeSet<>(declared));
        assertEquals(OPERATIONS.size(), declared.size(), "an operation is declared twice");
    }

    @Test
    void everyDeclaredMethodThatIsNotAnOperationIsPrivate() {
        for (final Method method : AbstractConcurrentHashMap.class.getDeclaredMethods()) {
            if (!Modifier.isProtected(method.getModifiers()) && !method.isSynthetic()) {
                assertTrue(Modifier.isPrivate(method.getModifiers()), method.toGenericString() + " is not private");
            }
        }
    }

    @Test
    void theBaseIsPublicAbstractAndExtendsThePackagePrivateTableClassWithProtectedConstructorsOnly() {
        final Class<?> base = AbstractConcurrentHashMap.class;

        assertTrue(Modifier.isAbstract(base.getModifiers()));
        assertTrue(Modifier.isPublic(base.getModifiers()), "the base is public");
        assertEquals(GenericMapTable.class, base.getSuperclass());
        assertFalse(Modifier.isPublic(base.getSuperclass().getModifiers()), "the table class is public");
        assertEquals(7, base.getDeclaredConstructors().length);
        for (final Constructor<?> constructor : base.getDeclaredConstructors()) {
            assertTrue(Modifier.isProtected(constructor.getModifiers()), constructor.toGenericString());
        }
    }

    @Test
    void theBaseIsNotTheJavaUtilLayerAndTheLayerIsNotFinal() {
        assertNotEquals(AbstractConcurrentHashMap.class, AbstractJavaUtilConcurrentHashMap.class);
        assertFalse(Modifier.isFinal(AbstractJavaUtilConcurrentHashMap.class.getModifiers()));
        assertTrue(Modifier.isPublic(AbstractJavaUtilConcurrentHashMap.class.getModifiers()),
                "the layer is public");
        assertFalse(Serializable.class.isAssignableFrom(AbstractConcurrentHashMap.class));
    }
}
