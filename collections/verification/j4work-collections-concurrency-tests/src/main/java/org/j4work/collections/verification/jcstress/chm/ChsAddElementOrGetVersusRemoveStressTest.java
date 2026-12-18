package org.j4work.collections.verification.jcstress.chm;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.III_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

/**
 * {@code addElementOrGet} of tag 2 against {@code removeElementAndGet}, both for an element that is present with
 * tag 1. The result is the tag each actor got, then the tag of the instance left in the set once both are done (0 for
 * none). Either the add comes first and finds tag 1, which the removal then takes, or the removal comes first and takes
 * tag 1, and the add then stores its own tag 2. The removal always finds an instance, and never one with tag 2 that
 * the add stored after it.
 */
@JCStressTest
@Outcome(id = "1, 1, 0", expect = ACCEPTABLE, desc = "The add came first and found tag 1; the removal took tag 1.")
@Outcome(id = "2, 1, 2", expect = ACCEPTABLE, desc = "The removal came first and took tag 1; the add stored tag 2.")
@Outcome(expect = FORBIDDEN, desc = "No linearization of the two operations gives this result.")
@State
public class ChsAddElementOrGetVersusRemoveStressTest {

    private final StoredInstanceSet set = new StoredInstanceSet();

    public ChsAddElementOrGetVersusRemoveStressTest() {
        set.add(new TaggedKey(1, 1));
    }

    @Actor
    public void actor1(III_Result r) {
        r.r1 = set.addElementOrGet(new TaggedKey(1, 2)).tag();
    }

    @Actor
    public void actor2(III_Result r) {
        r.r2 = TaggedKey.tagOf(set.removeElementAndGet(new TaggedKey(1, 3)));
    }

    @Arbiter
    public void arbiter(III_Result r) {
        r.r3 = TaggedKey.tagOf(set.findElement(new TaggedKey(1, 3)));
    }
}
