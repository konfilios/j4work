package org.j4work.collections.chm.internal.table;

import org.j4work.collections.chm.TablePolicy;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>The door through which the table code reads, and tests set, the three values of the resize and tree code that a
 * {@link TablePolicy} carries without publishing them. Each static method forwards to the {@link TableTuningAccess}
 * that {@code TablePolicy} installed when it was initialised. A call that finds none installed first touches
 * {@code TablePolicy.DEFAULT}, which initialises the class and so installs it.
 */
public class TableTuning {

    @Nullable
    private static volatile TableTuningAccess installed;

    private TableTuning() {
    }

    /**
     * Installs the access; called once by the initialisation of {@link TablePolicy}.
     */
    public static void install(TableTuningAccess access) {
        installed = access;
    }

    /**
     * Returns the most nodes in a half of a split tree bucket that becomes a chain again.
     */
    public static int untreeifyThreshold(TablePolicy policy) {
        return access().untreeifyThreshold(policy);
    }

    /**
     * Returns the smallest table length for which a bucket may become a tree.
     */
    public static int minTreeifyCapacity(TablePolicy policy) {
        return access().minTreeifyCapacity(policy);
    }

    /**
     * Returns the fewest buckets a thread claims at a time while the table is resized.
     */
    public static int transferStride(TablePolicy policy) {
        return access().transferStride(policy);
    }

    /**
     * Returns a policy like the given one with the three values of the tree code set together.
     *
     * @throws IllegalArgumentException if the values break a rule of the policy
     */
    public static TablePolicy withTreeThresholds(TablePolicy policy, int treeifyThreshold, int untreeifyThreshold,
            int minTreeifyCapacity) {
        return access().withTreeThresholds(policy, treeifyThreshold, untreeifyThreshold, minTreeifyCapacity);
    }

    /**
     * Returns a policy like the given one with the given transfer stride.
     *
     * @throws IllegalArgumentException if the stride is below 1
     */
    public static TablePolicy withTransferStride(TablePolicy policy, int stride) {
        return access().withTransferStride(policy, stride);
    }

    private static TableTuningAccess access() {
        final TableTuningAccess current = installed;
        if (current != null) {
            return current;
        }
        return accessOfInitialisedPolicy();
    }

    private static TableTuningAccess accessOfInitialisedPolicy() {
        // reading the constant initialises TablePolicy, whose initialisation installs the access
        final TablePolicy defaultPolicy = TablePolicy.DEFAULT;
        final TableTuningAccess current = installed;
        if (current == null) {
            throw new IllegalStateException("no table tuning access is installed although TablePolicy is initialised"
                    + " (default policy " + defaultPolicy + "); its static initialisation must call install");
        }
        return current;
    }
}
