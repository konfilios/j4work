package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * Pins the public members of {@link TablePolicy}: four settings, their defaults and the methods of a value. The
 * untreeify threshold, the minimum treeify capacity and the transfer stride are values of the algorithm, not settings,
 * so no public member may give them a name; a member added to the list or restored to the class fails the test until
 * the list here and the page that describes the published surface say so.
 */
class TablePolicyPublishedMembersTest {

    private static final Set<String> PUBLIC_FIELDS = Set.of(
            "DEFAULT",
            "SMALL",
            "NEVER_TREEIFY",
            "DEFAULT_INITIAL_TABLE_LENGTH",
            "DEFAULT_GROWTH_LOAD_FACTOR",
            "DEFAULT_TREEIFY_THRESHOLD");

    private static final Set<String> PUBLIC_METHODS = Set.of(
            "withInitialTableLength(int)",
            "withGrowthLoadFactor(float)",
            "withTreeifyThreshold(int)",
            "withoutTreeBins()",
            "withShrinkOnClear(boolean)",
            "initialTableLength()",
            "growthLoadFactor()",
            "treeifyThreshold()",
            "treeBins()",
            "shrinkOnClear()",
            "equals(Object)",
            "hashCode()",
            "toString()");

    @Test
    void thePublicFieldsAreExactlyTheSettingsDefaultsAndThePresets() {
        final Set<String> actual = Arrays.stream(TablePolicy.class.getDeclaredFields())
                .filter(field -> Modifier.isPublic(field.getModifiers()))
                .map(Field::getName)
                .collect(Collectors.toCollection(TreeSet::new));

        assertEquals(new TreeSet<>(PUBLIC_FIELDS), actual);
    }

    @Test
    void thePublicMethodsAreExactlyTheFourWithersTheirReadersAndTheMethodsOfAValue() {
        final Set<String> actual = Arrays.stream(TablePolicy.class.getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers()))
                .map(TablePolicyPublishedMembersTest::signature)
                .collect(Collectors.toCollection(TreeSet::new));

        assertEquals(new TreeSet<>(PUBLIC_METHODS), actual);
    }

    @Test
    void thereIsNoPublicConstructor() {
        final List<String> publicConstructors = Arrays.stream(TablePolicy.class.getDeclaredConstructors())
                .filter(constructor -> Modifier.isPublic(constructor.getModifiers()))
                .map(Object::toString)
                .toList();

        assertEquals(List.of(), publicConstructors);
    }

    private static String signature(Method method) {
        final String parameters = Arrays.stream(method.getParameterTypes())
                .map(Class::getSimpleName)
                .collect(Collectors.joining(","));
        return method.getName() + "(" + parameters + ")";
    }
}
