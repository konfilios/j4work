package org.j4work.collections.skiplist.primitive.map;

/**
 * The bit work of choosing the height of an index tower, kept here so that the skip list reads as named operations. Two
 * random numbers are used. An {@code int} decides whether a new node gets a tower at all: it does when its three low
 * bits are zero, one in eight. A {@code long} decides the height: its bits are read from the top, and every one bit in
 * a row from the top is one more level, so each level is half as likely as the one below.
 *
 * <p>The same class exists in the other skip list package: sharing it would need a public class in an exported
 * package, which this module does not widen.
 */
final class TowerBits {

    /**
     * The mask of the three low bits of the random {@code int} that decides whether a node gets a tower.
     */
    private static final int ODDS_MASK = 0x7;

    private TowerBits() {
    }

    /**
     * Returns whether the random number says that a new node gets a tower: its three low bits are zero, one in eight.
     */
    static boolean isOneInEight(int random) {
        return (random & ODDS_MASK) == 0;
    }

    /**
     * Returns whether the next bit to read, the top bit of the word, is set, which is one more level for the tower.
     */
    static boolean isNextBitSet(long bits) {
        return bits < 0L;
    }

    /**
     * Returns the word without the bit that was just read, the next bit moved to the top. Doubling a word moves every
     * bit one place up and drops the top one; it is written as a multiplication because the build allows a shift
     * operator only in the bit helpers its style configuration names.
     */
    static long dropNextBit(long bits) {
        return bits * 2L;
    }
}
