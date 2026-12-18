package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.Queue;

/**
 * The checks of one traversal of a map that is being written: every key seen is inside the written range, none is seen
 * twice, a value is the one that every writer puts for its key, and every key that was put before the traversal began
 * and that no writer ever removes is seen. A failure is added to the shared queue with the family, the round and the
 * key. A key that a writer updated holds {@link #UPDATED_OFFSET} more than the key; a family that shows values shows
 * the one or the other, and the checker reads both as the key.
 */
public final class TraversalChecker {

    /**
     * What a writer adds to the key to make the new value of an update.
     */
    public static final int UPDATED_OFFSET = 100_000;

    /**
     * The most failures the shared queue takes: a traversal that is wrong is wrong for thousands of keys in every
     * round, and the first few name the fault.
     */
    private static final int MAXIMUM_FAILURES = 50;

    private final String family;
    private final int round;
    private final boolean[] mustSee;
    private final boolean[] seen;
    private final Queue<String> failures;
    private int count;

    /**
     * Prepares the checks of one traversal: {@code mustSee} flags the keys that were put before it began.
     */
    public TraversalChecker(String family, int round, boolean[] mustSee, Queue<String> failures) {
        this.family = family;
        this.round = round;
        this.mustSee = mustSee;
        this.seen = new boolean[mustSee.length];
        this.failures = failures;
    }

    /**
     * Records one key that the traversal showed.
     */
    public void see(int shown) {
        see((long) shown);
    }

    /**
     * Records one key of type long that the traversal showed.
     */
    public void see(long shown) {
        count++;
        final long key = shown >= UPDATED_OFFSET ? shown - UPDATED_OFFSET : shown;
        if (key < 0 || key >= seen.length) {
            fail("key outside the written range", key);
            return;
        }
        if (seen[(int) key]) {
            fail("key seen twice", key);
        }
        seen[(int) key] = true;
    }

    /**
     * Records one value of type double that the traversal showed, the key or the key with the update offset.
     */
    public void see(double shown) {
        see((long) shown);
    }

    /**
     * Records one entry that the traversal showed; every writer puts the key itself as the value.
     */
    public void see(int key, int value) {
        see((long) key, (double) value);
    }

    /**
     * Records one entry with a key of type int and a value of type long.
     */
    public void see(int key, long value) {
        see((long) key, (double) value);
    }

    /**
     * Records one entry with a key of type int and a value of type double.
     */
    public void see(int key, double value) {
        see((long) key, value);
    }

    /**
     * Records one entry with a key of type long and a value of type int.
     */
    public void see(long key, int value) {
        see(key, (double) value);
    }

    /**
     * Records one entry with a key and a value of type long.
     */
    public void see(long key, long value) {
        see(key, (double) value);
    }

    /**
     * Records one entry with a key of type long and a value of type double.
     */
    public void see(long key, double value) {
        if (value != key && value != key + UPDATED_OFFSET) {
            fail("value " + value + " is not a value written for the key", key);
        }
        see(key);
    }

    /**
     * The number of keys or values this traversal showed so far.
     */
    public int shownCount() {
        return count;
    }

    /**
     * Ends the traversal: every key that had to be seen and was not is a failure.
     */
    public void finish() {
        for (int key = 0; key < seen.length; key++) {
            if (mustSee[key] && !seen[key]) {
                fail("key put before the traversal began and never removed was not seen", key);
            }
        }
    }

    /**
     * Records that the traversal threw.
     */
    public void failed(Throwable failure) {
        record("family " + family + ", round " + round + ": threw " + failure);
    }

    private void fail(String problem, long key) {
        record("family " + family + ", round " + round + ", key " + key + ": " + problem);
    }

    private void record(String failure) {
        if (failures.size() < MAXIMUM_FAILURES) {
            failures.add(failure);
        }
    }
}
