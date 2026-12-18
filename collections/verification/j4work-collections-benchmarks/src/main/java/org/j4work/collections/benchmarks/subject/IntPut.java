package org.j4work.collections.benchmarks.subject;

/**
 * The put of an int-keyed map arm: the previous value, or null.
 */
@FunctionalInterface
public interface IntPut {

    Integer put(int key, Integer value);
}
