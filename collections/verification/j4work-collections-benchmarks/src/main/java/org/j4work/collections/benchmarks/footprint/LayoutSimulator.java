package org.j4work.collections.benchmarks.footprint;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import org.openjdk.jol.info.ClassData;
import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.info.FieldData;
import org.openjdk.jol.util.ClassUtils;

/**
 * Lays out a class as it is (JOL on the real class: measured) and as it would be with some fields dropped or narrowed
 * (JOL's HotSpot layouter on a described class: computed, the class is never compiled). A rebuilt, unchanged
 * description must lay out exactly like the real class under both models; {@link #check} proves it for a class.
 */
final class LayoutSimulator {

    private LayoutSimulator() {
    }

    /**
     * The real class under the model: the measured layout.
     */
    static ClassLayout measured(Class<?> type, HeaderModel model) {
        return ClassLayout.parseClass(type, model.newLayouter());
    }

    /**
     * The class described with the changes applied, laid out under the model: the computed layout.
     */
    static ClassLayout computed(Class<?> type, HeaderModel model, Map<String, String> newTypeByKey) {
        return model.newDescribingLayouter().layout(describe(type, newTypeByKey));
    }

    /**
     * Fails if the unchanged description does not lay out like the real class under every model.
     */
    static void check(Class<?> type) {
        for (final HeaderModel model : HeaderModel.values()) {
            final long real = measured(type, model).instanceSize();
            final long rebuilt = computed(type, model, Map.of()).instanceSize();
            if (real != rebuilt) {
                throw new IllegalStateException("the described layout of " + type.getName() + " under " + model
                        + " is " + rebuilt + " bytes, but the real class lays out as " + real);
            }
        }
    }

    /**
     * A new type of the empty string means the field is dropped.
     */
    private static ClassData describe(Class<?> type, Map<String, String> newTypeByKey) {
        final ClassData data = new ClassData(ClassUtils.getSafeName(type));
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                addField(data, current, field, newTypeByKey);
            }
            data.addSuperClass(ClassUtils.getSafeName(current));
        }
        return data;
    }

    private static void addField(ClassData data, Class<?> declaring, Field field, Map<String, String> newTypeByKey) {
        if (Modifier.isStatic(field.getModifiers())) {
            return;
        }
        final String key = FieldKeys.keyOf(declaring.getName(), field.getName());
        final String newType = newTypeByKey.get(key);
        if (newType == null) {
            data.addField(FieldData.parse(field));
        } else if (!newType.isEmpty()) {
            data.addField(FieldData.create(ClassUtils.getSafeName(declaring), field.getName(), newType));
        }
    }
}
