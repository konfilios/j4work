package org.j4work.collections.chm.eclipse.generic.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.j4work.collections.chm.eclipse.generic.set.EclipseObjectConcurrentHashSet;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntDoubleConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntIntConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntLongConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongDoubleConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongIntConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongLongConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;
import org.junit.jupiter.api.Test;

/**
 * The surface of the public adapters (the six primitive maps, rendered from one template, the generic map and the
 * generic set): no type of the Eclipse implementation appears in a public or protected signature, and every
 * suppression of the one allowed form sits on a generic varargs override of an interface method.
 */
class EclipseAdaptersSurfaceTest {

    private static final String IMPLEMENTATION_PACKAGE = "org.eclipse.collections.impl";
    private static final String VARARGS_SUPPRESSION =
            "@SuppressWarnings(\"unchecked\") // Generic varargs of an interface method";
    private static final String OVERRIDABLE_VARARGS_SUPPRESSION =
            "@SuppressWarnings(\"unchecked\") // Generic varargs of a method open to overriding";
    private static final String STORED_NULL_SUPPRESSION =
            "@SuppressWarnings(\"NullAway\") // A stored null is returned as the caller's V";
    private static final Path MAIN_SOURCES = Path.of("src", "main", "java");

    private static boolean isVisible(int modifiers) {
        return Modifier.isPublic(modifiers) || Modifier.isProtected(modifiers);
    }

    private static void collectTypeNames(Class<?> adapter, List<String> typeNames) {
        typeNames.add(adapter.getGenericSuperclass().getTypeName());
        for (java.lang.reflect.Type type : adapter.getGenericInterfaces()) {
            typeNames.add(type.getTypeName());
        }
        for (Field field : adapter.getDeclaredFields()) {
            if (isVisible(field.getModifiers())) {
                typeNames.add(field.getGenericType().getTypeName());
            }
        }
        for (Constructor<?> constructor : adapter.getDeclaredConstructors()) {
            if (isVisible(constructor.getModifiers())) {
                typeNames.add(constructor.toGenericString());
            }
        }
        for (Method method : adapter.getMethods()) {
            typeNames.add(method.toGenericString());
        }
        for (Method method : adapter.getDeclaredMethods()) {
            if (isVisible(method.getModifiers())) {
                typeNames.add(method.toGenericString());
            }
        }
    }

    @Test
    void noTypeOfTheEclipseImplementationAppearsInAPublicOrProtectedSignature() {
        final List<String> typeNames = new ArrayList<>();
        collectTypeNames(EclipseIntIntConcurrentHashMap.class, typeNames);
        collectTypeNames(EclipseIntLongConcurrentHashMap.class, typeNames);
        collectTypeNames(EclipseIntDoubleConcurrentHashMap.class, typeNames);
        collectTypeNames(EclipseLongIntConcurrentHashMap.class, typeNames);
        collectTypeNames(EclipseLongLongConcurrentHashMap.class, typeNames);
        collectTypeNames(EclipseLongDoubleConcurrentHashMap.class, typeNames);
        collectTypeNames(EclipseIntObjectConcurrentHashMap.class, typeNames);
        collectTypeNames(EclipseLongObjectConcurrentHashMap.class, typeNames);
        collectTypeNames(EclipseObjectObjectConcurrentHashMap.class, typeNames);
        collectTypeNames(EclipseObjectConcurrentHashSet.class, typeNames);
        assertTrue(typeNames.size() > 100, "the scan saw only " + typeNames.size() + " signatures");
        final List<String> offenders =
                typeNames.stream().filter(name -> name.contains(IMPLEMENTATION_PACKAGE)).toList();
        assertEquals(List.of(), offenders);
    }

    private static List<Path> mainSources() throws IOException {
        try (Stream<Path> paths = Files.walk(MAIN_SOURCES)) {
            return paths.filter(path -> path.toString().endsWith(".java")).toList();
        }
    }

    private static Class<?> classOf(Path source) throws ClassNotFoundException {
        final String relative = MAIN_SOURCES.relativize(source).toString();
        final String name = relative.substring(0, relative.length() - ".java".length()).replace('/', '.');
        return Class.forName(name);
    }

    private static String declarationAfter(List<String> lines, int annotationLine) {
        final StringBuilder declaration = new StringBuilder();
        for (int index = annotationLine + 1; index < lines.size(); index++) {
            declaration.append(lines.get(index));
            if (lines.get(index).contains("(")) {
                break;
            }
        }
        return declaration.toString();
    }

    private static String methodName(String declaration) {
        final String beforeParenthesis = declaration.substring(0, declaration.indexOf('(')).trim();
        return beforeParenthesis.substring(beforeParenthesis.lastIndexOf(' ') + 1);
    }

