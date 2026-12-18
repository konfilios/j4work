package org.j4work.collections.benchmarks.footprint;

/**
 * What the running JVM says about its own options. A question of its own so that a test can answer it.
 */
@FunctionalInterface
public interface JvmOptions {

    /**
     * Whether the JVM has an option of this name and the option is true; an option the JVM does not have is false.
     */
    boolean isOn(String optionName);
}
