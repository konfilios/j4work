package org.j4work.collections.verification.jcstress.chm;

import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;

/**
 * A set of {@link TaggedKey} that makes the three stored-instance operations of the set base callable from a test:
 * {@code findElement}, {@code addElementOrGet} and {@code removeElementAndGet}. Each method forwards to the operation
 * of the same name and does nothing else.
 */
public class StoredInstanceSet extends ObjectConcurrentHashSet<TaggedKey> {

    private static final long serialVersionUID = 1L;

    @Override
    public TaggedKey findElement(Object element) {
        return super.findElement(element);
    }

    @Override
    public TaggedKey addElementOrGet(TaggedKey element) {
        return super.addElementOrGet(element);
    }

    @Override
    public TaggedKey removeElementAndGet(Object element) {
        return super.removeElementAndGet(element);
    }
}
