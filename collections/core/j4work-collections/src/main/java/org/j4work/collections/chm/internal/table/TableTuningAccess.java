package org.j4work.collections.chm.internal.table;

import org.j4work.collections.chm.TablePolicy;

/**
 * Internal — not API.
 *
 * <p>What the table code needs from a {@link TablePolicy} beyond its published members: the three values of the resize
 * and tree code (untreeify threshold, minimum treeify capacity, transfer stride) and the two ways to set them. The
 * policy is in another package and keeps these members package-private, so it hands this interface to
 * {@link TableTuning} when it is initialised, in the manner of the JDK's {@code SharedSecrets}.
 */
public interface TableTuningAccess {

    /**
     * Returns the most nodes in a half of a split tree bucket that becomes a chain again.
     */
    int untreeifyThreshold(TablePolicy policy);

    /**
     * Returns the smallest table length for which a bucket may become a tree.
     */
    int minTreeifyCapacity(TablePolicy policy);

    /**
     * Returns the fewest buckets a thread claims at a time while the table is resized.
     */
    int transferStride(TablePolicy policy);

    /**
     * Returns a policy like the given one with the three values of the tree code set together.
     *
     * @throws IllegalArgumentException if the values break a rule of the policy
     */
    TablePolicy withTreeThresholds(TablePolicy policy, int treeifyThreshold, int untreeifyThreshold,
            int minTreeifyCapacity);

    /**
     * Returns a policy like the given one with the given transfer stride.
     *
     * @throws IllegalArgumentException if the stride is below 1
     */
    TablePolicy withTransferStride(TablePolicy policy, int stride);
}
