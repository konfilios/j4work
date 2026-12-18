package org.j4work.collections.verification.jcstress.chm;

/**
 * An element that tells two equal instances apart. Two tagged keys are equal when their keys are equal; the tag is not
 * part of {@code equals} or {@code hashCode}, so a set that stores one of them can be asked which instance it holds by
 * reading the tag of what it returns. A record cannot be used for this, because a record's {@code equals} covers every
 * component.
 */
public class TaggedKey {

    /**
     * The tag that stands for "no instance": the observable result of an operation that returned null. Real tags are
     * positive.
     */
    public static final int NO_TAG = 0;

    private final int key;
    private final int tag;

    public TaggedKey(int key, int tag) {
        this.key = key;
        this.tag = tag;
    }

    public int key() {
        return key;
    }

    public int tag() {
        return tag;
    }

    /**
     * Returns the tag of the instance, or {@link #NO_TAG} for null.
     */
    public static int tagOf(TaggedKey instanceOrNull) {
        if (instanceOrNull == null) {
            return NO_TAG;
        }
        return instanceOrNull.tag;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TaggedKey)) {
            return false;
        }
        return key == ((TaggedKey) other).key;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(key);
    }

    @Override
    public String toString() {
        return "TaggedKey[key=" + key + ", tag=" + tag + "]";
    }
}
