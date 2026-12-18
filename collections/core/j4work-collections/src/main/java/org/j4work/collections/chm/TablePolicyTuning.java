package org.j4work.collections.chm;

import org.j4work.collections.chm.internal.table.TableTuningAccess;

/**
 * Internal — not API.
 *
 * <p>The way the table code, which lives in another package, reaches the three values of the resize and tree code that
 * a {@link TablePolicy} carries and does not publish: it calls the package-private members of the policy on behalf of
 * {@code TableTuning}. {@link TablePolicy} installs one instance when the class is initialised.
 */
class TablePolicyTuning implements TableTuningAccess {

    @Override
    public int untreeifyThreshold(TablePolicy policy) {
        return policy.untreeifyThreshold();
    }

    @Override
    public int minTreeifyCapacity(TablePolicy policy) {
        return policy.minTreeifyCapacity();
    }

    @Override
    public int transferStride(TablePolicy policy) {
        return policy.transferStride();
    }

    @Override
    public TablePolicy withTreeThresholds(TablePolicy policy, int treeifyThreshold, int untreeifyThreshold,
            int minTreeifyCapacity) {
        return policy.withTreeThresholds(treeifyThreshold, untreeifyThreshold, minTreeifyCapacity);
    }

    @Override
    public TablePolicy withTransferStride(TablePolicy policy, int stride) {
        return policy.withTransferStride(stride);
    }
}
