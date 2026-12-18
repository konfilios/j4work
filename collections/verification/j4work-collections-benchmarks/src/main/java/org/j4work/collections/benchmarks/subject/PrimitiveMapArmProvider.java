package org.j4work.collections.benchmarks.subject;

import java.util.Map;
import java.util.function.IntFunction;

/**
 * Arms of the primitive-valued map comparison ({@link PrimitiveMapArm}) contributed by a module that holds more arms,
 * found with {@link java.util.ServiceLoader}. An arm is named by the key of the returned map, and its factory takes the
 * initial capacity of the map it builds. A name that {@link PrimitiveMapArm} already builds itself, or that another
 * provider supplies, is refused by {@link PrimitiveMapArmProviders}.
 */
public interface PrimitiveMapArmProvider {

    /**
     * The arms this provider contributes, by name.
     */
    Map<String, IntFunction<PrimitiveMapArm>> arms();
}
