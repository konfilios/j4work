package org.j4work.collections.chm.readable;

import org.j4work.collections.chm.TablePolicy;
import org.openjdk.jol.info.GraphLayout;

/**
 * The bytes of the shared default policy in a JOL graph. A table holds one reference to a {@link TablePolicy}, which
 * every table built with the same policy shares; the policy is one per policy, not per table (a custom policy costs its
 * 40 bytes once per JVM under the default header), and not part of the table, so the footprint tests measure a table
 * without them, and measure its one reference field as a field.
 */
public final class SharedPolicyBytes {

    private SharedPolicyBytes() {
    }

    /**
     * Returns the size of the whole graph of {@link TablePolicy#DEFAULT}: the policy and what only it reaches.
     */
    public static long ofDefaultPolicy() {
        return GraphLayout.parseInstance(TablePolicy.DEFAULT).totalSize();
    }

    /**
     * Returns the total size of the graph of {@code root} without the default policy's graph, when {@code root} reaches
     * the default policy; a graph that does not reach it is measured as it is.
     */
    public static long totalWithoutPolicy(Object root) {
        final GraphLayout layout = GraphLayout.parseInstance(root);
        final boolean reachesPolicy = layout.getClassCounts().count(TablePolicy.class) > 0;
        return reachesPolicy ? layout.totalSize() - ofDefaultPolicy() : layout.totalSize();
    }
}
