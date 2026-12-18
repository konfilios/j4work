package org.j4work.collections.chm.internal.bin;


/**
 * Internal — not API.
 *
 * <p>The bits of {@link TreeBin}'s root-lock word {@code lockState}, and the questions the lock protocol asks of it.
 * The word packs a writer flag, a waiting-writer flag and a reader count, so that one CAS or one add changes all of
 * them atomically:
 * <pre>
 *   bit 0 (WRITER = 1)  a writer holds the lock
 *   bit 1 (WAITER = 2)  a writer is parked waiting for the readers to leave
 *   bits 2.. (READER = 4 per reader)  the number of readers inside the tree
 * </pre>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The word is {@link #UNLOCKED}, or has {@link #WRITER} set with no readers counted, or counts readers with
 *       {@link #WAITER} possibly set; a reader never enters while either flag is set.</li>
 * </ul>
 */
final class TreeBinLockState {

    /**
     * No writer, no waiting writer, no reader.
     */
    static final int UNLOCKED = 0;

    /**
     * Set while a writer holds the lock.
     */
    static final int WRITER = 1;

    /**
     * Set while a writer waits for the readers to leave.
     */
    static final int WAITER = 2;

    /**
     * Added to the word by each reader entering, subtracted by each leaving.
     */
    static final int READER = 4;

    /**
     * The word seen by the last reader leaving while a writer waits for it.
     */
    private static final int LAST_READER_WITH_WAITER = READER | WAITER;

    private TreeBinLockState() {
    }

    /**
     * Returns whether a writer can take the lock now: no writer holds it and no reader is inside.
     */
    static boolean isTakeableByWriter(int state) {
        return (state & ~WAITER) == 0;
    }

    /**
     * Returns whether a writer has already announced that it waits.
     */
    static boolean hasWaitingWriter(int state) {
        return (state & WAITER) != 0;
    }

    /**
     * Returns {@code state} with the waiting-writer flag set.
     */
    static int withWaitingWriter(int state) {
        return state | WAITER;
    }

    /**
     * Returns whether a writer holds or awaits the lock, so that a reader must not enter the tree.
     */
    static boolean excludesReaders(int state) {
        return (state & (WAITER | WRITER)) != 0;
    }

    /**
     * Returns whether the reader that observed {@code stateBeforeLeaving} is the last one out and a writer waits.
     */
    static boolean isLastReaderLeavingWithWaitingWriter(int stateBeforeLeaving) {
        return stateBeforeLeaving == LAST_READER_WITH_WAITER;
    }
}
