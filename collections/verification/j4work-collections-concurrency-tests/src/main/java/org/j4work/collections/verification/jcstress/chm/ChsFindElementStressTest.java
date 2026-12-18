package org.j4work.collections.verification.jcstress.chm;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

/**
 * {@code findElement}, called twice by one actor, while another actor runs {@code addElementOrGet} of an absent
 * element with tag 2: each read gives null (not added yet) or tag 2 (the stored instance, never another), and once the
 * first read has seen the instance the second sees it too.
 */
@JCStressTest
@Outcome(id = "0, 0", expect = ACCEPTABLE, desc = "Both reads came before the add.")
@Outcome(id = "0, 2", expect = ACCEPTABLE, desc = "The add came between the reads.")
@Outcome(id = "2, 2", expect = ACCEPTABLE, desc = "Both reads came after the add.")
@Outcome(expect = FORBIDDEN, desc = "A tag other than the added one, or the instance vanished between the reads.")
@State
public class ChsFindElementStressTest {

    private final StoredInstanceSet set = new StoredInstanceSet();

    @Actor
    public void adder() {
        set.addElementOrGet(new TaggedKey(1, 2));
    }

    @Actor
    public void finder(II_Result r) {
        r.r1 = TaggedKey.tagOf(set.findElement(new TaggedKey(1, 3)));
        r.r2 = TaggedKey.tagOf(set.findElement(new TaggedKey(1, 3)));
    }
}
