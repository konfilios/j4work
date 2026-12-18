package org.j4work.collections.reports.scorecard.space;

/**
 * The decision rule of the viewless map, written as code so that the page and the test state the same thing: the
 * variant is built only if, under the default header (12 bytes), dropping the three cached views makes the instance of
 * an EMPTY map strictly smaller after alignment, by at least one alignment word, and the bytes saved are at least a
 * tenth of the structure bytes of the SMALL-policy map holding one entry. The rule first named the total bytes, keys
 * and values included; it was re-ruled on the structure bytes because the map does not own the key and value
 * objects, and the copy-on-write floor it is compared with is defined only for structure.
 *
 * @param instanceBefore  the instance size of the map that caches its views under the default header
 * @param instanceAfter   the instance size of the viewless map, same model
 * @param smallPolicyStructureAtOne the structure bytes of the map built with the SMALL policy and one entry, same
 *                        model: the bytes the map owns, without the key and value objects
 */
public record ViewlessDecision(long instanceBefore, long instanceAfter, long smallPolicyStructureAtOne) {

    /**
     * One alignment word: the object alignment of both header models.
     */
    public static final long ALIGNMENT_WORD = 8;

    /**
     * The share of the structure bytes of the SMALL-policy map at ONE that the saving has to reach.
     */
    public static final double MINIMUM_SHARE = 0.10;

    /**
     * The bytes the instance saves.
     */
    public long saved() {
        return instanceBefore - instanceAfter;
    }

    /**
     * The saving as a share of the structure bytes of the SMALL-policy map at ONE.
     */
    public double share() {
        return (double) saved() / smallPolicyStructureAtOne;
    }

    /**
     * Whether the instance shrinks by at least one alignment word.
     */
    public boolean savesAWord() {
        return saved() >= ALIGNMENT_WORD;
    }

    /**
     * Whether the saving reaches {@link #MINIMUM_SHARE} of the SMALL-policy map at ONE.
     */
    public boolean savesEnough() {
        return share() >= MINIMUM_SHARE;
    }

    /**
     * Whether the rule is met, and the variant is built: both conditions.
     */
    public boolean met() {
        return savesAWord() && savesEnough();
    }
}
