package org.j4work.collections.chm;

import java.io.InvalidObjectException;
import java.io.Serializable;

/**
 * What a {@link TablePolicy} is replaced by when it is written to a stream, and what is read back into the policy: the
 * seven values in a fixed order, the initial table length, the growth load factor, the treeify threshold, the
 * untreeify threshold, the minimum treeify capacity, the transfer stride and shrink on clear. A policy read from a
 * stream satisfies every rule of {@code TablePolicy}, because it is rebuilt through the methods that check them; a
 * stream whose values break a rule is refused with {@link InvalidObjectException} and never given the default.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a (used only when a policy is written or read).</li>
 *   <li><b>Write path:</b> n/a.</li>
 *   <li><b>Memory:</b> one short-lived object per written or read policy; a policy costs a few dozen bytes of a
 *       stream.</li>
 *   <li><b>Ordering:</b> n/a (the policy is immutable and is published by the stream after it is built).</li>
 *   <li><b>Iteration consistency:</b> n/a.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> n/a (the growth load factor travels with the policy, so a restored table doubles
 *       where the written one did).</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The policy returned by {@code readResolve} satisfies every rule of {@code TablePolicy}, because it is built
 *       through the {@code with...} methods, each of which checks the whole policy.</li>
 * </ul>
 */
class TablePolicySerialForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The initial table length.
     *
     * @serial
     */
    private final int initialTableLength;

    /**
     * The growth load factor.
     *
     * @serial
     */
    private final float growthLoadFactor;

    /**
     * The treeify threshold.
     *
     * @serial
     */
    private final int treeifyThreshold;

    /**
     * The untreeify threshold.
     *
     * @serial
     */
    private final int untreeifyThreshold;

    /**
     * The minimum treeify capacity.
     *
     * @serial
     */
    private final int minTreeifyCapacity;

    /**
     * The transfer stride.
     *
     * @serial
     */
    private final int transferStride;

    /**
     * Whether a clear returns the table to the initial table length.
     *
     * @serial
     */
    private final boolean shrinkOnClear;

    TablePolicySerialForm(TablePolicy policy) {
        this(policy.initialTableLength(), policy.growthLoadFactor(), policy.treeifyThreshold(),
                policy.untreeifyThreshold(), policy.minTreeifyCapacity(), policy.transferStride(),
                policy.shrinkOnClear());
    }

    TablePolicySerialForm(int initialTableLength, float growthLoadFactor, int treeifyThreshold,
            int untreeifyThreshold, int minTreeifyCapacity, int transferStride, boolean shrinkOnClear) {
        this.initialTableLength = initialTableLength;
        this.growthLoadFactor = growthLoadFactor;
        this.treeifyThreshold = treeifyThreshold;
        this.untreeifyThreshold = untreeifyThreshold;
        this.minTreeifyCapacity = minTreeifyCapacity;
        this.transferStride = transferStride;
        this.shrinkOnClear = shrinkOnClear;
    }

    /**
     * Returns the policy the values describe.
     *
     * @throws InvalidObjectException if the values break a rule of the policy
     */
    private Object readResolve() throws InvalidObjectException {
        try {
            return TablePolicy.DEFAULT.withTreeThresholds(treeifyThreshold, untreeifyThreshold, minTreeifyCapacity)
                    .withInitialTableLength(initialTableLength)
                    .withGrowthLoadFactor(growthLoadFactor)
                    .withTransferStride(transferStride)
                    .withShrinkOnClear(shrinkOnClear);
        } catch (IllegalArgumentException invalid) {
            final InvalidObjectException refused = new InvalidObjectException("invalid table policy: "
                    + invalid.getMessage());
            refused.initCause(invalid);
            throw refused;
        }
    }
}
