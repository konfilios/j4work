package org.j4work.collections.benchmarks.subject;

import java.util.Map;
import java.util.function.IntFunction;

/**
 * Arms of the int-keyed map comparison ({@link IntMapArm}) contributed by another module on the class path, found with
 * {@link java.util.ServiceLoader}. An arm is named by the key of the returned map, and its factory takes the initial
 * capacity of the map it builds. A name that {@link IntMapArm} already builds itself, or that another provider
 * supplies, is refused by {@link IntMapArmProviders}.
 */
public interface IntMapArmProvider {

    /**
     * The arms this provider contributes, by name.
     */
    Map<String, IntFunction<IntMapArm>> arms();
}