    private static boolean overridesInterfaceMethod(Class<?> type, Method method) {
        for (Class<?> parent : allInterfaces(type)) {
            for (Method candidate : parent.getMethods()) {
                if (candidate.getName().equals(method.getName())
                        && candidate.getParameterCount() == method.getParameterCount()) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean overridesInterfaceMethodWithTheSameParameters(Class<?> type, Method method) {
        for (Class<?> parent : allInterfaces(type)) {
            for (Method candidate : parent.getMethods()) {
                if (candidate.getName().equals(method.getName())
                        && Arrays.equals(candidate.getParameterTypes(), method.getParameterTypes())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean endsInATypeVariableArray(Method method) {
        final Type[] parameterTypes = method.getGenericParameterTypes();
        return parameterTypes.length > 0 && parameterTypes[parameterTypes.length - 1] instanceof GenericArrayType;
    }

    private static void assertOpenToOverridingGenericVarargs(Method method, String where) {
        final int modifiers = method.getModifiers();
        assertTrue(Modifier.isPublic(modifiers), where + " is not public");
        assertTrue(!Modifier.isStatic(modifiers), where + " is static, so @SafeVarargs applies");
        assertTrue(!Modifier.isFinal(modifiers), where + " is final, so @SafeVarargs applies");
        assertTrue(endsInATypeVariableArray(method), where + " has no type variable array as its last parameter");
        assertTrue(!overridesInterfaceMethodWithTheSameParameters(method.getDeclaringClass(), method),
                where + " overrides an interface method, so the other form is the right one");
    }

    private static List<Class<?>> allInterfaces(Class<?> type) {
        final List<Class<?>> interfaces = new ArrayList<>();
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            collectInterfaces(current, interfaces);
        }
        return interfaces;
    }

    private static void collectInterfaces(Class<?> type, List<Class<?>> interfaces) {
        for (Class<?> parent : type.getInterfaces()) {
            interfaces.add(parent);
            collectInterfaces(parent, interfaces);
        }
    }

    @Test
    void everyVarargsSuppressionIsOnAGenericVarargsOverrideOfAnInterfaceMethod() throws Exception {
        int found = 0;
        for (Path source : mainSources()) {
            final List<String> lines = Files.readAllLines(source);
            for (int index = 0; index < lines.size(); index++) {
                if (!lines.get(index).trim().equals(VARARGS_SUPPRESSION)) {
                    continue;
                }
                found++;
                final Class<?> type = classOf(source);
                final String name = methodName(declarationAfter(lines, index));
                final List<Method> methods = Stream.of(type.getDeclaredMethods())
                        .filter(method -> method.getName().equals(name) && !method.isBridge()).toList();
                assertTrue(!methods.isEmpty(), source + ": no method " + name);
                for (Method method : methods) {
                    assertTrue(method.isVarArgs(), source + ": " + name + " is not a varargs method");
                    assertTrue(overridesInterfaceMethod(type, method),
                            source + ": " + name + " overrides no interface method");
                }
            }
        }
        assertTrue(found >= 1, "no suppression of the varargs form exists in the main sources");
    }

    @Test
    void everyOverridableVarargsSuppressionIsOnAPublicNonStaticNonFinalGenericVarargsMethod() throws Exception {
        int found = 0;
        for (Path source : mainSources()) {
            final List<String> lines = Files.readAllLines(source);
            for (int index = 0; index < lines.size(); index++) {
                if (!lines.get(index).trim().equals(OVERRIDABLE_VARARGS_SUPPRESSION)) {
                    continue;
                }
                found++;
                final String declaration = declarationAfter(lines, index);
                assertTrue(declaration.contains("..."),
                        source + ": the line stands on no varargs method: " + declaration);
                final String name = methodName(declaration);
                final List<Method> varargsMethods = Stream.of(classOf(source).getDeclaredMethods())
                        .filter(method -> method.getName().equals(name) && method.isVarArgs()).toList();
                assertTrue(!varargsMethods.isEmpty(), source + ": no varargs method " + name);
                for (Method method : varargsMethods) {
                    assertOpenToOverridingGenericVarargs(method, source + ": " + name);
                }
            }
        }
        assertTrue(found >= 1, "no suppression of the overridable varargs form exists in the main sources");
    }

    @Test
    void theNullAwaySuppressionOccursOnceOnTheMethodValueOfStoredNull() throws IOException {
        final List<String> occurrences = new ArrayList<>();
        for (Path source : mainSources()) {
            final List<String> lines = Files.readAllLines(source);
            for (int index = 0; index < lines.size(); index++) {
                if (lines.get(index).contains("@SuppressWarnings(\"NullAway\")")) {
                    occurrences.add(source.getFileName() + ": " + lines.get(index).trim() + " | "
                            + methodName(declarationAfter(lines, index)));
                }
            }
        }
        assertEquals(List.of("StoredNull.java: " + STORED_NULL_SUPPRESSION + " | value"), occurrences);
    }
}
