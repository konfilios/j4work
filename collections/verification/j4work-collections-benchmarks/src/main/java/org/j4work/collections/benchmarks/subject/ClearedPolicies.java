package org.j4work.collections.benchmarks.subject;

import org.j4work.collections.chm.TablePolicy;

/**
 * The two policies of the clear benchmarks, built once: a policy made per map is an object per map.
 */
public final class ClearedPolicies {

    private static final TablePolicy DEFAULT = TablePolicy.DEFAULT;
    private static final TablePolicy SHRINK_ON_CLEAR = TablePolicy.DEFAULT.withShrinkOnClear(true);

    private ClearedPolicies() {
    }

    /**
     * Returns the policy named by a benchmark parameter: {@code default} or {@code shrink-on-clear}.
     */
    public static TablePolicy of(String name) {
        return switch (name) {
            case "default" -> DEFAULT;
            case "shrink-on-clear" -> SHRINK_ON_CLEAR;
            default -> throw new IllegalArgumentException("unknown policy: " + name);
        };
    }
}
