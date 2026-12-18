package org.j4work.collections.verification.jcstress.chm;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

/**
 * Two concurrent {@code addElementOrGet} calls with equal elements that carry different tags, on an empty set: both
 * actors get the same instance back, the one that was stored, never each its own argument.
 */
@JCStressTest
@Outcome(id = "1, 1", expect = ACCEPTABLE, desc = "The first actor's instance was stored; both got it.")
@Outcome(id = "2, 2", expect = ACCEPTABLE, desc = "The second actor's instance was stored; both got it.")
@Outcome(id = "1, 2", expect = FORBIDDEN, desc = "Two instances were stored for one element.")
@Outcome(id = "2, 1", expect = FORBIDDEN, desc = "Two instances were stored for one element.")
@Outcome(expect = FORBIDDEN, desc = "A tag that no actor passed, or no instance returned.")
@State
public class ChsAddElementOrGetStressTest {

    private final StoredInstanceSet set = new StoredInstanceSet();

    @Actor
    public void actor1(II_Result r) {
        r.r1 = set.addElementOrGet(new TaggedKey(1, 1)).tag();
    }

    @Actor
    public void actor2(II_Result r) {
        r.r2 = set.addElementOrGet(new TaggedKey(1, 2)).tag();
    }
}
