package org.j4work.collections.benchmarks.footprint;

import java.lang.reflect.Array;
import java.util.HashMap;
import java.util.Map;
import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.layouters.Layouter;

/**
 * Instance sizes of objects under one header model, cached by class (and by length for arrays).
 */
public final class ModelSizes {

    private final Layouter layouter;
    private final Map<Class<?>, Long> instanceSizes = new HashMap<>();
    private final Map<Class<?>, Map<Integer, Long>> arraySizes = new HashMap<>();

    public ModelSizes(HeaderModel model) {
        this.layouter = model.newLayouter();
    }

    /**
     * The size in bytes of the object, array header, element storage and alignment padding included.
     */
    public long sizeOf(Object object) {
        final Class<?> type = object.getClass();
        if (type.isArray()) {
            return arraySize(object, type);
        }
        return instanceSizes.computeIfAbsent(type, key -> ClassLayout.parseClass(key, layouter).instanceSize());
    }

    private long arraySize(Object array, Class<?> type) {
        final int length = Array.getLength(array);
        final Map<Integer, Long> byLength = arraySizes.computeIfAbsent(type, key -> new HashMap<>());
        return byLength.computeIfAbsent(length, key -> ClassLayout.parseInstance(array, layouter).instanceSize());
    }
}
