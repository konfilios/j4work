package org.j4work.collections.benchmarks.footprint;

import org.j4work.collections.chm.TablePolicy;
import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.info.GraphLayout;

/**
 * The size of a container's object graph as JOL measures it, without the shared {@link TablePolicy} objects it reaches.
 * A table of j4work holds one reference to its policy, which every table built with it shares: a policy object is one
 * per policy (a custom policy costs its 40 bytes once per JVM under the default header and under compact headers, not
 * per table), and it is not part of any container, so it is left out of a container's total, as the enum constants and
 * classes are left out by the walker of the scorecard (see {@code ObjectGraphMeter}). The reference to the policy is a
 * field of the table and is counted. Likewise the {@code Class} objects the graph reaches, and everything only they
 * reach, are left out: JOL follows them, the walker does not, and they belong to the JVM and not to the container.
 */
public final class JolSize {

    private JolSize() {
    }

    /**
     * Returns the total size of the graph of {@code container}, less every {@link TablePolicy} the graph reaches (the
     * default policy of most tables, or the policy a row was built with). A policy holds only primitives, so each one
     * is exactly one instance.
     */
    public static long totalBytes(Object container) {
        final GraphLayout layout = GraphLayout.parseInstance(container);
        final long policies = layout.getClassCounts().count(TablePolicy.class);
        final Object[] classes = new ObjectGraphMeter().reachedClasses(container).toArray();
        final long classMetadata = classes.length == 0 ? 0 : GraphLayout.parseInstance(classes).totalSize();
        return layout.totalSize() - policies * ClassLayout.parseClass(TablePolicy.class).instanceSize()
                - classMetadata;
    }
}
