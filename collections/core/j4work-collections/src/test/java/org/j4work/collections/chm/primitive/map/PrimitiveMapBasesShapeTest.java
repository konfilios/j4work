package org.j4work.collections.chm.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The shape of the eight bases that a binding extends: they are public and abstract, and extend
 * the package-private table class of their package; they declare no public instance method but {@code policy()}, which
 * publishes the table policy of the binding, so a binding can declare any other signature; every operation is
 * protected; none is abstract; and each binding extends its base and adds no field.
 */
class PrimitiveMapBasesShapeTest {

    private static final List<Class<?>> BASES = List.of(
            AbstractIntObjectConcurrentHashMap.class, AbstractIntIntConcurrentHashMap.class,
            AbstractIntLongConcurrentHashMap.class, AbstractIntDoubleConcurrentHashMap.class,
            AbstractLongObjectConcurrentHashMap.class, AbstractLongIntConcurrentHashMap.class,
            AbstractLongLongConcurrentHashMap.class, AbstractLongDoubleConcurrentHashMap.class);

    private static final List<Class<?>> BINDINGS = List.of(
            IntObjectConcurrentHashMap.class, IntIntConcurrentHashMap.class, IntLongConcurrentHashMap.class,
            IntDoubleConcurrentHashMap.class, LongObjectConcurrentHashMap.class, LongIntConcurrentHashMap.class,
            LongLongConcurrentHashMap.class, LongDoubleConcurrentHashMap.class);

    /**
     * The methods a class declares that a caller can see: public, not static, not a compiler-made bridge.
     */
    static List<String> publicInstanceMethods(Class<?> type) {
        final List<String> found = new ArrayList<>();
        for (final Method method : type.getDeclaredMethods()) {
            if (Modifier.isPublic(method.getModifiers()) && !Modifier.isStatic(method.getModifiers())
                    && !method.isSynthetic()) {
                found.add(method.toGenericString());
            }
        }
        return found;
    }

    private static List<Method> declaredOperations(Class<?> base) {
        final List<Method> found = new ArrayList<>();
        for (final Method method : base.getDeclaredMethods()) {
            if (Modifier.isProtected(method.getModifiers()) && !method.isSynthetic()) {
                found.add(method);
            }
        }
        return found;
    }

    @Test
    void theOnlyPublicInstanceMethodOfABaseIsPolicyAndItIsNotFinal() throws NoSuchMethodException {
        for (final Class<?> base : BASES) {
            final List<Method> declared = new ArrayList<>();
            for (final Method method : base.getDeclaredMethods()) {
                if (Modifier.isPublic(method.getModifiers()) && !Modifier.isStatic(method.getModifiers())
                        && !method.isSynthetic()) {
                    declared.add(method);
                }
            }
            assertEquals(List.of("policy"), declared.stream().map(Method::getName).toList(), base.getSimpleName());
            assertFalse(Modifier.isFinal(base.getDeclaredMethod("policy").getModifiers()), base.getSimpleName());
        }
    }

    @Test
    void theCheckForPublicMethodsCanFail() {
        // the control: the same check, aimed at a binding, which does declare public methods
        for (final Class<?> binding : BINDINGS) {
            assertFalse(publicInstanceMethods(binding).isEmpty(), binding.getSimpleName());
        }
    }

    @Test
    void everyBaseDeclaresItsProtectedOperationsAndNoMethodIsAbstract() {
        for (final Class<?> base : BASES) {
            final List<Method> operations = declaredOperations(base);
            assertTrue(operations.size() >= 25, base.getSimpleName() + " declares only " + operations.size());
            for (final Method method : base.getDeclaredMethods()) {
                assertFalse(Modifier.isAbstract(method.getModifiers()), method.toGenericString() + " is abstract");
            }
        }
    }

    @Test
    void aBaseIsPublicAbstractAndExtendsThePackagePrivateTableClassWithProtectedConstructorsOnly() {
        for (final Class<?> base : BASES) {
            assertTrue(Modifier.isAbstract(base.getModifiers()), base.getSimpleName());
            assertTrue(Modifier.isPublic(base.getModifiers()), base.getSimpleName() + " is not public");
            assertEquals(PrimitiveMapTable.class, base.getSuperclass(), base.getSimpleName());
            assertFalse(Modifier.isPublic(base.getSuperclass().getModifiers()), "the table class is public");
            assertFalse(Modifier.isProtected(base.getSuperclass().getModifiers()), "the table class is protected");
            for (final Constructor<?> constructor : base.getDeclaredConstructors()) {
                assertTrue(Modifier.isProtected(constructor.getModifiers()), constructor.toGenericString());
            }
            assertEquals(List.of(), List.of(base.getDeclaredFields()), base.getSimpleName() + " declares a field");
        }
    }

    @Test
    void everyBindingIsASubclassOfItsBaseThatAddsNoInstanceField() {
        assertEquals(BASES.size(), BINDINGS.size());
        for (int i = 0; i < BINDINGS.size(); i++) {
            final Class<?> binding = BINDINGS.get(i);
            assertEquals(BASES.get(i), binding.getSuperclass(), binding.getSimpleName());
            // the one field a binding declares is the constant that names its serial version
            for (final Field field : binding.getDeclaredFields()) {
                assertTrue(Modifier.isStatic(field.getModifiers()),
                        binding.getSimpleName() + " declares the instance field " + field.getName());
                assertEquals("serialVersionUID", field.getName(), binding.getSimpleName() + " declares a constant");
            }
        }
    }
}
